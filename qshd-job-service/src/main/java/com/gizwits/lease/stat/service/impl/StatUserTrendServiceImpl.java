package com.gizwits.lease.stat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.constant.SexType;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.stat.dao.StatUserTrendDao;
import com.gizwits.lease.stat.entity.StatUserTrend;
import com.gizwits.lease.stat.service.StatUserTrendService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.DateUtil;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 用户趋势及性别，使用次数统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-11
 */
@Service
public class StatUserTrendServiceImpl implements StatUserTrendService {
    @Autowired
    private StatUserTrendDao statUserTrendDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private OrderBaseDao orderBaseDao;

    protected static Logger loggerStat = LoggerFactory.getLogger("USER_LOGGER");

    @Override
    public void setDataForStatUserTrend() {
        Calendar date = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        // 获取最早的用户创建时间
        List<User> earliestUsers = userDao.selectList(new QueryWrapper<User>().orderByAsc("ctime").last("limit 1"));
        if (earliestUsers.isEmpty()) {
            loggerStat.info("<=============没有用户，不需要统计stat_device_trend===============>");
            return;
        } else {
            // 查看是否统计过
            if (statUserTrendDao.selectCount(null) > 0) {
                // 如果统计过，那么检查最近一个月是否有统计
                date.add(Calendar.MONTH, -1);
            } else {
                // 如果没统计过，那么从最早开始统计
                date.setTime(earliestUsers.get(0).getCtime());
            }
        }
        DateUtil.getDayStartTime(date);
        DateUtil.getDayStartTime(today);

        //逐日统计
        for (; date.before(today); date.add(Calendar.DATE, 1)) {
            Date dateStartTime = date.getTime();
            if (this.statRecordExist(dateStartTime)) {
                loggerStat.info(DateKit.getTimestampString(dateStartTime) + "<=============已统计过，无需统计stat_user_trend===============>");
                continue;
            }
            this.setDataForStatUserTrend(dateStartTime);
        }
    }


    private boolean statRecordExist(Date ctime) {
        QueryWrapper<StatUserTrend> wrapper = new QueryWrapper<StatUserTrend>().apply("date(ctime) = {0}", DateFormatUtils.format(ctime, "yyyy-MM-dd"));
        Integer count = statUserTrendDao.selectCount(wrapper);
        return count > 0;
    }


    private void setDataForStatUserTrend(Date date) {
        loggerStat.info(DateKit.getTimestampString(date) + "<=============获取StatUserTrend数据开始===============>");
        Date yesterdayBefore7 = DateKit.addDate(date, -7);
        //先从user表中获取所有的sysUserId[
        List<Integer> idList = userDao.getDiffSysUserId();
        //定义一个线程池
//        ExecutorService fixedThreadPool = Executors.newFixedThreadPool(10);
        //根据sysUserId查询昨天的用户总量，用户活跃数，用户新增数
        loggerStat.info("=============开始入库");
        for (int i = 0; i < idList.size(); ++i) {
            //固定好当前的index
            final int index = i;
            // fixedThreadPool.execute(() -> {
            Integer sysUserId = idList.get(index);
            try {
                StatUserTrend statUserTrend = new StatUserTrend();
                Map<String, Number> map = userDao.getTrendDate(sysUserId, date);
                Integer male = userDao.getSex(sysUserId, SexType.MALE.getCode());//这种不要写常量,写成枚举
                Integer female = userDao.getSex(sysUserId, SexType.FEMALE.getCode());
                List<Map<Integer, Number>> orderTimes =
                        userDao.getOrderTimes(sysUserId, yesterdayBefore7, date);
                int zero = 0;
                int oneTwo = 0;
                int threeFour = 0;
                int fiveSix = 0;
                int sevenEight = 0;
                int nineTen = 0;
                int tenMore = 0;
                for (Map<Integer, Number> oneUserOrderTimes : orderTimes) {
                    Number times = oneUserOrderTimes.get("orderTimes");
                    if (times == null) continue;
                    switch (times.intValue()) {
                        case 0:
                            zero++;
                            break;
                        case 1:
                        case 2:
                            oneTwo++;
                            break;
                        case 3:
                        case 4:
                            threeFour++;
                            break;
                        case 5:
                        case 6:
                            fiveSix++;
                            break;
                        case 7:
                        case 8:
                            sevenEight++;
                            break;
                        case 9:
                        case 10:
                            nineTen++;
                            break;
                        default:
                            tenMore++;
                            break;
                    }
                }
                statUserTrend.setCtime(date);
                statUserTrend.setSysUserId(sysUserId);
                statUserTrend.setTotalCount(map.get("total").intValue());
                statUserTrend.setNewCount(map.get("new").intValue());
                statUserTrend.setActiveCount(map.get("active").intValue());
                statUserTrend.setMale(male);
                statUserTrend.setFemale(female);
                statUserTrend.setZero(zero);
                statUserTrend.setOneTwo(oneTwo);
                statUserTrend.setThreeFour(threeFour);
                statUserTrend.setFiveSix(fiveSix);
                statUserTrend.setSevenEight(sevenEight);
                statUserTrend.setNineTen(nineTen);
                statUserTrend.setTenMore(tenMore);
                statUserTrendDao.insert(statUserTrend);
            } catch (Exception e) {
                loggerStat.warn("入库失败的sysUserId:" + sysUserId + "=========" + e);
                e.printStackTrace();
            }
            // });
        }
        loggerStat.info("=============结束入库");
    }


}
