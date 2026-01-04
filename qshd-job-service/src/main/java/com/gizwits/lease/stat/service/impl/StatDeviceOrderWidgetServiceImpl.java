package com.gizwits.lease.stat.service.impl;

import com.gizwits.lease.benefit.dao.ShareBenefitSheetOrderDao;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dao.DeviceAlarmDao;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.stat.dao.StatDeviceOrderWidgetDao;
import com.gizwits.lease.stat.entity.StatDeviceOrderWidget;
import com.gizwits.lease.stat.service.StatDeviceOrderWidgetService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.CalendarUtils;
import com.gizwits.lease.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 设备订单看板数据统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-18
 */
@Service
public class StatDeviceOrderWidgetServiceImpl implements StatDeviceOrderWidgetService {
    @Autowired
    private DeviceDao deviceDao;
    @Autowired
    private OrderBaseDao orderBaseDao;
    @Autowired
    private StatDeviceOrderWidgetDao statDeviceOrderWidgetDao;
    @Autowired
    private DeviceAlarmDao deviceAlarmDao;
    @Autowired
    private ShareBenefitSheetOrderDao shareBenefitSheetOrderDao;

    private final Logger loggerOrder = LoggerFactory.getLogger("ORDER_LOGGER");
    private final Logger loggerDevice = LoggerFactory.getLogger("DEVICE_LOGGER");

    /**
     * 产品v1.2

     设备分析昨日指标说明：
     累积设备总数：当前系统的设备总数；
     新增设备数量：统计新增加的设备台数；
     租赁设备数量：统计处于租赁中的设备台数；
     故障设备台数：统计设备故障台数；

     订单分析指标说明：
     新增订单数量：指的是昨日产生的订单数量；
     本月订单数：指的是本月1号到昨天的所有订单数；
     订单完成数：指的是所有已完成的订单数量；
     累计订单总数：指的所有订单数量
     */
    @Override
    public void setDataForWidget() {
        //设置日期
        Date firstDay = CalendarUtils.getFirstDayOfThisMonth().getTime();
        Date now = new Date();
        Date yesterday = CalendarUtils.getZeroHourOfYesterday().getTime();
        Date beforeYesterday = CalendarUtils.getZeroHourBeforeYesterday().getTime();
        Date today = DateUtil.getDayStartTime(now);
        Date tomorrow = DateUtil.addDay(today, 1);
        //先查询设备中存在的ownerId
        List<Integer> idList = deviceDao.getDiffOwnerId();
//        ExecutorService executorService = Executors.newFixedThreadPool(10);
        for (int i = 0; i < idList.size(); ++i) {
            Integer ownerId = idList.get(i);
            try {
                //根据sysUserId获取所有的productId
                setDataForWidgetByOwnerId(firstDay, now, yesterday, beforeYesterday, today, tomorrow, ownerId);
            } catch (Exception e) {
                loggerOrder.error("==============用户" + ownerId + "导入到stat_device_order_widget中不成功，原因：" + e);
                loggerDevice.error("==============用户" + ownerId + "导入到stat_device_order_widget中不成功，原因：" + e);
                e.printStackTrace();
            }
        }
    }

