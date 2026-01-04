package com.gizwits.lease.electricvehicle.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.electricvehicle.entity.SettlementStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;

import java.util.List;

public interface SettlementStatisticsDao extends MyBaseMapper<SettlementStatistics> {

    List<SettlementStatistics> countList();

    List<SettlementStatistics> listBymt(RegressionStatisticsDto regressionStatisticsDto);

}
