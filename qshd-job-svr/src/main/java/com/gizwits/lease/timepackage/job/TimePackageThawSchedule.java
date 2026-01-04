package com.gizwits.lease.timepackage.job;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.constant.PackageBlockedType;
import com.gizwits.lease.constant.PackageThawType;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.packages.dao.SysConfPackageDao;
import com.gizwits.lease.packages.dao.TimePackageOrderBlockedDao;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.SysConfPackage;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.utils.TimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * 月卡冻结后，到期自动解冻的定时任务
 */
@Component
@RestController
public class TimePackageThawSchedule {

    private static Logger log = LoggerFactory.getLogger(TimePackageThawSchedule.class);

    @Autowired
    private SysConfPackageDao sysConfPackageDao;

    @Autowired
    private TimePackageOrderBlockedDao timePackageOrderBlockedDao;

    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    @Autowired
    private UserDao userDao;

//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 0 10 * * ?")
    public void makeData() {
        Date nowDate = new Date();
        String logPrefix = "###makeData 自动解冻月卡开始时间";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        /**
         * 1、取所有已冻结且未解冻的冻结记录
         * 2、遍历1 ，取活动天数，计算自动解冻时间
         * 3、对比当前时间，如果自动解冻时间在当前时间之前，解冻月卡
         * 4、发送短信通知用户解冻月卡
         */
        //1
        QueryWrapper<TimePackageBlocked> wrapper = new QueryWrapper<>();
        wrapper.eq("thawt_type", PackageThawType.UNTHAWED.getCode())
                .eq("is_blocked", PackageBlockedType.BLOCKED.getCode());
        List<TimePackageBlocked> timePackageBlockeds = timePackageOrderBlockedDao.selectList(wrapper);
        //2
        SysConfPackage sysConfPackage = new SysConfPackage();
        for (TimePackageBlocked timePackageBlocked : timePackageBlockeds) {
            sysConfPackage.setId(timePackageBlocked.getActivityId());
            sysConfPackage = sysConfPackageDao.selectById(sysConfPackage);
            //活动冻结天数
            Integer blockedPackageTime = sysConfPackage.getBlockedPackageTime();
            Calendar c = Calendar.getInstance();
            //冻结开始时间设置日历时间
            c.setTime(timePackageBlocked.getStartBlockedTime());
            //添加活动冻结天数
            c.add(Calendar.DATE, blockedPackageTime);
            Date blockedValidTime = c.getTime(); //自动解冻时间
            //3
            if (blockedValidTime.before(nowDate)) {
                //用户id
                int userId = timePackageBlocked.getUserId();
                //冻结月卡
                TimePackageOrder timePackageOrder = timePackageOrderDao.selectOne(
                        new QueryWrapper<TimePackageOrder>().eq("order_no", timePackageBlocked.getOrderNo())
                );
                log.info("【解除冻结月卡】当前操作为自动解冻月卡，用户id：{}", timePackageBlocked.getUserId());
                //计算月卡有效期
                c.setTime(timePackageOrder.getValidTime());
                c.add(Calendar.DATE, blockedPackageTime);
                c.set(Calendar.HOUR_OF_DAY, 0);
                c.set(Calendar.MINUTE, 0);
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
                timePackageOrder.setValidTime(c.getTime());
                //同一张月卡多次冻结,延续时间累加
                if (Objects.nonNull(timePackageOrder.getIncreaseDay())) {
                    blockedPackageTime = blockedPackageTime + timePackageOrder.getIncreaseDay();
                }
                timePackageOrder.setIncreaseDay(blockedPackageTime);
                //如果有效时间在当前时间之前，状态为失效，反之，为激活
                if (timePackageOrder.getValidTime().before(nowDate)) {
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                } else {
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                }
                timePackageOrder.setUtime(nowDate);
                timePackageOrderDao.updateById(timePackageOrder);

                //解冻日期
                timePackageBlocked.setThawtTime(nowDate);
                timePackageBlocked.setIsBlocked(PackageBlockedType.NORMAL.getCode());
                timePackageBlocked.setUtime(nowDate);
                timePackageBlocked.setThawtType(PackageThawType.AUTOMATIC_THAW.getCode());
                timePackageOrderBlockedDao.updateById(timePackageBlocked);

                //如果设置解冻后月卡为过期，则查询是否有未激活月卡，有，则激活
                 /*if(TimePackageOrderActiveStatus.EXPIRED.getCode().equals(timePackageOrder.getActiveStatus())){
                     //查询未激活月卡
                     TimePackageOrder inActivatedOrderByArea = timePackageOrderService.getInActivatedOrderByArea(timePackageOrder.getUserId(), timePackageOrder.getProvince(), timePackageOrder.getCity());
                     if(Objects.nonNull(inActivatedOrderByArea)){
                         inActivatedOrderByArea.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());

                         inActivatedOrderByArea.setActiveTime(nowDate);
                         c.setTime(TimeUtils.addDate(nowDate,inActivatedOrderByArea.getNum()));
                         c.set(Calendar.HOUR_OF_DAY, 0);
                         c.set(Calendar.MINUTE, 0);
                         c.set(Calendar.SECOND, 0);
                         c.set(Calendar.MILLISECOND, 0);
                         inActivatedOrderByArea.setValidTime(c.getTime());
                         timePackageOrderService.updateById(inActivatedOrderByArea);
                     }
                 }*/
                try {
                    /*
                     * 发送短信
                     */
                    //取user,手机号、用户名
                    User user = userDao.selectById(userId);
                    String userName = user.getNickname();
                    String mobile = user.getMobile();
                    timePackageOrderService.sendThawTimePackage(mobile, userName, blockedValidTime);
                } catch (Exception e) {
                    log.info(" TimePackageThawSchedule 自动解冻月卡异常：{}", e);
                }
            }

        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }


    @RequestMapping("/activeTimePackageCard")
    public void activeTimePackageCardSend() {
        activeTimePackageCard();
    }

    //激活月卡和把过期的月卡置为过期
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "2 0 0 * * ?")
    public void activeTimePackageCard() {
        String logPrefix = "###activeTimePackageCard 定时执行月卡过期和激活开始";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Date nowDate = new Date();
        //激活 --> 过期
        timePackageOrderDao.updataExpiredPackage();//批量执行

        // 未激活  --> 激活
        List<TimePackageOrder> allInActivatedTimePackageOrder = timePackageOrderService.getAllInActivatedTimePackageOrder();

        for (int i = 0; i < allInActivatedTimePackageOrder.size(); i++) {//查询所有没有激活的月卡
            TimePackageOrder order = allInActivatedTimePackageOrder.get(i);
            //逻辑修改，存在冻结、使用中月卡不激活
            TimePackageOrder timePackageOrder = timePackageOrderService.getTimePackageOrder(order.getUserId(), order.getProvince(), order.getCity());
            if (Objects.isNull(timePackageOrder)) {
                order.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());

                order.setActiveTime(nowDate);
                Calendar c = Calendar.getInstance();
                c.setTime(TimeUtils.addDate(nowDate, order.getNum()));
                c.set(Calendar.HOUR_OF_DAY, 0);
                c.set(Calendar.MINUTE, 0);
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
                order.setValidTime(c.getTime());
                timePackageOrderDao.updateById(order);
            }
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }


}
