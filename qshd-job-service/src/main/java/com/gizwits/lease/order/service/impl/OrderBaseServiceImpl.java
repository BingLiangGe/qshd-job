package com.gizwits.lease.order.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.company.dao.CompanyDao;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.OperationRecordDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.dms.dao.DmsBatteryLifeRecordMapper;
import com.gizwits.lease.dms.dao.DmsBatteryMapper;
import com.gizwits.lease.dms.dao.DmsUserMapper;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.entity.DmsBatteryStatistic;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.fee.dao.FeeStandardDao;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.integral.dao.RecordDao;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.message.dao.OverdueRecordDao;
import com.gizwits.lease.message.entity.OverdueRecord;
import com.gizwits.lease.message.entity.SysMessageUserPrivate;
import com.gizwits.lease.message.service.SysMessageUserPrivateService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.order.entity.dto.BDBatteryDto;
import com.gizwits.lease.order.entity.dto.OrderBaseOccupyDto;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.dao.UserWalletChargeOrderDao;
import com.gizwits.lease.wallet.dao.UserWalletDao;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
@Service
public class OrderBaseServiceImpl implements OrderBaseService {

    private static Logger loggerOrder = LoggerFactory.getLogger("ORDER_LOGGER");

    private static Logger logger = LoggerFactory.getLogger(OrderBaseServiceImpl.class);

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private RedisService redisService;

    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    @Autowired
    private UserWalletDao userWalletDao;

    @Autowired
    private FeeStandardDao feeStandardDao;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private DmsBatteryMapper dmsBatteryMapper;

    @Autowired
    private CompanyDao companyDao;

    @Autowired
    private RecordDao recordDao;

    @Autowired
    private UserWalletChargeOrderDao userWalletChargeOrderDao;

    @Autowired
    private SysMessageUserPrivateService sysMessageUserPrivateService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private OverdueRecordDao overdueRecordDao;

    @Autowired
    DmsBatteryLifeRecordMapper dmsBatteryLifeRecordMapper;

    @Autowired
    DeviceDao deviceDao;

    @Autowired
    DmsUserMapper dmsUserMapper;

    @Autowired
    OperationRecordDao operationRecordDao;


    @Override
    public List<OrderBatteryBase> getDeviceBatteryList(Integer orderStatus) {
        return orderBaseDao.getDeviceBatteryList(orderStatus);
    }

