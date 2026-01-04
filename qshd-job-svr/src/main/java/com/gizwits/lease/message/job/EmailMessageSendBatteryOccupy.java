package com.gizwits.lease.message.job;

import com.gizwits.lease.order.service.OrderBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 占用电池定时发送数据
 */
@Component
@RestController
public class EmailMessageSendBatteryOccupy {
    Logger log = LoggerFactory.getLogger(EmailMessageSendBatteryOccupy.class);

    @Autowired
    private OrderBaseService orderBaseService;


//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 0 6 * * ?")
    public void  startSendBatteryOccupy() throws IOException {
        long startTime = System.currentTimeMillis();
        log.info("###startSendBatteryOccupy  占用电池定时发送数据  开始");
        orderBaseService.handOrderBase();
        log.info("###startSendBatteryOccupy  占用电池定时发送数据  结束  耗时{}/毫秒", (System.currentTimeMillis() - startTime) );
    }

    @RequestMapping("/startSendBatteryOccupy")
    public void startSendBatteryOccupy(String pwd) throws IOException {
        log.info("###startSendBatteryOccupy 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            startSendBatteryOccupy();
        }else{
            log.info("###startSendBatteryOccupy 手动触发失败、密码不对");
        }
    }

    @Scheduled(cron = "0 0 10 * * ?")
    public void  startSendBatteryOccupyTen(){
        long startTime = System.currentTimeMillis();
        log.info("###startSendBatteryOccupyTen  占用电池定时10点发送短信  开始");
        orderBaseService.tenHandOrderBase();
        log.info("###startSendBatteryOccupy  占用电池定时10点发送短信  结束  耗时{}/毫秒", (System.currentTimeMillis() - startTime) );
    }

    @RequestMapping("/startSendBatteryOccupyTen")
    public void startSendBatteryOccupyTen(String pwd){
        log.info("###startSendBatteryOccupyTen 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            startSendBatteryOccupyTen();
        }else{
            log.info("###startSendBatteryOccupyTen 手动触发失败、密码不对");
        }
    }

    @Scheduled(cron = "0 0 15 * * ?")
    public void  startSendBatteryOccupyFifteen() {
        long startTime = System.currentTimeMillis();
        log.info("###startSendBatteryOccupyFifteen  占用电池定时15点发送短信  开始");
        orderBaseService.fifteenHandOrderBase();
        log.info("###startSendBatteryOccupyFifteen  占用电池定时15点发送短信  结束  耗时{}/毫秒", (System.currentTimeMillis() - startTime) );
    }

    @RequestMapping("/startSendBatteryOccupyFifteen")
    public void startSendBatteryOccupyFifteen(String pwd) {
        log.info("###startSendBatteryOccupyFifteen 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            startSendBatteryOccupyFifteen();
        }else{
            log.info("###startSendBatteryOccupyFifteen 手动触发失败、密码不对");
        }
    }

    @Scheduled(cron = "0 0 11 * * ?")
    public void  startSendBatteryOccupyEleven(){
        long startTime = System.currentTimeMillis();
        log.info("###startSendBatteryOccupyEleven  占用电池定时11点发送短信  开始");
        orderBaseService.elevenHandOrderBase();
        log.info("###startSendBatteryOccupyEleven  占用电池定时11点发送短信  结束  耗时{}/毫秒", (System.currentTimeMillis() - startTime) );
    }

    @RequestMapping("/startSendBatteryOccupyEleven")
    public void startSendBatteryOccupyEleven(String pwd){
        log.info("###startSendBatteryOccupy 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            startSendBatteryOccupyEleven();
        }else{
            log.info("###startSendBatteryOccupy 手动触发失败、密码不对");
        }
    }


    // BD电池数据统计
    @Scheduled(cron = "0 15 6 * * ?")
    public void  bDBatteryPush(){
        long startTime = System.currentTimeMillis();
        log.info("###dBBatteryPush DB手中电池推送  开始");
        orderBaseService.dBBatteryPush();
        log.info("###dBBatteryPush  DB手中电池推送  结束  耗时{}/毫秒", (System.currentTimeMillis() - startTime) );
    }

    @RequestMapping("/BDBatteryPush")
    public void bDBatteryPush(String pwd){
        log.info("###dBBatteryPush 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            bDBatteryPush();
        }else{
            log.info("###dBBatteryPush 手动触发失败、密码不对");
        }
    }

}