    public void setDataForWidgetByOwnerId(Date firstDay, Date now, Date yesterday, Date beforeYesterday, Date today, Date tomorrow, Integer ownerId) {
        List<Integer> productIdList = deviceDao.getProductId(ownerId);
        //删掉今天已经统计过的现在不存在的数据
        statDeviceOrderWidgetDao.deleteAlreadyEsixtData(ownerId,productIdList,now);

        for (int j = 0; j < productIdList.size(); ++j) {
            StatDeviceOrderWidget statDeviceOrderWidget = new StatDeviceOrderWidget();
            Integer productId = productIdList.get(j);

            // 设备分析昨日指标说明：
            // 累积设备总数：当前系统的设备总数；
            Integer totalCount = deviceDao.getTotalBySysUserIdAndIsNotDeleted(ownerId, productId, today);
            // 新增设备数量：统计新增加的设备台数；
            Integer newCount = deviceDao.getNewCount(ownerId, productId, yesterday);
            // 租赁设备数量：统计处于租赁中的设备台数；
            Integer orderedCount = deviceDao.getOrderedCount(ownerId, productId, yesterday);
            // 故障设备台数：统计设备故障台数；
            Integer alarmCount = deviceDao.selectFaultCount(ownerId, productId, today);//故障设备数
            Integer warnCount = deviceDao.selectAlertCount(ownerId, productId, today);//报警设备数
            Integer warnRecord = deviceAlarmDao.getRecord(ownerId, productId, yesterday);//报警+故障记录数（非设备数）

            // 订单分析指标说明：
            // 新增订单数量：指的是昨日产生的订单数量；
            Integer orderCountYesterday = orderBaseDao.getOrderCount(ownerId, productId, yesterday, yesterday, null);
            // 本月订单数：指的是本月1号到昨天的所有订单数；
            Integer orderCountMonth = orderBaseDao.getOrderCount(ownerId, productId, firstDay, yesterday, null);
            // 订单完成数：指的是所有已完成的订单数量；
            Integer orderFinishCount = orderBaseDao.getOrderCount(ownerId, productId, null, yesterday, Arrays.asList(
                    OrderStatus.FINISH.getCode()));
            // 累计订单总数：指的所有订单数量
            Integer orderTotalCount = orderBaseDao.getOrderCount(ownerId, productId, null, yesterday, null);

            // 百分比在统计时计算没有用，因为上级查看分析时，需要累加下级的数量再进行百分比计算，这是一个动态的数据。
            // Double orderedPercent = (ParamUtil.isNullOrZero(totalCount) ? 0.0 : (double) orderedCount / totalCount);
            // Double alarmPercent = (ParamUtil.isNullOrZero(totalCount) ? 0.0 : (double) alarmCount / totalCount);
            //统计分润单
            Integer shareOrderCount = shareBenefitSheetOrderDao.getOrderCount(ownerId, productId, yesterday);

            Integer onlineDeviceCount = deviceDao.selectOnlineCount(ownerId, productId);
            Integer activatedDeviceCount = deviceDao.selectActivatedCount(ownerId, productId, null, today);
            Integer activatedDeviceCountToday = deviceDao.selectActivatedCount(ownerId, productId, today, tomorrow);

            statDeviceOrderWidget.setUtime(now);
            statDeviceOrderWidget.setTotalCount(totalCount == null ? 0 : totalCount);
            // statDeviceOrderWidget.setAlarmPercent(alarmPercent);
            statDeviceOrderWidget.setNewCount(newCount == null ? 0 : newCount);
            statDeviceOrderWidget.setOrderedCount(orderedCount == null ? 0 : orderedCount);
            // statDeviceOrderWidget.setOrderedPercent(orderedPercent == null ? 0.0 : orderedPercent);
            statDeviceOrderWidget.setAlarmCount(alarmCount == null ? 0 : alarmCount);
            statDeviceOrderWidget.setOrderCountYesterday(orderCountYesterday == null ? 0 : orderCountYesterday);
            statDeviceOrderWidget.setOrderCountMonth(orderCountMonth == null ? 0 : orderCountMonth);
            statDeviceOrderWidget.setOrderTotalCount(orderTotalCount == null ? 0 : orderTotalCount);
            statDeviceOrderWidget.setOrderFinishCount(orderFinishCount == null ? 0 : orderFinishCount);
            statDeviceOrderWidget.setWarnCount(warnCount == null ? 0 : warnCount);
            statDeviceOrderWidget.setWarnRecord(warnRecord == null ? 0 : warnRecord);
            statDeviceOrderWidget.setSysUserId(ownerId);
            statDeviceOrderWidget.setProductId(productId);
            statDeviceOrderWidget.setShareOrderCount(shareOrderCount);

            statDeviceOrderWidget.setOnlineDeviceCount(ObjectUtils.ifNull(onlineDeviceCount, 0));
            statDeviceOrderWidget.setActivatedDeviceCount(ObjectUtils.ifNull(activatedDeviceCount, 0));
            statDeviceOrderWidget.setActivatedDeviceCountToday(ObjectUtils.ifNull(activatedDeviceCountToday, 0));

            // handleBoliweiBattery(statDeviceOrderWidget, today, yesterday);

            //如果update实体statDeviceOrderWidget==0则insert
            if (statDeviceOrderWidgetDao.updateByUtimeAndSysUserIdAndProductId(now, ownerId, productId, statDeviceOrderWidget) == 0) {
                //将非实时的给添加到数据库
                // 产品v1.2定义的分析看板统一指的是昨天的数据，所以这两个字段作废
                // Integer orderCountYesterday = orderBaseDao.getOrderCount(ownerId, productId, yesterday, yesterday, null);
                // Integer orderCountBeforeYesterday = orderBaseDao.getOrderCount(ownerId, productId, beforeYesterday, beforeYesterday, null);
                // statDeviceOrderWidget.setOrderCountYesterday(orderCountYesterday == null ? 0 : orderCountYesterday);
                // statDeviceOrderWidget.setOrderCountBeforeYesterday(orderCountBeforeYesterday == null ? 0 : orderCountBeforeYesterday);
                // Double orderNewPercent = StatisticsUtil.calcIncreasePercent(orderCountBeforeYesterday, orderCountYesterday);
                // statDeviceOrderWidget.setOrderNewPercentYesterday(orderNewPercent);
                statDeviceOrderWidget.setCtime(now);
                statDeviceOrderWidgetDao.insert(statDeviceOrderWidget);
            }
        }
    }

}
