package com.gizwits.lease.dms.battery.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceDistanceDto;
import com.gizwits.lease.dms.dao.DmsBatteryLoseStatisticsRecordMapper;
import com.gizwits.lease.dms.dto.DmsBatteryLoseStatisticsRecordDTO;
import com.gizwits.lease.dms.entity.DmsBatteryLoseStatisticsRecord;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.HttpUtils;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.JxlExcelUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 疑似电池丢失统计
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/06/04 14:36
 */
@Component
@RestController
public class DmsBatteryLoseStatisticsJob {

    Logger log = LoggerFactory.getLogger(DmsBatteryLoseStatisticsJob.class);

    @Autowired
    private DmsBatteryLoseStatisticsRecordMapper dmsBatteryLoseStatisticsRecordMapper;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private RedisService redisService;

    @RequestMapping("/dmsLose/statisticsData")
    public void statisticsData2(String pwd) {
        log.info("###statisticsData2 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            statisticsData();
        }else{
            log.info("###statisticsData2 手动触发失败、密码不对");
        }
    }


//    @Scheduled( fixedRate = 1000*60*60)//启动时执行一次，之后每隔N分钟执行一次
    @Scheduled(cron = "0 0 4 * * *")
    @Transactional(rollbackFor = Exception.class)
    public void statisticsData() {
        log.info("###statisticsData  疑似电池丢失统计  开始任务");
        long startTime = System.currentTimeMillis();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        /** 要导出的疑似丢失数据 */
        List<DmsBatteryLoseStatisticsRecordDTO> excelDataList = new ArrayList<>();

        //查询当前电池表中状态为（订单中、在柜中）但是却不存在订单表也不再柜子快照里的数据
        List<DmsBatteryLoseStatisticsRecordDTO> dmsBatteryList = dmsBatteryLoseStatisticsRecordMapper.queryDmsBatteryLoseList();
        log.info("###statisticsData  疑似电池丢失统计  " +
                "查询当前电池表中状态为（订单中、在柜中）但是却不存在订单表也不再柜子快照里的数据 size = {}", (dmsBatteryList==null?0:dmsBatteryList.size()));

        if(CollectionUtils.isNotEmpty(dmsBatteryList)){

            //当前是否已有数据？
            Calendar date = Calendar.getInstance();
            String dateStr = dateFormat.format(date.getTime());
            int todayLoseNum = dmsBatteryLoseStatisticsRecordMapper.queryDmsBatteryLoseNum(
                    dateStr + " 00:00:00", dateStr + " 23:59:59", null);

            List<String> barCodeList = new ArrayList<>();
            dmsBatteryList.forEach(dmsBatteryDto -> {
                if(this.checkBarCode(dmsBatteryDto.getBarCode())){
                    //非乱码的电池条码
                    barCodeList.add(dmsBatteryDto.getBarCode());
                }
            });

            //获取当前查出来的数据 存在于 3天前里的数据列表
            Calendar date1 = Calendar.getInstance();
            date1.add(Calendar.DATE, -3);
            String dateStr1 = dateFormat.format(date1.getTime());
            List<DmsBatteryLoseStatisticsRecordDTO> recordBarCodeList = dmsBatteryLoseStatisticsRecordMapper.queryStatisticsRecordList(
                    dateStr1 + " 00:00:00", dateStr1 + " 23:59:59", barCodeList);
            log.info("###statisticsData  疑似电池丢失统计  获取当前查出来的数据 存在于 3天前里的数据列表 size = {}", (recordBarCodeList==null?0:recordBarCodeList.size()));

            //转map
            Map<String, DmsBatteryLoseStatisticsRecordDTO> recordBarCodeMap = null;
            if(CollectionUtils.isNotEmpty(recordBarCodeList)){
                recordBarCodeMap = recordBarCodeList.stream().
                        collect(Collectors.toMap(DmsBatteryLoseStatisticsRecordDTO::getBarCode, dto -> dto));
            }

            for(DmsBatteryLoseStatisticsRecordDTO dmsBatteryDto : dmsBatteryList) {
                String barCode = dmsBatteryDto.getBarCode();
                if(!this.checkBarCode(barCode)){
                    //乱码的电池条码 不用统计
                    log.info("###statisticsData  疑似电池丢失统计  乱码电池、不统计  barCode = {}", barCode);
                    continue;
                }

                //构建要保存的数据
                DmsBatteryLoseStatisticsRecord record = new DmsBatteryLoseStatisticsRecord();
                record.setBarCode(barCode);
                record.setCtime(new Date());
                record.setCity(dmsBatteryDto.getCity());

                //获取最后上报电量
                if(StringUtils.isNotBlank(dmsBatteryDto.getMac())){
                    JSONObject jsonObj = null;
                    try {
                        jsonObj = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, dmsBatteryDto.getMac());
                    } catch (Exception e) {
                        log.error("###statisticsData  疑似电池丢失统计  从redis中获取最后上报电量 发生异常  barCode = "+barCode +", mac = "+dmsBatteryDto.getMac(), e);
                    }
                    if(jsonObj!=null && jsonObj.containsKey("battery_soc")){
                        record.setLastReportSoc(jsonObj.getInteger("battery_soc"));
                    }else{
                        record.setLastReportSoc(dmsBatteryDto.getLastReportSoc());
                    }
                }else{
                    record.setLastReportSoc(dmsBatteryDto.getLastReportSoc());
                }

                try {
                    //查询经纬度
                    String url = SysConfigUtils.get(CommonSystemConfig.class).getBatteryGpsLocation() + barCode;
                    log.debug("###statisticsData  疑似电池丢失统计、查询电池 {} 经纬度  入参 = {}",barCode, url);
                    ResponseEntity<ResponseObject> restResponse= restTemplate.getForEntity(url, ResponseObject.class);
                    log.debug("###statisticsData  疑似电池丢失统计、查询电池 {} 经纬度  出参 = {}",barCode, JSONObject.toJSONString(restResponse));
                    ResponseObject<List<Map<String, Object>>> body = restResponse.getBody();
                    if(body!=null && body.getData() != null && body.getData().size() > 0){
                        List<Map<String, Object>> objList = body.getData();
                        Map<String, Object> jsonObj = objList.get(0);
                        record.setLastLocation(jsonObj.get("lon")+","+jsonObj.get("lat"));
                        if(jsonObj.containsKey("ctime")){
                            Date lastReportTime = DateUtils.parseDate(String.valueOf(jsonObj.get("ctime")), new String[]{"yyyy-MM-dd HH:mm:ss"});
                            record.setLastReportTime(lastReportTime);
                        }
                        try {
                            if(jsonObj.get("lon") != null && jsonObj.get("lat") != null){
                                //用经纬度去高德换取中文地址
                                DeviceAddressModel addressModel = DeviceControlAPI.regeo(Double.parseDouble(jsonObj.get("lon")+""),
                                        Double.parseDouble(jsonObj.get("lat")+""));
                                if(addressModel!=null){
                                    record.setLastAddress(addressModel.getAddress());
                                }
                            }
                        } catch (Exception e) {
                            log.error("###statisticsData  疑似电池丢失统计  用经纬度去高德换取中文地址 发生异常  barCode = "+barCode, e);
                        }
                    }
                } catch (Exception e) {
                    log.error("###statisticsData  疑似电池丢失统计  查询经纬度 发生异常  barCode = "+barCode, e);
                }

                //查询电池最后的订单信息
                DmsBatteryLoseStatisticsRecordDTO recordDto = dmsBatteryLoseStatisticsRecordMapper.queryBatteryLastOrderInfo(barCode);
                if(recordDto!=null){
                    record.setLastStatus(recordDto.getLastStatus());
                    record.setLastUserId(recordDto.getLastUserId());
                    record.setContact(recordDto.getContact());
                }else{
                    recordDto = new DmsBatteryLoseStatisticsRecordDTO();
                }
                record.setIsDeleted(0);
                record.setStatus(0);//状态，0：观察期，1：已疑似丢失

                //判断当前数据是否存在于3天前里
                if(recordBarCodeMap!=null && recordBarCodeMap.containsKey(barCode)){
                    DmsBatteryLoseStatisticsRecordDTO dto = recordBarCodeMap.get(barCode);

                    //改电池3天前统计的时间
                    SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String startDate = dateFormat2.format(dto.getCtime().getTime());

                    //判断该电池在3天前统计时至现在是否有状态变化
                    Integer count = dmsBatteryLoseStatisticsRecordMapper.queryDmsStatusUpdateRecordCount(
                            barCode, startDate, dateStr + " 23:59:59");
                    if(count == null || count.intValue() == 0 ){
                        //该电池在3前天至今天这段观察期类没有发生过状态的变更、那 这就是丢失电池
                        record.setStatus(1);
                        BeanUtils.copyProperties(record, recordDto);
                        //转换 最后状态 中文标识
                        if(recordDto.getLastStatus()!=null){
                            OrderStatus orderStatus = OrderStatus.getOrderStatus(recordDto.getLastStatus());
                            if(orderStatus!=null){
                                recordDto.setLastStatusStr(orderStatus.getMsg());
                            }
                        }
                        excelDataList.add(recordDto);
                    }
                }

                if(todayLoseNum == 0){
                    //防止重复调用造成脏数据
                    dmsBatteryLoseStatisticsRecordMapper.insert(record);
                }
            }

            /** 发送统计明细至邮件 */
            if(CollectionUtils.isNotEmpty(excelDataList)){
                this.sendStatisticsDataDetailToEmail(excelDataList);
            }
        }

