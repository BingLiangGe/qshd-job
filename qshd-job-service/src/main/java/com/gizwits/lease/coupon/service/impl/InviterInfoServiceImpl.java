package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.coupon.dao.InviterInfoDao;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.ReturnCouponType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
@Service
public class InviterInfoServiceImpl implements InviterInfoService {


    @Autowired
    private InviterInfoDao inviterInfoDao;
    @Override
    public List<InviterInfo> getInviterInfoByInviterIdAndActivityId(Integer inviterId, Integer activityId) {
        QueryWrapper<InviterInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("inviter_id",inviterId);
        wrapper.eq("activity_id",activityId);
        wrapper.eq("is_coupon", ReturnCouponType.NO_REWIND.getCode());
        List<InviterInfo> inviterInfos = inviterInfoDao.selectList(wrapper);
        return inviterInfos;
    }

    @Override
    public List<InviterInfo> getInviterInfoORderByInvitationTime(Integer inviterId, Integer activityId) {
        List<InviterInfo> list = inviterInfoDao.getInviterInfoORderByInvitationTime(activityId, inviterId);
        return list;
    }

    @Override
    public void setInvalidInfo(Integer inviterId, Integer couponId) {
        inviterInfoDao.setInvalidInfo(inviterId,couponId);
    }

    @Override
    public BigDecimal getInviterRebateMoney(Integer activityId, Integer stationUserId, Integer rebateNumber) {
        BigDecimal inviterRebateMoney = inviterInfoDao.getInviterRebateMoney(activityId, stationUserId, rebateNumber);
        return inviterRebateMoney;
    }

    @Override
    public void updateEtractStatus(Integer activityId, Integer stationUserId, Integer rebateNumber, Integer extractId) {
        inviterInfoDao.updateEtractStatusAndExtractId(activityId, stationUserId, rebateNumber, extractId);
    }

}
