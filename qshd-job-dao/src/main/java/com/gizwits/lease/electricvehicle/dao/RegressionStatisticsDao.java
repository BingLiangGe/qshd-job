package com.gizwits.lease.electricvehicle.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.electricvehicle.entity.RegressionStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;

import java.util.List;

/**
 * 返点记录Dao
 */
public interface RegressionStatisticsDao extends MyBaseMapper<RegressionStatistics> {

    List<RegressionStatistics> list(RegressionStatisticsDto regressionStatistics);

    List<RegressionStatistics> getLikeByMonth(RegressionStatisticsDto regressionStatistics);
}
