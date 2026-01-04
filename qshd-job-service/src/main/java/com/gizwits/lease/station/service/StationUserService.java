package com.gizwits.lease.station.service;

import com.gizwits.lease.station.entity.StationUser;

import java.util.List;
import java.util.Set;


/**
 * <p>
 * 站长用户表 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public interface StationUserService{

    StationUser getUserById(Integer id);

    /**
     * 统计返利
     */
    void rebate(StationUser stationUser);

    /**
     * 地区站长id列表
      * @param city
     * @return
     */
    Set<Integer> getStationUserByCity(List<String> city);

}
