package com.gizwits.lease.coupon.service.impl;

import com.gizwits.lease.coupon.dao.CouponDao;
import com.gizwits.lease.coupon.dao.CouponKeyDao;
import com.gizwits.lease.coupon.dto.CouponDto;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.utils.RedeemCodeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

/**
 * 优惠券模板业务类实现
 */
@Service
public class CouponServiceImpl implements CouponService {


    @Autowired
    private CouponDao couponDao;

    @Autowired
    private CouponKeyDao couponKeyDao;

    @Override
    public void generateData(CouponDto couponDto) {
        Integer userId = couponDto.getUserId();
        Integer couponId = couponDto.getCouponId();
        Coupon coupon = couponDao.selectById(couponId);

        //生成优惠券Key
        String code2 = RedeemCodeUtils.createBigStrOrNumberRadom(10);
        CouponKey couponKey = new CouponKey();
        couponKey.setCouponKey(code2);
        couponKey.setCity(coupon.getCity());
        couponKey.setCouponId(coupon.getCouponId());
//        couponKey.setNum(coupon.getNum());
        couponKey.setFree(coupon.getNum());
        couponKey.setName(coupon.getName());
        couponKey.setProvince(coupon.getProvince());
        couponKey.setType(coupon.getType());
        couponKey.setUnit(coupon.getUnit());
        couponKey.setUtime(new Date());

        //当前时间往后推60天
        Date nowDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(nowDate); //需要将date数据转移到Calender对象中操作
        calendar.add(calendar.DATE, 60);//把日期往后增加n天.正数往后推,负数往前移动
        nowDate=calendar.getTime();   //这个时间就是日期往后推一天的结果

        couponKey.setValidTime(nowDate);
        couponKey.setCtime(new Date());
        couponKey.setUserId(userId);
        couponKey.setIsDelete(false);
        couponKey.setStatus(0);
        couponKeyDao.insert(couponKey);

    }

}
