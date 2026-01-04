package com.gizwits.lease.station.service;

import com.gizwits.lease.station.entity.StationmasterActivity;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
public interface StationmasterActivityService {

    /**
     * 单个活动状态变更
     */
    void updatActivtyStatus(StationmasterActivity activity);

    /**
     * 取地区返利状态不为已结束的活动
     *
     * @return
     */
    List<StationmasterActivity> getCanRebateActivity(String city);

}
