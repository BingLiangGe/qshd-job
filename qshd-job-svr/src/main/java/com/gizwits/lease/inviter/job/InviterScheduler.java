package com.gizwits.lease.inviter.job;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.coupon.dao.CouponDao;
import com.gizwits.lease.coupon.dao.InviterInfoDao;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.ReturnCouponType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *  广州定制 老带新用户  满 6人 返券，有不满足条件用户，则该定时任务执行时效
 */

@Component
@RestController()
public class InviterScheduler {

    protected static Logger log = LoggerFactory.getLogger(InviterScheduler.class);

    public static final  int COUNT = 6;   //广州定制，满6人返

    @Autowired
    private CouponDao couponDao;

    @Autowired
    private InviterInfoService inviterInfoService;
    @Autowired
    private InviterInfoDao inviterInfoDao;

//    @Scheduled( fixedRate = 1000*60*1000)
    @RequestMapping("/inviterExpiration")
    @Scheduled(cron = "15 56 22 * * ? ")   //每天执行
    public void oldBeltNewExpiration(){

        /**
         * 查询所有定制老带薪、且结束的活动，遍历 定制活动，组队失败的邀请
         */
        String logPrefix = "###oldBeltNewExpiration 老带新定制活动定时失效执行开始";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Date nowDate = new Date();
        List<Coupon> couponList = couponDao.selectList(new QueryWrapper<Coupon>().eq("customized", 1).le("grant_end_time", nowDate));
        if(!ParamUtil.isNullOrEmptyOrZero(couponList)){
            ArrayList<Integer> list = new ArrayList<>();
            list.add(ReturnCouponType.WAIT_COUPON.getCode());
            list.add(ReturnCouponType.NO_REWIND.getCode());

            for(Coupon coupon : couponList){
                Integer couponId = coupon.getCouponId();
                //查每个人的未返券、已确认，待券待 的邀请
                List<InviterInfo> inviterInfos = inviterInfoDao.selectList(new QueryWrapper<InviterInfo>().eq("coupon_id", couponId).
                        in("is_coupon", list).groupBy("inviter_id"));

                if( !ParamUtil.isNullOrEmptyOrZero(inviterInfos)){
                    for(InviterInfo inviterInfo : inviterInfos){
                        Integer inviterId = inviterInfo.getInviterId();
                        List<InviterInfo> payInviters = inviterInfoDao.selectList(new QueryWrapper<InviterInfo>().eq("inviter_id", inviterId).
                                in("is_coupon", list).isNotNull("order_no")); // 已缴费
                        int payCount;   // 缴费数
                        StringBuilder sb = new StringBuilder();
                        if( !ParamUtil.isNullOrEmptyOrZero(payInviters)){
                            payCount = payInviters.size();
                            if(payCount < COUNT){  //活动结束，已缴费数小于 COUNT，直接失效
                                //标识失效
                                inviterInfoService.setInvalidInfo(inviterId, couponId);
                            }
                        }

                    }

                }

            }

        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }



}
