package com.gizwits.lease.message.job;

import com.gizwits.lease.dms.service.IDmsBatteryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.ParseException;

/**
 * 失联电池
 */
@Component
public class EmailMessageSendLostBattery {

    Logger log = LoggerFactory.getLogger(EmailMessageSendLostBattery.class);

    @Autowired
    private IDmsBatteryService dmsBatteryService;



//    @Scheduled( fixedRate = 1000*60*1000)
    //每天23点50分执行统计
    @Scheduled(cron = "0 20 23 1/1 * ? ")
    public void  startSendLostBattery() throws ParseException {
        String logPrefix = "###startSendLostBattery 失联电池";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        dmsBatteryService.lostBttery();

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }
}
