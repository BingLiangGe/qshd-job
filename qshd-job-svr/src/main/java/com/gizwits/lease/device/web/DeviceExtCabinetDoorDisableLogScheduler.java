package com.gizwits.lease.device.web;

import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : DeviceExtCabinetDoorDisableLogScheduler
 * @date :     2020/4/26 14:38
 * @description : 自动解禁仓门
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
@Component
public class DeviceExtCabinetDoorDisableLogScheduler {

    Logger log = LoggerFactory.getLogger(DeviceExtCabinetDoorDisableLogScheduler.class);

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    /**
     * 定时查询并下发指令查询整柜
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "45 */2 * * * ?")
    public void sendCabinetDisableLogQuery(){
        String logPrefix = "###sendCabinetDisableLogQuery 定时查询并下发指令查询整柜";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        try {
            deviceExtCabinetDoorService.sendCabinetDisableLogQuery();
        }catch (Exception e){
            log.error("定时查询禁仓回访并下发指令查询整柜异常");
            log.error("{}",e);
        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }
}
