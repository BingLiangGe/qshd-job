package com.gizwits.lease.device.web;


import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.battery.dto.BatteryDoubtLossListDto;
import com.gizwits.lease.device.dao.BatteryDoubtLossDao;
import com.gizwits.lease.device.entity.BatteryDoubtLoss;
import com.gizwits.lease.device.service.BatteryDoubtLossService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.web
 * @Author: Fuzball
 * @CreateTime: 2019/1/16 14:20
 * @Description: 可疑企业用户丢失电池
 */
@Component
@RestController
public class BatteryDoubtLossScheduler extends BaseController {

    Logger log = LoggerFactory.getLogger(BatteryDoubtLossScheduler.class);

    @Autowired
    private BatteryDoubtLossService batteryDoubtLossService;

    @Autowired
    private BatteryDoubtLossDao doubtLossDao;

//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 2 6 * * ?")
    public void findUsingOrder() {
        String logPrefix = "###findUsingOrder ";
        log.info("{}  开始", logPrefix);
        long times  = System.currentTimeMillis();

        BatteryDoubtLoss batteryDoubtLoss;
        List<BatteryDoubtLoss> lossList = new ArrayList<>();
        List<BatteryDoubtLossListDto> listDtos = this.listUsingOrder();
        Date time = new Date();
        for (BatteryDoubtLossListDto loss : listDtos) {
            if (Objects.isNull(loss.getLossOrderNo())) {
                //判断为null，表示没有插入过数据，进行插入
                batteryDoubtLoss = new BatteryDoubtLoss();
                batteryDoubtLoss.setCtime(loss.getCtime());
                batteryDoubtLoss.setUtime(time);
                batteryDoubtLoss.setUserId(loss.getUserId());
                batteryDoubtLoss.setUsername(loss.getUsername());
                batteryDoubtLoss.setOrderNo(loss.getOrderNo());
                if (Objects.nonNull(loss.getOrderBaSn())) {
                    batteryDoubtLoss.setOrderBaSn(loss.getOrderBaSn());
                } else {
                    batteryDoubtLoss.setOrderBaSn(loss.getOrderExtBatteryBarCode());
                }
                batteryDoubtLoss.setOrderCommad(loss.getOrderCommad());
                batteryDoubtLoss.setOrderRemark(loss.getOrderRemark());
                batteryDoubtLoss.setCompanyId(loss.getCompanyId());
                batteryDoubtLoss.setCompanyName(loss.getCompanyName());
                batteryDoubtLoss.setCompanyFee(loss.getCompanyFee());
                batteryDoubtLoss.setCabinetMac(loss.getCabinetMac());
                batteryDoubtLoss.setDeviceMacName(loss.getDeviceMacName());
                batteryDoubtLoss.setDeviceSnoName(loss.getDeviceSnoName());
                batteryDoubtLoss.setIsDeleted(loss.getLossIsDeleted());
                batteryDoubtLoss.setOrderStatus(loss.getOrderStatus());
                batteryDoubtLoss.setIsDeleted(loss.getLossIsDeleted());
                lossList.add(batteryDoubtLoss);
            } else {
                //有订单号，则为已写入过的数据，只做更新
                batteryDoubtLoss = new BatteryDoubtLoss();
                batteryDoubtLoss.setUtime(time);
                batteryDoubtLoss.setUserId(loss.getUserId());
                batteryDoubtLoss.setUsername(loss.getUsername());
                batteryDoubtLoss.setOrderNo(loss.getOrderNo());
                if (Objects.nonNull(loss.getOrderBaSn())) {
                    batteryDoubtLoss.setOrderBaSn(loss.getOrderBaSn());
                } else {
                    batteryDoubtLoss.setOrderBaSn(loss.getOrderExtBatteryBarCode());
                }
                batteryDoubtLoss.setOrderCommad(loss.getOrderCommad());
                batteryDoubtLoss.setOrderRemark(loss.getOrderRemark());
                batteryDoubtLoss.setCompanyId(loss.getCompanyId());
                batteryDoubtLoss.setCompanyName(loss.getCompanyName());
                batteryDoubtLoss.setCompanyFee(loss.getCompanyFee());
                batteryDoubtLoss.setCabinetMac(loss.getCabinetMac());
                batteryDoubtLoss.setDeviceMacName(loss.getDeviceMacName());
                batteryDoubtLoss.setDeviceSnoName(loss.getDeviceSnoName());
                batteryDoubtLoss.setIsDeleted(loss.getLossIsDeleted());
                batteryDoubtLoss.setOrderStatus(loss.getOrderStatus());
                batteryDoubtLoss.setStatus(loss.getLossStatus());
                batteryDoubtLoss.setIsDeleted(loss.getLossIsDeleted());
                lossList.add(batteryDoubtLoss);
            }
        }
        batteryDoubtLossService.saveOrUpdateBatch(lossList);
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - times) );
    }
    /**
     * 逻辑分析
     * 统计所有昨天依旧在使用中的订单
     */
    private List<BatteryDoubtLossListDto> listUsingOrder() {
        Integer usingDay = SysConfigUtils.get(CommonSystemConfig.class).getBatteryDoubtLoseDay();
        log.warn("查询{}天前", usingDay);
        //获取昨天使用中的订单
        List<BatteryDoubtLossListDto> list = doubtLossDao.listYesterdayUsingOrder(usingDay);
        return list;
    }

}