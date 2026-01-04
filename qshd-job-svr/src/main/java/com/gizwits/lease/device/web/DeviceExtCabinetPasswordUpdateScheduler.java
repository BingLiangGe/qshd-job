package com.gizwits.lease.device.web;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @Author: zsy
 * @CreateTime: 2019/1/22
 * @Description: 更新柜子密码
 */

@Component
@RestController
public class DeviceExtCabinetPasswordUpdateScheduler extends BaseController {

    private final Logger log = LoggerFactory.getLogger(DeviceExtCabinetPasswordUpdateScheduler.class);

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceService deviceService;


//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 20 5 * * ?")
    public void sendPassword() {
        /**
         * 凌晨4点所有在线的柜子下发新密码
         */
        String logPrefix = "###sendPassword 更新柜子密码开始时间 定时查询并下发指令查询整柜";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        //查询所有后台下发密码的柜子
        QueryWrapper<Device> wrapper = new QueryWrapper<>();
        wrapper.eq("online_status", DeviceOnlineStatus.ONLINE.getCode())
                .eq("type",1)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        List<Device> devices = deviceDao.selectList(wrapper);
        for(Device device : devices){
            String random = RandomStringUtils.random(8, new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'});
            /*boolean b = false;
            int i = 0;
            do {
                i++;
                b = deviceService.sendPassword(device, random);
            } while (!b && i > 3);*/  //失败循环3次
            if(Objects.nonNull(device)){
                deviceService.sendPassword(device, random);
            }
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

}