    @Override
    public void handOrderBase() throws IOException {
        //的到昨天的最大时刻
        Date endDayOfYesterDay = DateUtil.getEndDayOfYesterDay();
        //查询昨天以前的数据
        //的到超时订单
        List<OrderBaseOccupyDto> orderBases = orderBaseDao.batteryOccupancyList(endDayOfYesterDay);

        List<OrderBaseOccupyDto> list = new ArrayList<>();
        for (OrderBaseOccupyDto orderBase : orderBases) {
            try {
                if (orderBase.getServiceModeName().equals("--")) {
                    continue;
                }

                String serviceModeName = orderBase.getServiceModeName();
                if (!orderBase.getServiceModeName().endsWith("市")) {
                    serviceModeName = serviceModeName + "市";
                }
                // 验证用户是否有在使用中或未激活或已冻结的月卡.
                TimePackageOrder timePackageOrder = timePackageOrderDao.selectOne(new QueryWrapper<TimePackageOrder>()
                        .eq("user_id", orderBase.getUserId())
                        .ge("active_status", 0));

//            if(timePackageOrder != null &&timePackageOrder.getValidTime() == null){
//                continue;
//            }
                if (Objects.nonNull(timePackageOrder)) {
                    continue;
                }
//            if(timePackageOrder != null && timePackageOrder.getValidTime().getTime() > new Date().getTime()){
//                continue;
//            }
                Date ctime = null;
                if (timePackageOrder == null) {
    //                ctime = orderBase.getCtime();
                    //如果用户没有在使用中或未激活或已冻结的月卡，就获取最近的已失效的月卡有效期    2020-02-20
                    TimePackageOrder timePackageOrder1 = timePackageOrderDao.selectOne(new QueryWrapper<TimePackageOrder>()
                            .eq("user_id", orderBase.getUserId())
                            .eq("status", 2)
                            .eq("active_status", -1)
                            .orderByDesc("valid_time"));
                    if(Objects.isNull(timePackageOrder1)){
                        loggerOrder.warn("订单{}逾期扣费失败，{}用户查询不到过期月卡", orderBase.getOrderNo(), orderBase.getUserId());
                        continue;
                    }
                    ctime = timePackageOrder1.getValidTime();
                }
                //这段代码不会执行，已经注释掉  2020-02-20
//            else {
//                ctime = timePackageOrder.getValidTime();
//            }

                //使用小时数
                long hour = DateUtil.differentDaysByMillisecond(new Date(), ctime);
                //使用天数
                long days = DateUtil.dayDiff(ctime, new Date());

                String userWalletOrderNo=null;

                // 扣除用户占用金额
                FeeStandard feeStandard = feeStandardDao.selectOne(new QueryWrapper<FeeStandard>().eq("city", serviceModeName));

                if (Objects.nonNull(feeStandard)) {
                    // 得到配置信息
                    BigDecimal beFee = feeStandard.getBeOverdueFee();
                    Integer beNum = feeStandard.getBeOverdueNub();
                    beNum = beNum.intValue() * 24;
                    //把判断条件修改成从套餐中获取
    //                if (hour > 72) {
                    if (hour > beNum) {
                        // 判断用户是否企业
                        User user = userDao.selectById(orderBase.getUserId());
                        if(Objects.isNull(user)){
                            loggerOrder.warn("订单{}逾期扣费失败，查询不到用户{}", orderBase.getOrderNo(), orderBase.getUserId());
                            continue;
                        }
                        // 每日占用扣除金额
                        Double daily = 8.0;
    //                    FeeStandard feeStandard1 = feeStandardService.selectOne(new QueryWrapper<FeeStandard>().eq("ctiy",serviceModeName));
    //                    if(Objects.nonNull(feeStandard1)){
                        if (Objects.nonNull(feeStandard.getBeOverdueFee())) {
                            daily = feeStandard.getBeOverdueFee().doubleValue();
                        }
    //                    }
                        // 非企业用户
                        if (user.getCompanyId().equals(0)) {
                            UserWallet userWallet = userWalletDao.selectOne(new QueryWrapper<UserWallet>()
                                    .eq("user_id", user.getId())
                                    .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                    .like("city", serviceModeName));

                            //记录押金扣费
                            if (Objects.nonNull(userWallet) && Objects.nonNull(userWallet.getMoney())) {
                                //逾期扣除暂时暂停

                                //押金金额小于0就不再扣除   2020-05-08
    //                            if(userWallet.getMoney() > 0){
    //                                Double money = userWallet.getMoney() - daily;
    //                                money = money<0 ? 0d : money;
    //                                userWallet.setMoney(money);
    //                                userWalletService.updateById(userWallet);
    //                            }
                                //逾期扣费   2020-06-04
                                if(userWallet.getOverdueMoney() < userWallet.getMoney()){
                                    Double money = userWallet.getOverdueMoney() + daily;
                                    money = money > userWallet.getMoney() ? userWallet.getMoney() : money;
                                    userWallet.setOverdueMoney(money);
                                    userWalletDao.updateById(userWallet);
                                }

                                //记录逾期天数
                                UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderDao.selectOne(new QueryWrapper<UserWalletChargeOrder>().eq("user_id", user.getId())
                                        .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                        .like("city", serviceModeName)
                                        .eq("status", 5)
                                        .gt("fee", 0)
                                        .orderByDesc("pay_time"));
                                if(Objects.nonNull(userWalletChargeOrder)){
                                    Integer overdueDay = userWalletChargeOrder.getOverdueDay();
                                    if(Objects.nonNull(overdueDay)){
                                        userWalletChargeOrder.setOverdueDay(overdueDay + 1);
                                    } else {
                                        userWalletChargeOrder.setOverdueDay(1);
                                    }
                                    userWalletChargeOrder.setUtime(new Date());
                                    userWalletChargeOrder.updateById();
                                    userWalletOrderNo = userWalletChargeOrder.getChargeOrderNo();
                                }

                                //生成资金流水
                                DateForFeeUtil.createFlow(2, 2, 2, 1, new BigDecimal(0), new BigDecimal(daily),
                                        userWallet.getUserId(), CapitalFlowType.DEDUCTION_OF_OVERDUE_DEPOSIT.getCode(), true, 1);

                                try {
                                    //生成占用积分扣除
                                    Record record = recordDao.selectOne(new QueryWrapper<Record>().eq("strategy_key", StrategyKey.RENT_BREAK.getCode()));
                                    if (user.getAvailableIntegral() > record.getChange().intValue()) {
                                        user.setAvailableIntegral(user.getAvailableIntegral() - record.getChange().intValue());
                                    } else {
                                        user.setAvailableIntegral(0);
                                    }
                                    //生成积分记录
                                    IntegralUtil.createIntegralRecords(StrategyKey.OVER_RENT.getCode(), user.getId(), null);
                                } catch (Exception e) {
                                    loggerOrder.error("###startSendBatteryOccupy  占用电池定时发送数据   生成占用积分扣除  异常",e);
                                }
                            }
                        } else if (user.getCompanyId() > 0) {
                            // 得到企业最低保证金
                            Company company = companyDao.selectById(user.getCompanyId());
                            BigDecimal depositMininum = company.getDepositMininum();

                            DateForFeeUtil.createFlow(2, 2, 2, 2, new BigDecimal(0), new BigDecimal(daily),
                                    company.getId(), CapitalFlowType.DEDUCTION_OF_OVERDUE_DEPOSIT.getCode(), true, 1);
                        }
                    }
                }
                Integer shortStatus = ShortStatusEnum.FALSE.getCode();
                OrderBaseOccupyDto orderBaseOccupyDto = new OrderBaseOccupyDto();
                orderBaseOccupyDto.setBatterySn(orderBase.getBatterySn() == null ? orderBase.getBarCode() : orderBase.getBatterySn());
                DmsBattery dmsBattery = dmsBatteryMapper.selectOne(new QueryWrapper<DmsBattery>()
                        .eq("bar_code", orderBaseOccupyDto.getBatterySn()));
                if (dmsBattery != null) {
                    orderBaseOccupyDto.setBatteryStatus(BatteryStatus.get(dmsBattery.getStatus()).getDesc());
                }

                // 记录逾期
                OverdueRecord overdueRecord = overdueRecordDao.selectOne(new QueryWrapper<OverdueRecord>()
                        .eq("order_no", orderBase.getOrderNo()));
                if(Objects.isNull(overdueRecord)){
                    overdueRecord = new OverdueRecord();
                    overdueRecord.setCtime(new Date());
                    overdueRecord.setOrderNo(orderBase.getOrderNo());
                    overdueRecord.setUserId(orderBase.getUserId());
                    overdueRecord.setValidTime(ctime);
                    overdueRecord.setRevertType(OverdueRecordType.FALSE.getCode());
                    overdueRecord.setSendAtTen(OverdueRecordType.FALSE.getCode());
                    overdueRecord.setSendAtEleven(OverdueRecordType.FALSE.getCode());
                    overdueRecord.setSendAtFifteen(OverdueRecordType.FALSE.getCode());
                    overdueRecord.setBarCode(orderBase.getBarCode());
                    overdueRecord.setMobile(orderBase.getMobile());
                    overdueRecordDao.insert(overdueRecord);
                }

                //发送逾期结束
                //如果大于15小时小于48小时 且未发送过短信 发短信提醒
                if (hour >= 15 && hour <= 48 && shortStatus.equals(ShortStatusEnum.FALSE.getCode())) {
//                    this.sendingSMS(orderBase);
//                    shortStatus = ShortStatusEnum.SMS.getCode();
                } else if (hour > 48 && !shortStatus.equals(ShortStatusEnum.MAIL.getCode())) { //大于48小时未归还 统计Excel报表
                    //发送逾逾期
                    SysMessageUserPrivate sysMessageUserPrivate=new SysMessageUserPrivate();
                    sysMessageUserPrivate.setUserId(orderBase.getUserId());
                    sysMessageUserPrivate.setCtime(new Date());
                    sysMessageUserPrivate.setTitle("逾期占用通知");
                    sysMessageUserPrivate.setContent("亲爱的骑士，系统检测到您有超期48小时的电池未归还，请尽快续费月卡或归还电池。以免造成每日8元的电池占用逾期扣费");
                    sysMessageUserPrivate.setIsRead(0);
                    //这里写死了 boliwei 账户ID
                    sysMessageUserPrivate.setFormId(201145);
                    sysMessageUserPrivate.setFromName("系统消息");
                    if (feeStandard != null) {
                        sysMessageUserPrivate.setCity(feeStandard.getCity());
                        sysMessageUserPrivate.setProvince(feeStandard.getProvince());
                    }
                    sysMessageUserPrivate.setCardNo(userWalletOrderNo);
                    sysMessageUserPrivateService.createPrivateMsg(sysMessageUserPrivate);
                    //发送逾期消息结束
                    //判断是否发送过短信
                    orderBaseOccupyDto.setCity(orderBase.getServiceModeName());
                    orderBaseOccupyDto.setUserId(orderBase.getUserId());
                    orderBaseOccupyDto.setHour(hour);
                    orderBaseOccupyDto.setMoble(orderBase.getMobile());
                    JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, orderBase.getMac());
                    if (status != null) {
                        orderBaseOccupyDto.setUtime(status.getDate("status_time"));
                    }
                    orderBaseOccupyDto.setRelatedParty(orderBase.getNickname());
                    orderBaseOccupyDto.setCtime(ctime);
                    orderBaseOccupyDto.setOrderNo("'" + orderBase.getOrderNo());
                    //获取押金缴费类型
                    UserWallet userWallet = userWalletDao.selectOne(new QueryWrapper<UserWallet>().eq("wallet_type", 2)
                            .eq("city", orderBaseOccupyDto.getCity()).eq("user_id", orderBase.getUserId()));
                    if (userWallet != null && userWallet.getCompanyId() != null && userWallet.getCompanyId() > 0) {
                        orderBaseOccupyDto.setDepositType("企业代缴");
                    } else {
                        orderBaseOccupyDto.setDepositType("自费");
                    }
                    orderBaseOccupyDto.setRelatedParty(orderBase.getNickname());
                    orderBaseOccupyDto.setCtime(ctime);
                    orderBaseOccupyDto.setOrderNo("'" + orderBase.getOrderNo());
                    //判断是否企业用户 如果是企业用户返回企业名称
                    CompanyUser companyUser = companyUserService.getCompanyUser(orderBase.getUserId());
                    if (Objects.nonNull(companyUser)) {
                        orderBaseOccupyDto.setCompanyNmae(companyUser.getCompanyName());
                    } else {
                        orderBaseOccupyDto.setCompanyNmae("--");
                    }
                    shortStatus = ShortStatusEnum.MAIL.getCode();
                    list.add(orderBaseOccupyDto);

                    // 占用电池日志记录log
                    Map<String, Object> map = new HashMap<>();
                    map.put("node", BatteryLogNode.OCCUPY.getCode());
                    map.put("barCode", orderBase.getBatterySn());
                    map.put("occupy", days);
                    map.put("orderNo", orderBase.getOrderNo());
                    batteryLogUtil.createBatteryLog(BatteryLogType.OCCUPY.getCode(), map);
                } else {
                    continue;
                }
                //发送邮件或短信添加发送标识
                OrderBase o = orderBaseDao.selectById(orderBase.getOrderNo());
                o.setShortStatus(shortStatus);
                if(Objects.isNull(dmsBattery)){
                    loggerOrder.warn("订单{}逾期扣费失败，订单电池条码为空", orderBase.getOrderNo());
                }else{
                    dmsBattery.setStatus(BatteryStatus.OCCUPY.getCode());
                    dmsBatteryMapper.updateById(dmsBattery);
                }
                orderBaseDao.updateById(o);
            } catch (Exception e) {
                loggerOrder.error("###startSendBatteryOccupy  占用电池定时发送数据  异常",e);
            }
        }
        //发送邮件
        if (list.size() > 0) {
            sendMessage(list);
        }
    }

    /**
     * 发送短信
     *
     * @param orderBase
     */
    private void sendingSMS(String barCode, String mobile, String type) {
        try {
            //发送的手机号
            List<String> listMobile = new ArrayList<>();
            listMobile.add(mobile);

            //骑士您好，您有超租电池{$var}未归还，请尽快续费或归还电池，以免造成每日8元逾期违约金，如有疑问请联系客服
            //发送的变量
            List<String> params = new ArrayList<>();
            if(Objects.isNull(barCode)){
                params = null;
            } else {
                params.add(barCode);
            }

            //短信发送参数
            JSONObject sendMsgParamDTO = new JSONObject();
            sendMsgParamDTO.put("type", type);//2=电池占用
            sendMsgParamDTO.put("mobileList", listMobile);
            sendMsgParamDTO.put("params", params);
            sendMsgParamDTO.put("source", "job_svr_dms_zhanyong_notice");
            //获取消息服务-短信发送接口地址
            String msgUrl = SysConfigUtils.get(CommonSystemConfig.class).getMessageServerHost();
            msgUrl += "/message-server/sendSmsMsg";
            loggerOrder.info("###sendingSMS  发送短信消息至消息服务   入参 = "+JSONObject.toJSONString(sendMsgParamDTO));
            ResponseEntity<ResponseObject> sendResult= restTemplate.postForEntity(msgUrl, sendMsgParamDTO, ResponseObject.class);
            loggerOrder.info("###sendingSMS  发送短信消息至消息服务   出参 = "+JSONObject.toJSONString(sendResult));
        } catch (Exception e) {
            loggerOrder.error("###sendingSMS  发送短信消息至消息服务   异常", e);
        }
    }


    private void sendMessage(List<OrderBaseOccupyDto> list) {
        FileOutputStream fileOutputStream = null;
        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        Date date = new Date();
        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        String fileName = "电池占用数据" + fileTimeName.format(date) + ".xls";
        ExportHelper<OrderBaseOccupyDto, String> helper = new ExportHelper<>();

        String[] title = {"条码", "电池状态", "订单编号", "占用时长", "最后上报时间", "月卡到期时间",
                "所在城市", "关联人", "关联人电话", "UID", "企业名称", "押金类型"};
        String[] properties = {"batterySn", "batteryStatus", "orderNo", "hour", "utime", "ctime",
                "city", "relatedParty", "moble", "userId", "companyNmae", "depositType"};
//        "latestLocation","最新位置","状态",
        helper.setTitles(title);
        helper.setProperties(properties);
        try {
            String ExportFileTitleName = "默认";
            fileOutputStream = new FileOutputStream(filePath + fileName);
            ExportFileTitleName = fileName.substring(0, fileName.length() - 4);
            export(ExportFileTitleName, helper, list, fileOutputStream);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        String EmailTitle = fileName.substring(0, fileName.length() - 4);
        sendMail(EmailTitle, fileName, filePath);
    }

    public void sendMail(String EmailTtile, String fileName, String filePath) {
        //开始发送邮件
        MailOperation send = new MailOperation();
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";
        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getToOccupyEmailAddress();// 收件人
        loggerOrder.warn("to:{}", JSONObject.toJSONString(to));
//        String[] to = {"wangwei@qishihuandian.com"};// 收件人
        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getToOccupyCCEmailAddress();//抄送人
        loggerOrder.warn("toCC:{}", JSONObject.toJSONString(toCC));
        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        mb.attachFile(filePath + fileName);
        try {
            String res = send.sendMail(mb);
            System.out.println(res);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    private void export(String filename, ExportHelper<?, ?> helper, List<?> map, OutputStream os) {

        try {
            JxlExcelUtils.listToExcel(map, helper.getTitles(), helper.getProperties(), filename, os);

        } catch (ExcelException e) {
            loggerOrder.error(e.getMessage());
        }
    }

    /**
     * 10点发送逾期短信
     */
    @Override
    public void tenHandOrderBase(){
        List<OverdueRecord> overdueRecords = overdueRecordDao.selectList(new QueryWrapper<OverdueRecord>()
                .eq("send_at_ten", OverdueRecordType.FALSE.getCode()).eq("revert_type", 0));
        if(Objects.nonNull(overdueRecords)){
            Date nowDate = new Date();
            for(OverdueRecord overdueRecord : overdueRecords){
                Integer useOrderCount = orderBaseDao.selectCount(new QueryWrapper<OrderBase>()
                        .eq("order_no", overdueRecord.getOrderNo())
                        .eq("order_status", OrderStatus.USING.getCode()));

                // 是否已续费  月卡状态大于0
                Integer usePackageCount = timePackageOrderDao.selectCount(new QueryWrapper<TimePackageOrder>().eq("user_id", overdueRecord.getUserId())
                        .ge("active_status", 0));

                // 归还电池或其他操作，跳过
                if(usePackageCount > 0 || useOrderCount <= 0){
                    overdueRecord.setRevertType(1);
                    overdueRecord.setUtime(nowDate);
                    overdueRecordDao.updateById(overdueRecord);
                    continue;
                }

                // 判断时间，发送短信
                long hour = DateUtil.differentDaysByMillisecond(new Date(), overdueRecord.getValidTime());
                if(hour < 24){
                    sendingSMS(null, overdueRecord.getMobile(), "9");
                    overdueRecord.setSendAtTen(OverdueRecordType.SMS.getCode());
                    overdueRecord.setUtime(nowDate);
                    overdueRecordDao.updateById(overdueRecord);
                }

            }
        }

    }

    /**
     * 15点发送逾期短信
     */
    @Override
    public void fifteenHandOrderBase(){
        List<OverdueRecord> overdueRecords = overdueRecordDao.selectList(new QueryWrapper<OverdueRecord>()
                .eq("send_at_fifteen", OverdueRecordType.FALSE.getCode()).eq("revert_type", 0));
        if(Objects.nonNull(overdueRecords)){
            Date nowDate = new Date();
            for(OverdueRecord overdueRecord : overdueRecords){
                Integer useOrderCount = orderBaseDao.selectCount(new QueryWrapper<OrderBase>()
                        .eq("order_no", overdueRecord.getOrderNo())
                        .eq("order_status", OrderStatus.USING.getCode()));

                // 是否已续费  月卡状态大于0
                Integer usePackageCount = timePackageOrderDao.selectCount(new QueryWrapper<TimePackageOrder>().eq("user_id", overdueRecord.getUserId())
                        .ge("active_status", 0));

                // 归还电池或其他操作，跳过
                if(usePackageCount > 0 || useOrderCount <= 0){
                    overdueRecord.setRevertType(1);
                    overdueRecord.setUtime(nowDate);
                    overdueRecordDao.updateById(overdueRecord);
                    continue;
                }

                // 判断时间，发送短信
                long hour = DateUtil.differentDaysByMillisecond(new Date(), overdueRecord.getValidTime());
                if(hour > 24 && hour < 48){
                    String barCode = overdueRecord.getBarCode();
                    if(StringUtils.isNotBlank(barCode)){
                        if(barCode.length() > 6){
                            barCode = "编码后六位为："+barCode.substring(barCode.length()-6);
                        }
                    }else{
                        barCode = "--";
                    }
                    sendingSMS(barCode, overdueRecord.getMobile(), "10");
                    overdueRecord.setSendAtFifteen(OverdueRecordType.SMS.getCode());
                    overdueRecord.setUtime(nowDate);
                    overdueRecordDao.updateById(overdueRecord);
                }

            }
        }
    }

    /**
     * 1点发送逾期短信
     */
    @Override
    public void elevenHandOrderBase(){
        List<OverdueRecord> overdueRecords = overdueRecordDao.selectList(new QueryWrapper<OverdueRecord>()
                .eq("send_at_eleven", OverdueRecordType.FALSE.getCode()).eq("revert_type", 0));
        if(Objects.nonNull(overdueRecords)){
            Date nowDate = new Date();
            for(OverdueRecord overdueRecord : overdueRecords){
                Integer useOrderCount = orderBaseDao.selectCount(new QueryWrapper<OrderBase>()
                        .eq("order_no", overdueRecord.getOrderNo())
                        .eq("order_status", OrderStatus.USING.getCode()));

                // 是否已续费  月卡状态大于0
                Integer usePackageCount = timePackageOrderDao.selectCount(new QueryWrapper<TimePackageOrder>().eq("user_id", overdueRecord.getUserId())
                        .ge("active_status", 0));

                // 归还电池或其他操作，跳过
                if(usePackageCount > 0 || useOrderCount <= 0){
                    overdueRecord.setRevertType(1);
                    overdueRecord.setUtime(nowDate);
                    overdueRecordDao.updateById(overdueRecord);
                    continue;
                }

                // 判断时间，发送短信
                long hour = DateUtil.differentDaysByMillisecond(new Date(), overdueRecord.getValidTime());
                if(hour > 48 && hour < 72){
                    String barCode = overdueRecord.getBarCode();
                    if(StringUtils.isNotBlank(barCode)){
                        if(barCode.length() > 6){
                            barCode = "编码后六位为："+barCode.substring(barCode.length()-6);
                        }
                    }else{
                        barCode = "--";
                    }
                    sendingSMS(barCode, overdueRecord.getMobile(), "11");
                    overdueRecord.setSendAtEleven(OverdueRecordType.SMS.getCode());
                    overdueRecord.setUtime(nowDate);
                    overdueRecordDao.updateById(overdueRecord);
                }

            }
        }
    }

    @Override
    public void dBBatteryPush() {
        // db手中返修中电池
        List<DmsBattery> dmsBatterys = dmsBatteryMapper.selectList(new QueryWrapper<DmsBattery>()
                .eq("status", BatteryStatus.RETURN_FACTORY.getCode())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("is_cancellation", 1));
        ArrayList<BDBatteryDto> bdBatteryDtos = new ArrayList<>();
        if(Objects.nonNull(dmsBatterys) && dmsBatterys.size() > 0){
            dmsBatterys.forEach(dmsBattery -> {
                Integer userId = dmsBattery.getUserId();
                if(Objects.nonNull(userId)){
                    String barCode = dmsBattery.getBarCode();
                    DmsBatteryLifeRecord dmsBatteryLifeRecord = dmsBatteryLifeRecordMapper.selectOne(new QueryWrapper<DmsBatteryLifeRecord>()
                            .eq("bar_code", barCode)
                            .eq("user_id", userId)
                            .eq("life_status", BatteryStatus.RETURN_FACTORY.getCode())
                            .orderByDesc("ctime"));

                    BDBatteryDto bdBatteryDto = new BDBatteryDto();
                    bdBatteryDto.setBarCode(barCode);

                    DmsUser dmsUser = dmsUserMapper.selectById(userId);
                    if(Objects.nonNull(dmsUser)){
                        bdBatteryDto.setMobile(dmsUser.getMobile());
                        bdBatteryDto.setUserId(userId);
                        bdBatteryDto.setbDname(dmsUser.getUsername());
                    }

                    if(Objects.nonNull(dmsBatteryLifeRecord)){
                        bdBatteryDto.setCtime(dmsBatteryLifeRecord.getCtime());
                        bdBatteryDto.setDoorId(dmsBatteryLifeRecord.getDoor());

                        String cabinetSno = dmsBatteryLifeRecord.getCabinetSno();
                        Device device = deviceDao.selectById(cabinetSno);
                        if(Objects.nonNull(device)){
                            bdBatteryDto.setName(device.getName());
                        }

                        OperationRecord operationRecord = operationRecordDao.selectOne(new QueryWrapper<OperationRecord>()
                                .eq("sno", cabinetSno)
                                .eq("serial", dmsBatteryLifeRecord.getDoor())
                                .eq("type", OperationRecordType.PROHIBIT.getCode())
                                .orderByDesc("ctime")
                                );
                        if(Objects.nonNull(operationRecord)){
                            bdBatteryDto.setReason(operationRecord.getReason());
                        }

                        // 计算时间差
                        String dayDifference = TimeUtils.getDayDifference(dmsBatteryLifeRecord.getCtime(), new Date());
                        if(Objects.nonNull(dayDifference)){
                            bdBatteryDto.setDuration(Double.valueOf(dayDifference));
                        }

                    }
                    bdBatteryDtos.add(bdBatteryDto);
                }
            });
        }

        if(Objects.nonNull(bdBatteryDtos) && bdBatteryDtos.size() > 0){
            senddBBatteryMessage(bdBatteryDtos);
        }

    }

    private void senddBBatteryMessage(List<BDBatteryDto> list) {
        FileOutputStream fileOutputStream = null;
//        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        String filePath = "D:/data/";
        Date date = new Date();
        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        String fileName = "BD待返修电池资产日报" + fileTimeName.format(date) + ".xls";
        ExportHelper<BDBatteryDto, String> helper = new ExportHelper<>();

        String[] title = {"UID", "姓名", "电话", "操作时间", "电池条码", "操作站点", "操作仓门", "禁仓原因", "驻留时长(天)"};
        String[] properties = {"userId", "bDname", "mobile", "ctime", "barCode", "name", "doorId", "reason", "duration"};
        helper.setTitles(title);
        helper.setProperties(properties);
        try {
            String ExportFileTitleName = "默认";
            fileOutputStream = new FileOutputStream(filePath + fileName);
            ExportFileTitleName = fileName.substring(0, fileName.length() - 4);
            export(ExportFileTitleName, helper, list, fileOutputStream);
        } catch (FileNotFoundException e) {
            logger.error("###BD待返修电池资产日报导出数据异常Exception|{}",e);
        }

        String EmailTitle = fileName.substring(0, fileName.length() - 4);
        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getBDBatteryEmailAddress();// 收件人
        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getBDBatteryCCEmailAddress();//抄送人

        senddBBatteryMail(EmailTitle, fileName, filePath, to, toCC);
    }

    public void senddBBatteryMail(String EmailTtile, String fileName, String filePath,String[] addressee, String[] cc) {
        //开始发送邮件
        MailOperation send = new MailOperation();
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";
        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(addressee);
        mb.setToCarbonCopyAddress(cc);
        mb.setSubject(subject);
        mb.attachFile(filePath + fileName);
        try {
            String res = send.sendMail(mb);
            logger.info("###定时任务邮件发送邮件结果||{}", res);
        } catch (Exception e) {
            logger.error("###定时任务邮件发送邮件，Exception||{}",e);
        }
    }

}
