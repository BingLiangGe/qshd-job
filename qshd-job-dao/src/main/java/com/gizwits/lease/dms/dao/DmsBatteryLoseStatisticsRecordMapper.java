package com.gizwits.lease.dms.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.dms.dto.DmsBatteryLoseStatisticsRecordDTO;
import com.gizwits.lease.dms.entity.DmsBatteryLoseStatisticsRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 疑似电池丢失统计记录
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/04 14:29
 **/
public interface DmsBatteryLoseStatisticsRecordMapper extends MyBaseMapper<DmsBatteryLoseStatisticsRecord> {

    /**
     * 查询疑似丢失列表
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/04 14:58
     * @return java.util.List<java.lang.String>
     **/
    List<DmsBatteryLoseStatisticsRecordDTO> queryDmsBatteryLoseList();

    /**
     * 查询电池最后的订单相关信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/04 15:59
     * @param barCode
     * @return com.gizwits.lease.dms.entity.DmsBatteryLoseStatisticsRecord
     **/
    DmsBatteryLoseStatisticsRecordDTO queryBatteryLastOrderInfo(@Param("barCode") String barCode);

    /**
     * 统计某个时间段内的疑似丢失记录数
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/04 16:41
     * @param startTime
     * @param endTime
     * @return int
     **/
    int queryDmsBatteryLoseNum(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("status") String status);


    /**
     * 查询 某时间的段 统计记录
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/11 14:52
     * @param startTime
     * @param endTime
     * @return java.util.List<java.lang.String>
     **/
    List<DmsBatteryLoseStatisticsRecordDTO> queryStatisticsRecordList(@Param("startTime") String startTime,
                                                                      @Param("endTime") String endTime,
                                                                      @Param("barCodeList") List<String> barCodeList);

    /**
     * 查询 某时间的段 电池的状态变更记录次数
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/11 17:52
     * @param barCode
     * @param startTime
     * @param endTime
     * @return java.lang.Integer
     **/
    Integer queryDmsStatusUpdateRecordCount(@Param("barCode") String barCode,
                                            @Param("startTime") String startTime,
                                            @Param("endTime") String endTime);


}