        //获取昨日 疑似丢失数
        Calendar date = Calendar.getInstance();
        date.add(Calendar.DATE, -1);
        String dateStr = dateFormat.format(date.getTime());
        int yesterdayLoseNum = dmsBatteryLoseStatisticsRecordMapper.queryDmsBatteryLoseNum(
                dateStr + " 00:00:00", dateStr + " 23:59:59", "1");

        //获取3天前的 疑似丢失数
        Calendar date1 = Calendar.getInstance();
        date1.add(Calendar.DATE, -3);
        String dateStr1 = dateFormat.format(date1.getTime());
        int yesterdayLoseNum3 = dmsBatteryLoseStatisticsRecordMapper.queryDmsBatteryLoseNum(
                dateStr1 + " 00:00:00", dateStr1 + " 23:59:59", null);

        // 当前疑似丢失数 - 昨日疑似丢失数 = 环比
        int hb = excelDataList.size() - yesterdayLoseNum;

        // （3天前的总数[含观察数、丢失数] - 当前的丢失数）/ 3天前的总数[含观察数、丢失数] = 回流率
        BigDecimal rate = new BigDecimal((yesterdayLoseNum3 - excelDataList.size()));
        if(yesterdayLoseNum3 != 0){
            rate = rate.divide(new BigDecimal(yesterdayLoseNum3), 3, BigDecimal.ROUND_HALF_UP);
            rate = rate.multiply(new BigDecimal(100));
        }else{
            rate = BigDecimal.ZERO;
        }

