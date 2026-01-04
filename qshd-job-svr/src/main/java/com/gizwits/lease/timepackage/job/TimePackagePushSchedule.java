package com.gizwits.lease.timepackage.job;

import com.gizwits.lease.message.entity.SysMessageUserPrivate;
import com.gizwits.lease.message.entity.dto.PushUserDto;
import com.gizwits.lease.message.service.SysMessageUserPrivateService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : TimePackagePushSchedule
 * @date :     2020/6/11 10:37
 * @description : 月卡到期提醒，消息推送
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
@Component
public class TimePackagePushSchedule {
    private static Logger log = LoggerFactory.getLogger(TimePackagePushSchedule.class);

    @Autowired
    private SysMessageUserPrivateService privateService;

    @Autowired
    private OrderBaseDao orderBaseDao;
    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    /**
     * 续费提醒   月卡到期当天，且账号再无有效月卡，并还有进行中订单的用户，续费和还电提醒；点击打开骑士换电App；
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 0 7 * * ?")
    public void pushTimePackageExpire() {
        String logPrefix = "###pushTimePackageExpire 续费提醒   月卡到期当天，且账号再无有效月卡，并还有进行中订单的用户，续费和还电提醒；点击打开骑士换电App";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Calendar fromDate = Calendar.getInstance();
        //fromDate.add(Calendar.DATE, -1);//取24点
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        String startTime = sdf.format(fromDate.getTime());
        //查找使用中的订单用户并过滤有效月卡的用户
        //查找
        List<PushUserDto> orderBaseList =orderBaseDao.getUsingOrderToPush(startTime);
        log.info("###pushTimePackageExpire 续费提醒月卡到期当天，且账号再无有效月卡，推送人数="+(orderBaseList==null?0:orderBaseList.size()));

        if(CollectionUtils.isNotEmpty(orderBaseList)){
            for (PushUserDto dto:orderBaseList){
                if(dto!=null){
                    SysMessageUserPrivate sysMessageUserPrivate=new SysMessageUserPrivate();
                    sysMessageUserPrivate.setUserId(dto.getUserId());
                    sysMessageUserPrivate.setCtime(new Date());
                    sysMessageUserPrivate.setTitle("月卡到期通知");
                    sysMessageUserPrivate.setContent("亲爱的骑士，您的骑士换电月卡今天到期，为避免影响换电，建议购买新月卡！谢谢您的使用，祝快乐每一天");
                    sysMessageUserPrivate.setIsRead(0);
                    //这里写死了 boliwei 账户ID
                    sysMessageUserPrivate.setFormId(201145);
                    sysMessageUserPrivate.setFromName("系统消息");
                    privateService.createPrivateMsg(sysMessageUserPrivate);
                }
            }
        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }
    /**
     * 续费提醒 月卡即将到期（到期前两天），且账户再无有效月卡的用户，发送续费提醒短信及推送消息；点击打开骑士换电App；
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 0 8 * * ?")
    public void pushTimePackageExpire2() {
        String logPrefix = "###pushTimePackageExpire2 续费提醒 月卡即将到期（到期前两天），且账户再无有效月卡的用户，发送续费提醒短信及推送消息；点击打开骑士换电App";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Calendar fromDate = Calendar.getInstance();
        fromDate.add(Calendar.DATE, 1);//取24点
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        String startTime = sdf.format(fromDate.getTime());
        //查找使用中的订单用户并过滤有效月卡的用户

        List<PushUserDto> list= timePackageOrderDao.getTimePackageOrderNoExpire(startTime);
        log.info("###pushTimePackageExpire2 续费提醒 月卡即将到期（到期前两天），推送人数="+(list==null?0:list.size()));

        if(CollectionUtils.isNotEmpty(list)){
            for (PushUserDto dto:list){
                if(dto != null){
                    SysMessageUserPrivate sysMessageUserPrivate=new SysMessageUserPrivate();
                    sysMessageUserPrivate.setUserId(dto.getUserId());
                    sysMessageUserPrivate.setCtime(new Date());
                    sysMessageUserPrivate.setTitle("月卡到期通知");
                    sysMessageUserPrivate.setContent("亲爱的骑士，您的骑士换电月卡3天后到期，为避免影响换电，建议购买新月卡！谢谢您的使用，祝快乐每一天");
                    sysMessageUserPrivate.setIsRead(0);
                    //这里写死了 boliwei 账户ID
                    sysMessageUserPrivate.setFormId(201145);
                    sysMessageUserPrivate.setFromName("系统消息");
                    privateService.createPrivateMsg(sysMessageUserPrivate);
                }
            }
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

}
