package com.gizwits.lease.wallet.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.wallet.dto.UserDelayDepositRecordDTO;
import com.gizwits.lease.wallet.entity.UserDelayDepositRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户延押记录
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/19 14:41
 **/
public interface UserDelayDepositRecordDao extends MyBaseMapper<UserDelayDepositRecord> {

    /**
     * 查询 延押到期用户
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/28 14:53
     * @param startTime
     * @param endTime
     * @return java.util.List<com.gizwits.lease.wallet.dto.UserDelayDepositRecordDTO>
     **/
    List<UserDelayDepositRecordDTO> queryDelayDepositExpireList(@Param("startTime") String startTime, @Param("endTime") String endTime);


    /**
     * 更新状态
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/28 16:08
     * @param id
     * @param status
     * @return int
     **/
    int updateStatus(@Param("id")Integer id, @Param("status")Integer status);


}