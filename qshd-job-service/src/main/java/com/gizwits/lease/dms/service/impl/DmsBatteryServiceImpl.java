package com.gizwits.lease.dms.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dao.DmsBatteryMapper;
import com.gizwits.lease.dms.dao.DmsUserMapper;
import com.gizwits.lease.dms.device.dto.LostBatteryDto;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.dto.OrderBaseOccupyDto;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.JxlExcelUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * dms电池设备表 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
@Service
public class DmsBatteryServiceImpl implements IDmsBatteryService {
//
    Logger logger = LoggerFactory.getLogger(DmsBatteryServiceImpl.class);


    @Autowired
    private DmsUserMapper dmsUserMapper;


    @Autowired
    DmsBatteryMapper batteryDao;

    @Autowired
    DeviceService cabinetDeviceService;


    @Autowired
    private UserDao userDao;


    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private CompanyUserService companyUserService;


    @Autowired
    private DmsBatteryMapper dmsBatteryMapper;

    public List<DmsBattery> getNotInOrderBattery() {
        return batteryDao.getNotInOrderBattery();
    }
    @Override
    public void lostBttery() throws ParseException {
        List<DmsBattery> list = getNotInOrderBattery();
        List<LostBatteryDto> lostBatteryDtos = new ArrayList<>();
        for(DmsBattery dmsBattery :list ){
//            String mac = dmsBattery.getMac();
//            JSONObject status = null;
//            if(mac != null){
//                status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, mac);
//            }



            Integer userId = null ;
            String mobile = null;
            String userName= "";
            String person = "";
            String companyNmae = "--";
            Integer personId = null;
            String personMobile = "";
            //获取最后上报时间
//            if(status != null){
//                Date upTime = status.getDate("status_time");

            Date upTime = dmsBattery.getUtime();
            long hour = DateUtil.differentDaysByMillisecond(new Date(),upTime);
            if(hour < 15){
                continue;
            }
            OrderBase orderBase = orderBaseDao.selectOne(new QueryWrapper<OrderBase>()
                    .eq("bar_sn",dmsBattery.getBarCode())
                    .orderByDesc("ctime"));
            if(orderBase != null){
                userId = orderBase.getUserId();
                User user = userDao.selectById(userId);
                if(Objects.isNull(user)){
                    continue;
                }
                mobile = user.getMobile();
                userName = user.getNickname();
                //判断是否企业用户
                CompanyUser companyUser = companyUserService.getCompanyUser(userId);
                if(Objects.nonNull(companyUser)){
                    companyNmae = companyUser.getCompanyName();
                }
            }
            DmsUser dmsUser = dmsUserMapper.selectById(dmsBattery.getUserId());
            if(dmsUser != null){
                personId = dmsUser.getId();
                personMobile = dmsUser.getMobile();
                person = dmsUser.getUsername();
            }

//                if(orderBase == null && dmsUser == null){
//                    continue;
//                }
//                    if(Objects.isNull(dmsUser)){
//                        continue;
//                    }
//                }

            if(hour > 15 && hour < 24){
                //判断二次失联再次发送短信
                if(dmsBattery.getShortStatus().equals(IsTrueEnum.TRUE.getCode())){
                    if(dmsBattery.getMailStatus().equals(IsTrueEnum.TRUE.getCode())){
                        int[] days = DateUtil.getTimeIntervalArray(new Date() ,dmsBattery.getMailTime());
                        int d = days[2];
                        if(d >= 0 && d < 11){
                            continue;
                        }
                    }else{
                        continue;
                    }
                }
//                    sendingSMS(dmsBattery,mobile);
                logger.warn("发送短信{}", mobile);
            }else if(hour >= 24){
                //判断二次失联再次发送邮件
                if(dmsBattery.getMailStatus().equals(IsTrueEnum.TRUE.getCode())){
                    int[] days = DateUtil.getTimeIntervalArray(new Date() ,dmsBattery.getMailTime());
                    int d = days[2];
                    if(d >= 0 && d < 11){
                        continue;
                    }
                }
                LostBatteryDto lostBatteryDto = new LostBatteryDto();
                lostBatteryDto.setBarCode(dmsBattery.getBarCode());
                lostBatteryDto.setMoblie(mobile);
                lostBatteryDto.setFinalTime(upTime);
                lostBatteryDto.setNowDate(new Date());
                lostBatteryDto.setStatus(BatteryStatus.get(dmsBattery.getStatus()).getDesc());
                lostBatteryDto.setUserId(userId);
                lostBatteryDto.setUserName(userName==""?"--":userName);
                lostBatteryDto.setPerson(person==""?"--":person);
                lostBatteryDto.setCompanyNmae(companyNmae);
                lostBatteryDto.setPersonId(personId);
                lostBatteryDto.setPersonMobile(personMobile);

                dmsBattery.setMailStatus(IsTrueEnum.TRUE.getCode());
                dmsBattery.setMailTime(new Date());
                dmsBatteryMapper.updateById(dmsBattery);
                lostBatteryDtos.add(lostBatteryDto);
            }
//            }else{ //如果一次都没有上报过 直接判断为大于24小时
//                DmsUser dmsUser = dmsUserService.selectById(dmsBattery.getUserId());
//                lostBatteryDto.setBarCode(dmsBattery.getBarCode());
//                if(Objects.isNull(dmsUser)){
//                    lostBatteryDto.setMoblie(null);
//                    lostBatteryDto.setPerson(null);
//                }else{
//                    lostBatteryDto.setMoblie(dmsUser.getMobile());
//                    lostBatteryDto.setPerson(dmsUser.getUsername());
//                }
//                lostBatteryDto.setNowDate(new Date());
//                lostBatteryDto.setStatus(BatteryStatus.get(dmsBattery.getStatus()).getDesc());
//                lostBatteryDto.setCompanyNmae(companyNmae);
//
//
//                dmsBattery.setMailStatus(IsTrueEnum.TRUE.getCode());
//                dmsBattery.setMailTime(new Date());
//                updateById(dmsBattery);
//            }

        }
        if(lostBatteryDtos.size() > 0){
            sendMessage(lostBatteryDtos);
        }
    }

