package com.gizwits.lease.integral.year;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.DateStyle;
import com.gizwits.boot.utils.DateUtil;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.integral.dao.RecordDao;
import com.gizwits.lease.integral.dao.StrategyDao;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.IntegralUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 每天执行  验证用户失效积分 并且扣除用户可用积分
 */
@Component
@RestController
public class UserFailureIntegral {
    Logger log = LoggerFactory.getLogger(UserFailureIntegral.class);

    @Autowired
    private RecordDao recordDao;

    @Autowired
    private UserService userService;
    @Autowired
    private UserDao userDao;

    @Autowired
    private StrategyDao strategyDao;

    /**
     * 每天凌晨执行
     * 扣除过期积分
     */
    @Scheduled(cron = "0 0 0 */1 * ?")
    public void integralVerification() {
        String logPrefix = "###integralVerification 扣除过期积分";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        //一年以前的有效积分列表
        Date lastYear = DateUtil.addYear(new Date(), -1);
        String lastYearStr = DateUtil.dateToString(lastYear, DateStyle.YYYY_MM_DD) + " 00:00:00";
        QueryWrapper<Record> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0);
        wrapper.lt("ctime", lastYearStr);
        List<Record> list = recordDao.selectList(wrapper);
        for(Record record : list){
            //根据userId获得 用户可用积分
            User user = userDao.selectById(record.getUserId());
            if(Objects.isNull(user)){
                continue;
            }
            Integer availableIntegral = user.getAvailableIntegral();
            Integer change = record.getChange().intValue();
            // 用户可用积分减去失效积分
            if(change > 0){
                availableIntegral = availableIntegral - change;
            }else {
                continue;
            }

            user.setAvailableIntegral(availableIntegral);
            try {
                //修改用户可用积分
                userDao.updateById(user);

                IntegralUtil.createIntegralRecords(StrategyKey.OVERDUE_INTEGRAL.getCode(),user.getId(),-change);

                record.setStatus(1);

                recordDao.updateById(record);
            }catch (Exception ex){
                log.error("修改积分异常-----{}",ex);
            }
        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }


    /**
     * 每天凌晨执行 TODO 看看是否还有必要
     * 断租每日扣除积分
     */
    //@Scheduled(cron = "0 30 0 */1 * ?")
    public void integralVerification2() throws IOException {
        String logPrefix = "###integralVerification2 断租每日扣除积分";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        // 查询所有的断租用户
        List<User> users = userService.getBrokengroupUserList();
        for(User user : users){
            // 的到用户可用积分
//            Integer availableIntegral = user.getAvailableIntegral();
            // 得到配置想扣除积分
            Strategy strategy = strategyDao.selectOne(new QueryWrapper<Strategy>().eq("strategy_key",7));

//            user.setAvailableIntegral(availableIntegral - strategy.getScore());
//
//            userService.updateById(user);

            // 添加记录
//            IntegralUtil.createRecord(user,strategy, StrategyKey.RENT_BREAK.getCode());

            IntegralUtil.createIntegralRecords(StrategyKey.RENT_BREAK.getCode(),user.getId(),-strategy.getScore());
        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }



    @RequestMapping("/pushIntegralVerification")
    public void pushIntegralVerification() throws IOException {
        integralVerification();
    }
}
