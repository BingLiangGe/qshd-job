package com.gizwits.lease.device.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.device.dao.CabinetDoorSnDao;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.CabinetDoorSn;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.utils.CabinetVersionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @description: 柜子数据收集
 * @author: zhousy
 * @create: 2020/07/28
 **/

@Component
@RestController
public class CabinetCollectScheduler {

    protected static Logger log = LoggerFactory.getLogger(CabinetCollectScheduler.class);

    @Autowired
    DeviceDao deviceDao;

    @Autowired
    DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    CabinetDoorSnDao cabinetDoorSnDao;


    /**
     * 每半小时执行一次
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void findUsingOrder() {
        long start = System.currentTimeMillis();
        log.info("###CabinetCollectScheduler 柜子数据采集=====》开始");
        //取所有在线柜子
        List<Device> devices = deviceDao.selectList(new QueryWrapper<Device>()
                .eq("type", DeviceType.CABINET.getType()).eq("online_status", DeviceOnlineStatus.ONLINE.getCode()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        Date nowDate = new Date();
        if(Objects.nonNull(devices)){
            for(Device device : devices) {
                boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);
                if ("v1".equals(device.getHwVer()) && Objects.isNull(device.getGizDid()) || "39352990457441340922".equals(device.getSno())) {
                    continue;
                }
                // 取整柜数据

                BoliweiStateRParam boliweiStateRParam = null;
                try {
                    boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(device, 10000);
                } catch (Exception e) {
                    log.error("整柜查询异常|柜子Mac：{}",device.getMac(), e);
                }

                if (Objects.nonNull(boliweiStateRParam)) {
                    List<BoliweiStateRParam.Door> doors = boliweiStateRParam.getDoors();
                    if (Objects.nonNull(doors)) {

                        ArrayList<CabinetDoorSn> cabinetDoorSns = new ArrayList<>();
                        doors.forEach(door -> {
                            String sn = door.getSn();
                            Integer index = door.getIndex();
                            Integer banstat = door.getBanstat();
                            BigDecimal energy_left = door.getEnergy_left();
                            Boolean if_sudden_change = door.getIf_sudden_change();
                            CabinetDoorSn cabinetDoorSn = new CabinetDoorSn();
                            cabinetDoorSn.setCtime(nowDate);
                            cabinetDoorSn.setDoorEnable(banstat);
                            cabinetDoorSn.setDoorId(index);
                            if (Objects.nonNull(energy_left)) {
                                cabinetDoorSn.setEnergyLeft(energy_left.intValue());
                            }
                            cabinetDoorSn.setMac(device.getMac());
                            cabinetDoorSn.setName(device.getName());
                            cabinetDoorSn.setSn(sn);
                            if(Objects.nonNull(if_sudden_change) && if_sudden_change){
                                cabinetDoorSn.setIfSuddenChange(1);
                            }
                            cabinetDoorSns.add(cabinetDoorSn);
                        });
                        cabinetDoorSnDao.insertBatchSomeColumn(cabinetDoorSns);

                    }
                }

            }
        }
        long end = System.currentTimeMillis();
        long time = end - start;
        log.info("###CabinetCollectScheduler 柜子数据采集=====》结束,耗时-{}",time);
    }

}
