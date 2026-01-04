package com.gizwits.lease.coupon.service;

import com.gizwits.lease.coupon.entity.InviterInfo;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 *  老带新优惠券 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
public interface InviterInfoService {
    /**
     * 查询邀请人id、活动id查询未返利邀请
     * @return
     */
    List<InviterInfo> getInviterInfoByInviterIdAndActivityId(Integer inviterId, Integer activityId);

    /**
     * 查询邀请人id、活动id倒叙查询绑定返利信息
     * @return
     */
    List<InviterInfo> getInviterInfoORderByInvitationTime(Integer inviterId,Integer activityId);

    /**
     * 设置邀请他关系失效
     * @param inviterId
     * @param couponId
     */
    void setInvalidInfo(Integer inviterId, Integer couponId);

    /**
     * 取未站长单个活动 单批次返利  以满足返利条件 为提现的金额 的金额
     * @param activityId
     * @param stationUserId
     * @return
     */
    BigDecimal getInviterRebateMoney(Integer activityId, Integer stationUserId, Integer rebateNumber);

    /**
     * 修改邀请为已返利
     * @param activityId   活动id
     * @param stationUserId  站长id
     * @param rebateNumber  返利次数
     * @param extractId   提现id
     */
    void updateEtractStatus(Integer activityId, Integer stationUserId, Integer rebateNumber, Integer extractId);


}
