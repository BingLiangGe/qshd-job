package com.gizwits.lease.stat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.stat.dao.StatDeviceTrendDao;
import com.gizwits.lease.stat.entity.StatDeviceTrend;
import com.gizwits.lease.stat.entity.StatUserTrend;
import com.gizwits.lease.stat.service.StatDeviceTrendService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.ObjectUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 设备趋势统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-11
 */
@Service
public class StatDeviceTrendServiceImpl implements StatDeviceTrendService {

    //这两个日志不合理
    protected static Logger loggerStat = LoggerFactory.getLogger(StatUserTrend.class);

    protected static Logger loggerDevice = LoggerFactory.getLogger("DEVICE_LOGGER");

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private StatDeviceTrendDao statDeviceTrendDao;

    @Override
    public void setDataForStatDeviceTrend() {

        Calendar date = Calendar.getInstance();
        Calendar today = Calendar.getInstance();


        QueryWrapper<Device> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("ctime").last("limit 1");

        // 获取最早的设备创建时间
        List<Device> earliestDevices = deviceDao.selectList(wrapper);
        if(earliestDevices.isEmpty()){
            loggerStat.info("<=============没有设备，不需要统计stat_device_trend===============>");
            return;
        }else {
            // 查看是否统计过
            if(statDeviceTrendDao.selectCount(null)>0){
                // 如果统计过，那么检查最近一个月是否有统计
                date.add(Calendar.MONTH, -1);
            }else {
                // 如果没统计过，那么从最早开始统计
                date.setTime(earliestDevices.get(0).getCtime());
            }
        }
        DateUtil.getDayStartTime(date);
        DateUtil.getDayStartTime(today);

        //查询设备中存在的ownerId的List
        List<Integer> idList = deviceDao.getDiffOwnerId();
        //逐日统计
        for(;!date.after(today);date.add(Calendar.DATE, 1)) {
            Date dateStartTime = date.getTime();
            Date yesterdayStartTime = DateKit.addDate(dateStartTime, -1);
            if(this.statRecordExist(yesterdayStartTime)){
                loggerStat.info(DateKit.getTimestampString(yesterdayStartTime) + "<=============已统计过，无需统计stat_device_trend===============>");
                continue;
            }
            loggerStat.info(DateKit.getTimestampString(yesterdayStartTime) + "<=============开始录入信息到stat_device_trend===============>");
            for (int i = 0; i < idList.size(); ++i) {
                Integer ownerId = idList.get(i);
                try {
                    loggerDevice.info(ownerId + "的statDeviceTrend录入开始");
                    setDataForDeviceTrendForOwnerId(dateStartTime, yesterdayStartTime, ownerId);
                    loggerDevice.info(ownerId + "的statDeviceTrend录入结束");
                } catch (Exception e) {
                    loggerDevice.error("入库失败的sysUserId:" + ownerId + "=========" + e);
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean statRecordExist(Date ctime) {
        QueryWrapper<StatDeviceTrend> wrapper = new QueryWrapper<StatDeviceTrend>().apply("date(ctime)= {0}", DateFormatUtils.format(ctime, "yyyy-MM-dd"));
        Integer count = statDeviceTrendDao.selectCount(wrapper);
        return count > 0;
    }


    public void setDataForDeviceTrendForOwnerId(Date todayStartTime, Date yesterdayStartTime, Integer ownerId) {
        //查询sysUserId对应的所有productId
        List<Integer> productIdList = deviceDao.getProductId(ownerId);
        for (int j = 0; j < productIdList.size(); ++j) {
            Integer productId = productIdList.get(j);
            StatDeviceTrend statDeviceTrend = new StatDeviceTrend();
            // Integer newCountForToday = deviceDao.getNewCount(ownerId, productId, today);
            Integer newCount = deviceDao.getNewCount(ownerId, productId, yesterdayStartTime);
            Integer orderedCount = deviceDao.getOrderedCount(ownerId, productId, yesterdayStartTime);
            Integer activeCount = deviceDao.getActiveCount(ownerId, productId, yesterdayStartTime);
            // Integer totalCount = deviceDao.getTotalBySysUserIdAndIsNotDeleted(ownerId, productId, todayStartTime);
            Integer previousDeviceTotal = deviceDao.getTotalBySysUserIdAndIsNotDeleted(ownerId, productId, todayStartTime);
            Integer newActivatedCount = deviceDao.selectActivatedCount(ownerId, productId, yesterdayStartTime, todayStartTime);
            Integer faultCount = deviceDao.selectFaultCount(ownerId, productId, todayStartTime);
            Integer alertCount = deviceDao.selectAlertCount(ownerId, productId, todayStartTime);

            // 百分比在统计时计算没有用，因为上级查看分析时，需要累加下级的数量再进行百分比计算，这是一个动态的数据。
            //建议改成big decimal 类型!!
            // BigDecimal orderedPercent = (previousDeviceTotal) <= 0 ? BigDecimal.ZERO : new BigDecimal(((double) orderedCount / (previousDeviceTotal)));
            //将设备趋势表的sysUserId设为ownerId
            statDeviceTrend.setSysUserId(ownerId);
            statDeviceTrend.setCtime(yesterdayStartTime);
            statDeviceTrend.setNewCount(newCount);
            statDeviceTrend.setOrderedCount(orderedCount);
            // statDeviceTrend.setOrderedPercent(orderedPercent.multiply(new BigDecimal(100)));
            statDeviceTrend.setProductId(productId);
            statDeviceTrend.setActiveCount(activeCount);
            statDeviceTrend.setPreviousDeviceTotal(previousDeviceTotal);
            statDeviceTrend.setNewActivatedCount(ObjectUtils.ifNull(newActivatedCount, 0));
            statDeviceTrend.setFaultCount(ObjectUtils.ifNull(faultCount, 0));
            statDeviceTrend.setAlertCount(ObjectUtils.ifNull(alertCount, 0));

            // handleBoliweiBattery(statDeviceTrend, yesterday, todayStartTime);

            statDeviceTrendDao.insert(statDeviceTrend);
        }
    }

}