    private void sendMessage(List<LostBatteryDto> list){
        FileOutputStream fileOutputStream ;
        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        Date date = new Date();
        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        String fileName = "电池失联数据"+fileTimeName.format(date) + ".xls";
        ExportHelper<OrderBaseOccupyDto, String> helper = new ExportHelper<>();

        String[] title = {"日期", "条码", "最后上报时间", "最后状态","最后关联人",

                "关联人电话",  "关联人微信","企业名称","电池负责人id","负责人联系电话","电池负责人","备注"};
        String[] properties = {"nowDate", "barCode", "finalTime", "status", "userId",
                "moblie",  "userName","companyNmae","personId","personMobile","person","remarks"};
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
        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getToLostEmailAddress();// 收件人
        logger.warn("to:{}", JSONObject.toJSONString(to));
//        String[] to = {"wangwei@qishihuandian.com"};// 收件人
        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getToLostCCEmailAddress();//抄送人
        logger.warn("toCC:{}", JSONObject.toJSONString(toCC));
        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        mb.attachFile(filePath+fileName);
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
            logger.error(e.getMessage());
        }
    }

    @Override
    public Integer getCountBatteryByTime(Date time) {
        ArrayList<Integer> list = new ArrayList<>();
        list.add(BatteryStatus.IN_WAREHOUSE.getCode());
        list.add(BatteryStatus.OPERATOR.getCode());
        list.add(BatteryStatus.SERVICE_CABINET.getCode());
        list.add(BatteryStatus.SERVICE_ORDER.getCode());
        list.add(BatteryStatus.RETURNED_FACTORY.getCode());
        list.add(BatteryStatus.LOSS.getCode());
        QueryWrapper<DmsBattery> wrapper = new QueryWrapper<>();
        wrapper. in("status", list);
        wrapper.eq("is_cancellation",1);
        wrapper.le("initial_time",time);
        wrapper.eq("is_deleted",0);
        Integer count1 = batteryDao.selectCount(wrapper);
        count1 = count1 != null ? count1 : 0;

        //首次入库时间为null
        QueryWrapper<DmsBattery> wrapper2 = new QueryWrapper<>();
        wrapper2. in("status", list).eq("is_cancellation",1).isNull("initial_time").eq("is_deleted",0);
        Integer count2 = batteryDao.selectCount(wrapper2);
        count2 = count2 != null ? count2 : 0;
        return count1+count2;
    }

    @Override
    public Integer getAddBattery(String time) {
        QueryWrapper<DmsBattery> wrapper = new QueryWrapper<>();
        ArrayList<Integer> list = new ArrayList<>();
        list.add(BatteryStatus.IN_WAREHOUSE.getCode());
        list.add(BatteryStatus.OPERATOR.getCode());
        list.add(BatteryStatus.SERVICE_CABINET.getCode());
        list.add(BatteryStatus.SERVICE_ORDER.getCode());
        list.add(BatteryStatus.RETURNED_FACTORY.getCode());
        list.add(BatteryStatus.LOSS.getCode());
        wrapper. in("status", list);
        wrapper.eq("is_cancellation",1);
        wrapper.like("initial_time",time);
        wrapper.eq("is_deleted",0);
        int i = dmsBatteryMapper.selectCount(wrapper);
        return i;
    }

    @Override
    public Integer getLoseBattery(String time) {
        QueryWrapper<DmsBattery> wrapper = new QueryWrapper<>();
        wrapper.eq("status",BatteryStatus.LOSS.getCode());
        wrapper.like("utime",time);
        wrapper.eq("is_cancellation",1);
        wrapper.eq("is_deleted",0);
        return dmsBatteryMapper.selectCount(wrapper);
    }
}