        /** 发送 受控电池统计 */
        this.timingBatterysSta(excelDataList.size(), hb, rate.doubleValue());

        log.info("###statisticsData  疑似电池丢失统计  完成任务  耗时 {}/毫秒", (System.currentTimeMillis() - startTime));
    }


    /**
     * 判断字符串是否只包含 字母和数字
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/12 15:19
     * @param barCode
     * @return boolean
     **/
    private boolean checkBarCode(String barCode){
        // 该正则匹配结果成功，说明只包含数字或字母，则认为字符串符合规范（注意不允许为空时，修改*为+即可）
        String reg = "^[\\da-zA-Z]*$";
        return barCode.matches(reg);
    }



    /**
     * 发送统计明细数据 to 邮件
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/04 17:09
     * @param list
     * @return void
     **/
    private void sendStatisticsDataDetailToEmail(List<DmsBatteryLoseStatisticsRecordDTO> list){

        String[] titles = {
                "日期", "电池条码", "最后上报时间", "最后经纬度", "最后经纬度详细地址", "最后上报电量", "最后订单状态", "最后订单用户ID", "用户联系方式", "电池所属城市"
        };
        String[] properties = {
                "ctime", "barCode", "lastReportTime", "lastLocation", "lastAddress", "lastReportSoc", "lastStatusStr", "lastUserId", "contact", "city"
        };

        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        Date date = new Date();
        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        String fileName = "疑似丢失电池数据-" + fileTimeName.format(date) + ".xls";
        isChartPathExist(filePath);
        FileOutputStream fileOutputStream = null;
        try {

            fileOutputStream = new FileOutputStream(filePath + fileName);
            String exportFileTitleName = fileName.substring(0, fileName.length() - 4);
            export(exportFileTitleName, titles, properties, list, fileOutputStream);

        } catch (FileNotFoundException e) {
            log.error("###sendStatisticsDataDetailToEmail 异常",e);
        }

        String emailTitle = fileName.substring(0, fileName.length() - 4);
        sendMail(emailTitle, new String[]{fileName}, filePath);
    }


    public void sendMail(String EmailTtile, String[] fileNameList, String filePath) {
        //开始发送邮件
        MailOperation send = new MailOperation();
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";

        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getToDmsBatteryLoseEmailAddress();// 收件人
//        String[] to = {"hujianbo@qishihuandian.com"};// 收件人

        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getToCCDmsBatteryLoseEmailAddress();//抄送人
//        String[] toCC ={"hujianbo@qishihuandian.com"};

        log.info("to:{}", JSONObject.toJSONString(to));
        log.info("toCC:{}", JSONObject.toJSONString(toCC));

        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        for (String fileName : fileNameList) {
            mb.attachFile(filePath + fileName);
        }
        try {
            String res = send.sendMail(mb);
            log.info("###sendMail 邮件发送结果 = "+res);
        } catch (Exception e) {
            log.error("###sendMail 异常",e);
        }
    }



    /**
     * 受控电池统计
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/04 16:32
     * @param loseNum   当前疑似丢失数
     * @param hbNum     环比昨日数
     * @param hlRate    3日前的回流率
     * @return void
     **/
    public void timingBatterysSta(int loseNum, int hbNum, double hlRate) {
        Map<String, Integer> getmap = getOnLineCabinetBatterys();
        List<DeviceDistanceDto> list = deviceDao.getTotalBatteryList();
        int cabinetBat = 0;
        int orderBat = 0;
        int realCabinet = getmap.get("redisOnlineCabinet");

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -30);
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int allBat = deviceDao.getTotalBattery(simpleFormat.format(calendar.getTime()));
        int StockBat = 0;
        int BDBat = 0;
        int ReworkBat = 0;
        int onLineCabinet = getAllonLineCabinet();

        for(DeviceDistanceDto deviceDistanceDto : list){
            if(deviceDistanceDto.getStatus().equals(BatteryStatus.IN_WAREHOUSE.getCode())){
                StockBat = deviceDistanceDto.getCountNum();
            }else if(deviceDistanceDto.getStatus().equals(BatteryStatus.SERVICE_CABINET.getCode())){
                cabinetBat = deviceDistanceDto.getCountNum();
            }else if(deviceDistanceDto.getStatus().equals(BatteryStatus.SERVICE_ORDER.getCode())){
                orderBat = deviceDistanceDto.getCountNum();
            }else if(deviceDistanceDto.getStatus().equals(BatteryStatus.SERVICE_ORDER_END.getCode())){
                cabinetBat = deviceDistanceDto.getCountNum() + cabinetBat;
            }else if(deviceDistanceDto.getStatus().equals(BatteryStatus.OPERATOR.getCode())){
                BDBat = deviceDistanceDto.getCountNum();
            }else if(deviceDistanceDto.getStatus().equals(BatteryStatus.RETURNED_FACTORY.getCode())){
                ReworkBat = deviceDistanceDto.getCountNum();
            }else if(deviceDistanceDto.getStatus().equals(BatteryStatus.UNKNOW.getCode())){
                orderBat = deviceDistanceDto.getCountNum() + orderBat;
            }
        }

        SimpleDateFormat format_ymdhms = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss

        StringBuffer content = new StringBuffer();
        content.append("【受控电池统计】\n");
        content.append("统计时间：").append(format_ymdhms.format(new Date())).append("\n");
        content.append("流通电池数（30日内）：").append(allBat).append("\n");
        content.append("订单内电池数：").append(orderBat).append("\n");
        content.append("柜内电池数：").append(cabinetBat).append("\n");
        content.append("库存电池数：").append(StockBat).append("\n");
        content.append("BD手中电池数：").append(BDBat).append("\n");
        content.append("返修电池数：").append(ReworkBat).append("\n");
        content.append("疑似丢失数：").append(loseNum);
        content.append("（环比昨日：").append(hbNum).append("、");
        content.append("回流率：").append(hlRate).append("%）").append("\n");
        content.append("--------华丽的分割线--------").append("\n");
        content.append("应上线换电柜数：").append(onLineCabinet).append("\n");
        content.append("在线换电柜数：").append(realCabinet).append("\n");

        //测试代码
