package com.gizwits.lease.deposit.job.month;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.enums.StatCycleType;
import com.gizwits.lease.fee.dao.FeeStandardDao;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.stat.dto.StatUserDayDespositDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositQueryDto;
import com.gizwits.lease.stat.entity.StatUserDayDeposit;
import com.gizwits.lease.stat.service.StatUserDayDepositService;
import com.gizwits.lease.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.deposit.job.day
 * @Author: Fuzball
 * @CreateTime: 2018-10-19 14:31
 * @Description: 每日押金，租金数量统计
 */
@Component
@RestController
public class DepositMonth {

    Logger log = LoggerFactory.getLogger(DepositMonth.class);

    @Autowired
    private FeeStandardDao feeStandardDao;

    @Autowired
    private StatUserDayDepositService statUserDayDepositService;


    @Scheduled(cron = "0 20 0 1 * ?")
    public void timingDepositMonthSta() {
        String logPrefix = "###timingDepositMonthSta ";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Calendar fromDate = Calendar.getInstance();
        Calendar toDate = Calendar.getInstance();
        //上个月第一天
        fromDate.add(Calendar.MONTH, -1);
        fromDate.set(Calendar.DAY_OF_MONTH, 1);
        //上月最后一天
        int month=toDate.get(Calendar.MONTH);
        toDate.set(Calendar.MONTH, month-1);
        toDate.set(Calendar.DAY_OF_MONTH, toDate.getActualMaximum(Calendar.DAY_OF_MONTH));
        fromDate = DateUtil.getDayStartTime(fromDate);//获取某一天的开始时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat sdfend = new SimpleDateFormat("yyyy-MM-dd 23:59:59");
        String startTime = sdf.format(fromDate.getTime());
        String endTime = sdfend.format(toDate.getTime());

        Map<String, StatUserDayDeposit> monthDepositMap = getUserMonthDeposit();
        /*String textMarkdown = "{\n" +
                "\"msgtype\": \"markdown\",\n" +
                "\"markdown\": {\"title\":\"7个数据每日统计\",\n" +
                "\"text\": \"# <统计时间> \n" + startTime+" 到 "+endTime+ " \n"+
                "------- \n"+
                " 时间 | 省份 | 城市 | 押金总数 | 新增押金总数 | 净新增押金总数 | 流失押金总数 | 月租总数 | 新增月租总数 | 净新增月租总数 \n"+
                "- | :-: | -: | :-: | :-: | :-: | :-: | :-: | :-: | :-: \n";*/

        /*String textMarkdown = "{\n" +
                "\"msgtype\": \"markdown\",\n" +
                "\"markdown\": {\"title\":\"7个数据每月统计\",\n" +
                "\"text\": \"#### <统计时间> \n" + startTime + " 到 " + endTime + " \n" +
                //"------- \n" +
                "##### 时间 | 省份 | 城市 | 押金总数 | 新增押金总数 | 净新增押金总数 | 流失押金总数 | 月租总数 | 新增月租总数 | 首次缴月租总数\n";

        for (StatUserDayDeposit deposit : monthDepositMap.values()) {
            textMarkdown += " - " + format_ymdhms.format(deposit.getCtime()) + " | " + deposit.getProvince() + " | " + deposit.getCity() + " | " + deposit.getDepositCount() + " | " + deposit.getDepositNewCount() + " | " + deposit.getDepositNetNewCount() + " | " + deposit.getDepositLossCount() + " | " + deposit.getMonthRentCount() + " | " + deposit.getMonthRentNewCount() + " | " + deposit.getMonthRentNetNewCount() + " \n ";
        }
        //textMarkdown += "------- \n";

        textMarkdown += "\"}}";
        try {
            String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
//            String pushType = "test";
            String url = HttpUtils.WEBHOOK_TOKEN_TEST;
            if ("prod".equals(pushType)) {
                url =SysConfigUtils.get(CommonSystemConfig.class).getPushDDWeekReportStatistics();
            } else {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
            }
            String msg = HttpUtils.sendPushMes(url, textMarkdown);
        } catch (Exception e) {
            e.printStackTrace();
        }*/
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

    @RequestMapping("/depositMonthPush")
    public void pushMesToDingding() {
        timingDepositMonthSta();
    }

    /**
     * 要定时在每月开始的0点20分执行
     *
     * @return
     */
    public Map<String, StatUserDayDeposit> getUserMonthDeposit() {
        Calendar fromDate = Calendar.getInstance();
        Calendar toDate = Calendar.getInstance();
        //上个月第一天
        fromDate.add(Calendar.MONTH, -1);
        fromDate.set(Calendar.DAY_OF_MONTH, 1);
        //上月最后一天
        int month=toDate.get(Calendar.MONTH);
        toDate.set(Calendar.MONTH, month-1);
        toDate.set(Calendar.DAY_OF_MONTH, toDate.getActualMaximum(Calendar.DAY_OF_MONTH));

        fromDate = DateUtil.getDayStartTime(fromDate);//获取某一天的开始时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat sdfend = new SimpleDateFormat("yyyy-MM-dd 23:59:59");
        String startTime = sdf.format(fromDate.getTime());
        String endTime = sdfend.format(toDate.getTime());
        StatUserDayDespositQueryDto queryDto = new StatUserDayDespositQueryDto();
        queryDto.setStartTime(startTime);
        queryDto.setEndTime(endTime);
        Date ctime = new Date();

        List<FeeStandard> feeStandardList = getFeeCity();
        Map<String, StatUserDayDeposit> userDayDepositMap = new HashMap<>();

        feeStandardList.forEach(feeStandard -> {
            int Count = 0;
            String province = feeStandard.getProvince();
            String city = feeStandard.getCity();
            //查询条件
            queryDto.setCity(city);
            queryDto.setProvince(province);

            StatUserDayDeposit dayDeposit = new StatUserDayDeposit();
            dayDeposit.setProvince(province);
            dayDeposit.setCity(city);//城市
            dayDeposit.setCtime(ctime);//创建时间
            dayDeposit.setStatCycle(StatCycleType.MONTH.getStatCycle());

            //企业累积押金用户总数  ctime<"2018-10-14 00:00:00"
            StatUserDayDespositDto dto = statUserDayDepositService.getCoompanyUserDeposit(endTime, city, province);
            Count = dto.getNum();
            dayDeposit.setDepositCount(Count);//企业累积押金总数
            //一般累积押金用户总数  ctime<"2018-10-14 00:00:00"
            dto = statUserDayDepositService.getGeneralUserDeposit(endTime, city, province);
            Count = dayDeposit.getDepositCount() + dto.getNum(); //累计同一个城市的押金总数
            dayDeposit.setDepositCount(Count);//一般用户押金总数+累计企业押金数

            //新增一般用户押金总数 ctime>"2018-10-06 23:59:59" and ctime<"2018-10-14 00:00:00"
            dto = statUserDayDepositService.getGeneralUserDepositNew(queryDto);
            Count = dto.getNum();
            dayDeposit.setDepositNewCount(Count);//累积新增押金用户总数
            //新增企业用户押金总数 utime>"2018-10-06 23:59:59" and utime<"2018-10-14 00:00:00"
            dto = statUserDayDepositService.getCompanyUserDepositNew(queryDto);
            Count = dayDeposit.getDepositNewCount() + dto.getNum(); //累计同一个城市的新增押金总数
            dayDeposit.setDepositNewCount(Count);//一般用户新增押金总数+累计企业新增押金数

            //一般用户退回押金总数 pay_time > "2018-10-06 23:59:59" AND pay_time < "2018-10-14 00:00:00"
            dto = statUserDayDepositService.getGeneralUserDepositRefund(queryDto);
            Count = dto.getNum();
            dayDeposit.setDepositLossCount(Count);//累积退回押金用户总数
            // 企业用户退回押金总数 utime > "2018-10-16 23:59:59" AND utime < "2018-10-24 00:00:00"
            dto = statUserDayDepositService.getCompanyUserDepositRefund(queryDto);
            Count = dayDeposit.getDepositLossCount() + dto.getNum(); //累计同一个城市的退回押金总数
            dayDeposit.setDepositLossCount(Count);//累积押金用户总数

            //统计 净押金
            dayDeposit = statUserDayDepositService.userDayDeposit(dayDeposit, queryDto);

            //统计租金总数
            dto = statUserDayDepositService.getUserActivationCardPayTotal(queryDto);
            Count = dto.getNum();
            dayDeposit.setMonthRentCount(Count);//统计租金总数

            //统计租金总人数
            dto = statUserDayDepositService.getGeneralUserTimePackManCount(queryDto);
            Count = dto.getNum();
            dayDeposit.setMonthRentManCount(Count);//统计租金总人数

            //统计租金新增总数
            dto = statUserDayDepositService.getGeneralUserTimePackNewCount(queryDto);
            Count = dto.getNum();
            dayDeposit.setMonthRentNewCount(Count);//统计租金总数

            //统计首次缴月租
            dto = statUserDayDepositService.getGeneralUserTimePackNetNewCount(queryDto);
            Count = dto.getNum();
            dayDeposit.setMonthRentNetNewCount(Count);
            log.info("统计企业+一般用户首次缴租金====>{}", Count);
            dayDeposit.insert();
            userDayDepositMap.put(dto.getCity(), dayDeposit);
        });

        return userDayDepositMap;
    }


    public List<FeeStandard> getFeeCity() {
        QueryWrapper<FeeStandard> wrapper = new QueryWrapper<>();
        wrapper.eq("is_deleted", false);
        List<FeeStandard> list = feeStandardDao.selectList(wrapper);
        return list;
    }

}
