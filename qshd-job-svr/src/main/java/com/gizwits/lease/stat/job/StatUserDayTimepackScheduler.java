package com.gizwits.lease.stat.job;

import com.gizwits.lease.stat.dao.StatUserDayTimepackDao;
import com.gizwits.lease.stat.dto.StatUserDayTimepackListDto;
import com.gizwits.lease.stat.entity.StatUserDayTimepack;
import com.gizwits.lease.stat.service.StatUserDayTimepackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: StatDayUserTimepack
 * Author:   fuzball
 * Date:     2019/1/29 16:22
 * Description: ${DESCRIPTION}
 * History:   每日用户租金收入统计
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@Component
public class StatUserDayTimepackScheduler {

    Logger log = LoggerFactory.getLogger(StatUserDayTimepackScheduler.class);

    @Autowired
    private StatUserDayTimepackDao statUserDayTimepackDao;

    @Autowired
    private StatUserDayTimepackService statUserDayTimepackService;


//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 20 4 * * ?")
    public void dayUserTimepack() {
        String logPrefix = "###dayUserTimepack";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        List<StatUserDayTimepackListDto> List = statUserDayTimepackDao.getEreryDayUserTimepack();
        List<StatUserDayTimepack> statUserDayTimepackList = new ArrayList<>();
        Date ctime = new Date();
        for (StatUserDayTimepackListDto timepack : List) {
            StatUserDayTimepack statUserDayTimepack = new StatUserDayTimepack();
            if (Objects.nonNull(timepack.getTid())) {
                statUserDayTimepack.setId(timepack.getTid());
            }
            statUserDayTimepack.setCtime(ctime);
            statUserDayTimepack.setProvince(timepack.getProvince());
            statUserDayTimepack.setCity(timepack.getCity());
            statUserDayTimepack.setFromType(timepack.getFromType());
            statUserDayTimepack.setMoney(timepack.getMoney());
            statUserDayTimepack.setOrderNo(timepack.getOrderNo());
            statUserDayTimepack.setUserId(timepack.getUserId());
            statUserDayTimepack.setUserName(timepack.getUserName());
            statUserDayTimepackList.add(statUserDayTimepack);
        }
        if (statUserDayTimepackList.size() > 0) {
            statUserDayTimepackService.saveOrUpdateBatch(statUserDayTimepackList);
        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }
}