//        StringBuffer content2 = new StringBuffer();
//        content2.append("【受控电池统计】\n");
//        content2.append("统计时间：").append(format_ymdhms.format(new Date())).append("\n");
//        content2.append("流通电池数（30日内）：").append(allBat).append("\n");
//        content2.append("订单内电池数：").append(orderBat).append("\n");
//        content2.append("柜内电池数：").append(cabinetBat).append("\n");
//        content2.append("库存电池数：").append(StockBat).append("\n");
//        content2.append("BD手中电池数：").append(BDBat).append("\n");
//        content2.append("返修电池数：").append(ReworkBat).append("\n");
//        content2.append("疑似丢失数：").append(loseNum);
//        content2.append("（环比昨日：").append(hbNum).append("、");
//        content2.append("回流率：").append(hlRate).append("%）").append("\n");
//        content2.append("--------华丽的分割线--------").append("\n");
//        content2.append("应上线换电柜数：").append(onLineCabinet).append("\n");
//        content2.append("在线换电柜数：").append(realCabinet).append("\n");


        //构建钉钉消息报文
        JSONObject textMsg = new JSONObject();
        textMsg.put("msgtype", "text");
        JSONObject jsonContent = new JSONObject();
        jsonContent.put("content", content.toString());
        textMsg.put("text", jsonContent);

        //测试代码
