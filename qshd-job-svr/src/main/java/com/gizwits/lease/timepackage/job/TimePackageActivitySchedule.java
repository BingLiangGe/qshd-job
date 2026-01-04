package com.gizwits.lease.timepackage.job;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.ActivityType;
import com.gizwits.lease.packages.dao.SysConfPackageDao;
import com.gizwits.lease.packages.entity.SysConfPackage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;


/**
 * 用户冻结月卡活动状态变更定时任务
 */
@Component
public class TimePackageActivitySchedule {

    private static Logger log = LoggerFactory.getLogger(TimePackageActivitySchedule.class);

    @Autowired
    private SysConfPackageDao sysConfPackageDao;

//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 5 0 * * ?")
    public void makeData() {
        String logPrefix = "###makeData 修改冻结月卡活动状态开始时间";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        //进行中的活动，修改为已结束
        //查所有的进行中活动
        List<SysConfPackage> scp = sysConfPackageDao.selectList(new QueryWrapper<SysConfPackage>()
                .eq("stat", ActivityType.HAVE_IN_HAND.getCode())
                .eq("is_delete", DeleteStatus.NOT_DELETED.getCode())
        );
        if (!ParamUtil.isNullOrEmptyOrZero(scp)) {
            //判断结束时间在当前时间之前
            for (SysConfPackage sys : scp) {
                if (sys.getFunctionEndTime().before(new Date())) {
                    //修改活动状态为已结束
                    sys.setStat(ActivityType.ALREADY_BEGUN.getCode());
                    sys.setUtime(new Date());
                    sysConfPackageDao.updateById(sys);
                }
            }
        }

        //查所有待开始的活动，开始时间在当前时间之前，设置为进行中
        List<SysConfPackage> scp1 = sysConfPackageDao.selectList(new QueryWrapper<SysConfPackage>()
                .eq("stat", ActivityType.WAIT_FOR_THE_START.getCode())
                .eq("is_delete", DeleteStatus.NOT_DELETED.getCode())
        );
        if (!ParamUtil.isNullOrEmptyOrZero(scp1)) {
            for (SysConfPackage sysConfPackage : scp1) {
                if (sysConfPackage.getFunctionOpenTime().before(new Date())) {
                    sysConfPackage.setStat(ActivityType.HAVE_IN_HAND.getCode());
                    sysConfPackage.setUtime(new Date());
                    sysConfPackageDao.updateById(sysConfPackage);
                }

            }
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }


}
