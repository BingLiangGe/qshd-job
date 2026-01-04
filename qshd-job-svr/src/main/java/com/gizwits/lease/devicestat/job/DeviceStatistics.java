package com.gizwits.lease.devicestat.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.dao.CabinetEnergyDao;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.CabinetEnergy;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCabinetLowBaterryInfo;
import com.gizwits.lease.device.entity.dto.CabinetEnergyDto;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.HttpUtils;
import com.gizwits.lease.util.SpecialProduct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @BelongsProject: qshd_prod
 * @BelongsPackage: com.gizwits.lease.devicestat.job
 * @Author: Micheal.chen
 * @CreateTime: 2018-09-05 11:17
 * @Description: 柜子中的电池和订单中的电池数据统计
 */
@Component
@RestController
public class DeviceStatistics {

    Logger log = LoggerFactory.getLogger(DeviceStatistics.class);

    @Autowired
    private RedisService redisService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceDao deviceDao;


    @Autowired
    private CabinetEnergyDao cabinetEnergyDao;


    /**
     * 每天统计柜子使用的电量情况
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 10 0 * * *")
    @RequestMapping("/saveCabinetDayEnergy")
    public void dailyStatisticsEnergy() {
        String logPrefix = "###dailyStatisticsEnergy 每天统计柜子使用的电量情况";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        QueryWrapper<Device> wrapperLaunch = new QueryWrapper<Device>();
        wrapperLaunch.eq("type", DeviceType.CABINET.getType())
                .eq("online_status", 1)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());

        List<Device> deviceCabinetList = deviceDao.selectList(wrapperLaunch);

        List<CabinetEnergyDto> cabinetEnergyList = new ArrayList<>();
        for (Device cabinet : deviceCabinetList) {
            String mac = cabinet.getMac();
            String sno = cabinet.getSno();
            JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac);
            if (!Objects.isNull(status)) {
                BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
                BigDecimal cabinetEner = heartAParam.getEnergy();
                CabinetEnergyDto cabinetEnergyDto = new CabinetEnergyDto();
                cabinetEnergyDto.setMac(mac);
                cabinetEnergyDto.setSno(sno);
                cabinetEnergyDto.setCurrentEnergy(cabinetEner);
                cabinetEnergyList.add(cabinetEnergyDto);

            }
        }

        for (CabinetEnergyDto ce : cabinetEnergyList) {
            QueryWrapper<CabinetEnergy> cabinetEnergyQueryWrapper = new QueryWrapper<>();
            cabinetEnergyQueryWrapper.
                    eq("sno", ce.getSno()).
                    orderByDesc("utime");
            CabinetEnergy lastTimeElectricityStat = cabinetEnergyDao.selectOne(cabinetEnergyQueryWrapper);

            CabinetEnergy cabinetEnergy = new CabinetEnergy();
            cabinetEnergy.setElectricity(ce.getCurrentEnergy());
            cabinetEnergy.setMac(ce.getMac());
            cabinetEnergy.setSno(ce.getSno());
            cabinetEnergy.setCtime(new Date());
            cabinetEnergy.setUtime(new Date());

            if (Objects.isNull(lastTimeElectricityStat)) {
                cabinetEnergy.setDayuse(new BigDecimal(0d));
            } else {
                BigDecimal lastTimeElectricity = lastTimeElectricityStat.getElectricity();
                BigDecimal dayUsebigDecimal = ce.getCurrentEnergy().subtract(lastTimeElectricity);
                dayUsebigDecimal = dayUsebigDecimal.setScale(2, RoundingMode.HALF_UP);
                cabinetEnergy.setDayuse(dayUsebigDecimal);
            }
            cabinetEnergyDao.insert(cabinetEnergy);

        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "#{cronConfig.getEveryFiveMin()}")
    public void pushDDCabinetLowBatter() {
        String logPrefix = "###pushDDCabinetLowBatter 补仓提醒通知";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        List<Device> cabinetDevList = deviceService.getAllOnLineCabinetDevice();
        SimpleDateFormat format_ymdhms = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss
        int count = 0;
        for (Device cabinetDev : cabinetDevList) {
            DeviceCabinetLowBaterryInfo deviceCabinetLowBaterryInfo = redisService.getDeviceCabinetLowBaterry(cabinetDev.getMac());

            if (Objects.nonNull(deviceCabinetLowBaterryInfo)) {

                if (count % 18 == 0) {
                    try {
                        Thread.sleep(60000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                String textMsg = "{ \"msgtype\": \"text\"," +
                        " \"text\": " +
                        "{\"content\":" +
                        "\" 【单柜低可用电池预警】\n" +
                        "<上报时间> " + format_ymdhms.format(deviceCabinetLowBaterryInfo.getWarningTime()) + "\n" +
                        "<预警站点> " + deviceCabinetLowBaterryInfo.getCabinetName() + "\n" +
                        "<电柜地址> " + deviceCabinetLowBaterryInfo.getCabinetAddress() + "\n" +
                        "<剩余电池数> " + deviceCabinetLowBaterryInfo.getRemaining() + "\n" +
                        "<可用电池数> " + deviceCabinetLowBaterryInfo.getBorrowAvail() + "\n" +
                        "\"}}";


                try {
                    String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
                    String url = HttpUtils.WEBHOOK_TOKEN_TEST;
                    if ("prod".equals(pushType)) {
                        url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDLowBatteryWarring();
                    } else {
                        url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
                    }
                    String msg = HttpUtils.sendPushMes(url, textMsg);
                    redisService.cachelowBatteryCabinetMsgExpire(cabinetDev.getMac());
                    log.info("{}  msg = {}", logPrefix , msg);

                } catch (Exception e) {
                    e.printStackTrace();

                }
                count++;

                redisService.deleteCacheDeviceCabinetLowBaterryInfo(cabinetDev.getMac());
            }
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }


}
