package com.gizwits.lease.dms.battery.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.device.service.IOperationRecordService;
import com.gizwits.lease.dms.dao.DmsBatteryStatisticDao;
import com.gizwits.lease.dms.entity.DmsBatteryStatistic;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * dms首页故障电池趋势统计
 */
@Component
@RestController
public class DmsStatBatteryTimer {

    Logger log = LoggerFactory.getLogger(DmsStatBatteryTimer.class);
    private static SimpleDateFormat format_ymdhms = new SimpleDateFormat("yyyy-MM-dd");// HH:mm:ss

    @Autowired
    private IDmsBatteryService dmsBatteryService;
    @Autowired
    private IOperationRecordService operationRecordService;
    @Autowired
    private DmsBatteryStatisticDao dmsBatteryStatisticDao;

    /**
     * 每天统计故障电池趋势
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "15 49 23 * * *")
    @RequestMapping(value = "/battery/Statistics",method = RequestMethod.POST)
    public void batteryStatistics() {
        String logPrefix = "###batteryStatistics 每天统计故障电池趋势";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Date nowDate = new Date();
        String timeStr = format_ymdhms.format(nowDate);
        //总数
        Integer countBattery = dmsBatteryService.getCountBatteryByTime(nowDate);
        //故障电池数   查询故障记录operation_record，根据电池去重，然后根据禁用原因判断是否是电池原因，是，记录电池数量
        Integer faultCount = operationRecordService.getFault(timeStr);

        //新增电池数
        Integer addBattery = dmsBatteryService.getAddBattery(timeStr);

        //丢失电池数
        Integer loseBattery = dmsBatteryService.getLoseBattery(timeStr);

        //电池故障率
        DecimalFormat df = new DecimalFormat("0.00");
        double activeBatteryProportion = faultCount / (double)countBattery * 100;
        Double faultBatteryRatio = Double.valueOf(df.format(activeBatteryProportion));

        DmsBatteryStatistic dmsBatteryStatistic = dmsBatteryStatisticDao.selectOne(
                new QueryWrapper<DmsBatteryStatistic>().like("ctime", timeStr));
        if(Objects.nonNull(dmsBatteryStatistic)){
            dmsBatteryStatistic.setUtime(nowDate);
            dmsBatteryStatistic.setFaultCount(faultCount);
            dmsBatteryStatistic.setLoseCount(loseBattery);
            dmsBatteryStatistic.setNewAdd(addBattery);
            dmsBatteryStatistic.setFaultRatio(faultBatteryRatio);
            dmsBatteryStatistic.setTotal(countBattery);
            dmsBatteryStatistic.updateById();
        } else {
            dmsBatteryStatistic = new DmsBatteryStatistic();
            dmsBatteryStatistic.setCtime(nowDate);
            dmsBatteryStatistic.setUtime(nowDate);
            dmsBatteryStatistic.setFaultCount(faultCount);
            dmsBatteryStatistic.setLoseCount(loseBattery);
            dmsBatteryStatistic.setNewAdd(addBattery);
            dmsBatteryStatistic.setFaultRatio(faultBatteryRatio);
            dmsBatteryStatistic.setTotal(countBattery);
            dmsBatteryStatistic.insert();
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }




}
