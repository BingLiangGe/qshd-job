package com.gizwits.lease.stat.service.impl;

import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.enums.PanelModuleItemType;
import com.gizwits.lease.panel.service.PersonalPanelService;
import com.gizwits.lease.stat.dao.StatUserTrendDao;
import com.gizwits.lease.stat.dao.StatUserWidgetDao;
import com.gizwits.lease.stat.entity.StatUserWidget;
import com.gizwits.lease.stat.service.StatUserWidgetService;
import com.gizwits.lease.user.dao.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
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
public class StatUserWidgetServiceImpl implements StatUserWidgetService {
    @Autowired
    private UserDao userDao;
    @Autowired
    private StatUserWidgetDao statUserWidgetDao;
    @Autowired
    private PersonalPanelService personalPanelService;

    protected static Logger logger = LoggerFactory.getLogger("USER_LOGGER");

    /**
     * 指标说明：
     * 累计用户总数：统计用户总数；（去重）
     * 新增用户人数：统计新增用户数量；（去重）
     * 新增租赁人数：昨日新增使用过租赁服务的用户数；（去重）
     * 累计租赁人数：统计所有使用过租赁服务的用户总数；（去重）
     */
    @Override
    public void setDataForWidget(Date today) {
        Calendar c = Calendar.getInstance();
        c.setTime(today);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_YEAR, -1);
        Date yesterday = c.getTime();
//        Date now = new Date();
        Date before7Days = DateKit.addDate(today, -7);
        List<Integer> idList = userDao.getDiffSysUserId();
//        ExecutorService executorService = Executors.newFixedThreadPool(10);
        //用户看板整合
        for (int i = 0; i < idList.size(); ++i) {
            final int index = i;
            // executorService.execute(() -> {
                try {
                    StatUserWidget statUserWidget = new StatUserWidget();
                    Integer sysUserId = idList.get(index);

                    // 累计用户总数：统计用户总数；（去重）
                    Integer totalCount = userDao.getTotal(sysUserId);
                    // // 活跃用户：7天内至少授权微信公众号过1次 or 7天内至少下单过1次的用户
                    Integer activeCount = userDao.getActive(sysUserId, before7Days, today);
                    // 新增用户人数：统计新增用户数量；（去重）
                    Integer newCount = userDao.getNewByDate(sysUserId, yesterday);
                    // 新增租赁人数：昨日新增使用过租赁服务的用户数；（去重）
                    Integer orderedCount = userDao.getOrderedCount(sysUserId);
                    // 累计租赁人数：统计所有使用过租赁服务的用户总数；（去重）
                    Integer newOrderedCount = userDao.getNewOrderedCount(sysUserId, yesterday);
                    statUserWidget.setTotalCount(totalCount == null ? 0 : totalCount);
                    statUserWidget.setActiveCount(activeCount == null ? 0 : activeCount);
                    statUserWidget.setNewCount(newCount == null ? 0 : newCount);
                    statUserWidget.setOrderedCount(orderedCount == null ? 0 : orderedCount);
                    statUserWidget.setNewOrderedCount(newOrderedCount == null ? 0 : newOrderedCount);
                    statUserWidget.setUtime(today);
                    statUserWidget.setSysUserId(sysUserId);
                    updatePersonalPanelRealTime(statUserWidget);
                    //如果修改不成功，则需要添加
                    if (statUserWidgetDao.updateByUtimeAndSysUserId(statUserWidget) == 0) {
                        statUserWidget.setCtime(today);
                        statUserWidgetDao.insert(statUserWidget);
//                        updatePersonalPanelNotRealTime(statUserWidget);
                    }
                } catch (Exception e) {
                    logger.warn("===================用户：" + idList.get(index) + "导入到stat_user_widget表失败,原因如下：" + e);
                }
            // });
        }
    }

    private void updatePersonalPanelRealTime(StatUserWidget widget) {
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.CURRENT_USER_TOTAL_NUMBER.getCode(), String.valueOf(widget.getTotalCount()), null);
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.YESTERDAY_ACTIVE_USER_TOTAL_NUMBER
		        .getCode(), String.valueOf(widget.getActiveCount()), null);
    }

}