//        JSONObject textMsg2 = new JSONObject();
//        textMsg2.put("msgtype", "text");
//        JSONObject jsonContent2 = new JSONObject();
//        jsonContent2.put("content", content2.toString());
//        textMsg2.put("text", jsonContent2);


        try {
            String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
            String url = HttpUtils.WEBHOOK_TOKEN_TEST;
            if ("prod".equals(pushType)) {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDControlledBatteryStatistics();
            } else {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
            }
            String msg = HttpUtils.sendPushMes(url, textMsg.toJSONString());
            log.info("###timingBatterysSta 推送钉钉结果 = {}",  msg);

            //推送测试的
//            url = "https://oapi.dingtalk.com/robot/send?access_token=d8fdd974065481a7fdfafa442451c5a096c2b3839702d6b663943a746376ad17";
//            msg = HttpUtils.sendPushMes(url, textMsg2.toJSONString());
//            log.info("###timingBatterysSta 推送钉钉结果2 = {}",  msg);

        } catch (Exception e) {
            log.error("###timingBatterysSta 推送钉钉异常", e);
        }
    }


    public Map<String, Integer> getOnLineCabinetBatterys() {//select * from device where type=1 and is_deleted =0 and activate_status=2
        int count = 0;
        QueryWrapper<Device> wrapperLaunch = new QueryWrapper<>();
        wrapperLaunch.eq("type", "1").eq("is_deleted", "0").eq("online_status", "1");
        List<Device> cabinets_online = deviceDao.selectList(wrapperLaunch);

        Map<String, Integer> map = new HashMap<>();
        int realCountCabinet = 0;
        for (Device cabinet : cabinets_online) {
            JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, cabinet.getMac());
            if (status != null) {
                BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
                if (Objects.nonNull(heartAParam)&&!"null".equals(heartAParam)){
                    if (Objects.nonNull(heartAParam.getBat_sum())){
                        count += heartAParam.getBat_sum();
                        realCountCabinet++;
                    }else{
                        log.error("pushMesToDingding heartAParam.getBat_sum()="+heartAParam.getBat_sum());
                    }
                }else {
                    log.error("pushMesToDingding heartAParam="+heartAParam);
                }

            }

        }
        map.put("cabinetBatterys", count);
        map.put("redisOnlineCabinet", realCountCabinet);
        log.info("###getOnLineCabinetBatterys 柜子中的电池总数是：" + count + " 柜子数:" + realCountCabinet);
        return map;
    }



    /**
     * 在线柜子数量
     *
     * @return
     */
    private int getAllonLineCabinet() {
        int count = 0;
        QueryWrapper<Device> wrapperLaunch = new QueryWrapper<>();
//        wrapperLaunch.eq("type", "1").eq("is_deleted", "0")
//                .andNew("name NOT REGEXP '测试|未开通'");

//        wrapperLaunch.eq("type", "1").eq("is_deleted", "0")
//                .and(wrapper -> {
//                    wrapper.notLike("name", "测试").notLike("name", "未开通");
//                });
        wrapperLaunch.eq("type", "1").eq("is_deleted", "0")
                .and( and ->
                        and.apply("name NOT REGEXP '测试|未开通'")
                );

        count = deviceDao.selectCount(wrapperLaunch);

        log.info("在线柜子数量：" + count);
        return count;
    }


    /**
     *
     * @param filename  文件名称
     * @param titles    表格头
     * @param properties    数据英文数据
     * @param list      数控
     * @param os
     * @return void
     **/
    private void export(String filename, String[] titles, String[] properties, List<?> list, OutputStream os) {
        try {
            JxlExcelUtils.listToExcel(list, titles, properties, filename, os);
        } catch (ExcelException e) {
            log.error("###export  异常, ",e);
        }
    }


    /**
     * 判断文件夹是否存在，如果不存在则新建
     *
     * @param dirPath 文件夹路径
     */
    private static void isChartPathExist(String dirPath) {
        File file = new File(dirPath);
        if (!file.exists()) {
            file.mkdirs();
        }
    }


}
