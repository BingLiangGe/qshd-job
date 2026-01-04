package com.gizwits.lease.deposit.job.day;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.enums.StatCycleType;
import com.gizwits.lease.fee.dao.FeeStandardDao;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.stat.dao.StatUserDayTimepackCardDao;
import com.gizwits.lease.stat.dto.StatUserDayDespositDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositQueryDto;
import com.gizwits.lease.stat.entity.StatUserDayTimepackCard;
import com.gizwits.lease.stat.service.StatUserDayDepositService;
import com.gizwits.lease.util.HttpUtils;
import org.apache.commons.lang.StringUtils;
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
public class TimepackgeCardDay {

    Logger log = LoggerFactory.getLogger(TimepackgeCardDay.class);

    @Autowired
    private FeeStandardDao feeStandardDao;

    @Autowired
    private StatUserDayDepositService statUserDayDepositService;

    @Autowired
    private StatUserDayTimepackCardDao statUserDayTimepackCardDao;


    @RequestMapping("/TimepackeCardDayPush")
    public void pushMesToDingding(String pwd) {
        log.info("###pushMesToDingding 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            timingDepositDaySta();
        }else{
            log.info("###pushMesToDingding 手动触发失败、密码不对");
        }
    }

    /**
     * 每日凌晨开始跑数据
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/07/09 14:58
     * @return void
     **/
//    @Scheduled( fixedRate = 1000*60*9999)//启动时执行一次，之后每隔N分钟执行一次
    @Scheduled(cron = "58 58 23 * * ?")
    public void timingDepositDaySta() {
        String logPrefix = "###timingDepositDaySta 每日统计";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Calendar fromDate = Calendar.getInstance();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat sdfend = new SimpleDateFormat("yyyy-MM-dd 23:59:00");

        String startTime = sdf.format(fromDate.getTime());
        String endTime = sdfend.format(fromDate.getTime());

        //统计当前 实时 的数据
        Map<String, StatUserDayTimepackCard> dayDepositMap = this.getTimepackeCardDay();

//        //统计昨日的 总在租数、总付费在租数
//        Map<String, Integer> cardTotalYesterdayMap = new HashMap<>();
//        Map<String, Integer> cardPayTotalYesterdayMap = new HashMap<>();
//        this.statisticsYesterdayData(cardTotalYesterdayMap, cardPayTotalYesterdayMap);

        /* 汇总数据 */
        Integer num1 = 0;   //总租户
        Integer num2 = 0;   //付费租户
        Integer num3 = 0;   //总押户

//        Integer num1Yesterday = 0;

        /* 城市 明细数据 */
        List<JSONObject> cityDetailList = new ArrayList<>();

        for (StatUserDayTimepackCard deposit : dayDepositMap.values()) {

            if (deposit.getCity().equals("深圳市") ||
                    deposit.getCity().equals("广州市") ||
                    deposit.getCity().equals("东莞市") ||
                    deposit.getCity().equals("佛山市") ||
                    deposit.getCity().equals("惠州市") ||
                    deposit.getCity().equals("福州市") ||
                    deposit.getCity().equals("泰州市") ||
                    deposit.getCity().equals("淮安市") ||
                    deposit.getCity().equals("厦门市") ||
                    deposit.getCity().equals("镇江市") ||
                    deposit.getCity().equals("清远市") ||
                    deposit.getCity().equals("韶关市") ) {

                //今日已激活的月卡总数
                Integer userActiveCardUsedTotal = Objects.isNull(deposit.getUserActiveCardUsedTotal()) ? 0 : deposit.getUserActiveCardUsedTotal();
                //今日已激活的付费月卡总数
                Integer userActiveCardUsedPayTotal = Objects.isNull(deposit.getUserActiveCardUsedPayTotal()) ? 0 : deposit.getUserActiveCardUsedPayTotal();
                //今日已退款月卡总数
                Integer dayTimepackCardRefundTotal = Objects.isNull(deposit.getDayTimepackCardRefundTotal()) ? 0 : deposit.getDayTimepackCardRefundTotal();
                //今日已丢失扣款月卡总数
                Integer dayTimepackCardLossTotal = Objects.isNull(deposit.getDayTimepackCardLossTotal()) ? 0 : deposit.getDayTimepackCardLossTotal();
                //今日 总压户（个人 + 企业）
                Integer totalDeposit = Objects.isNull(deposit.getTotalDeposit()) ? 0 : deposit.getTotalDeposit();

                Integer cardTotal = userActiveCardUsedTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;
                Integer cardPayTotal = userActiveCardUsedPayTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;

                //总租户、总付费租户、总押户
                String cardTotalStr = String.valueOf(cardTotal);
                String cardPayTotalStr = String.valueOf(cardPayTotal);
                String totalDepositStr = String.valueOf(totalDeposit);
                cardTotalStr = StringUtils.rightPad(cardTotalStr, 6, "  ");
                cardPayTotalStr = StringUtils.rightPad(cardPayTotalStr, 6, "  ");
                totalDepositStr = StringUtils.rightPad(totalDepositStr, 6, "  ");

//                //计算与昨日的环比
//                Integer cardTotalYesterday = cardTotalYesterdayMap.get(deposit.getCity());
//                if(cardTotalYesterday==null){
//                    cardTotalYesterday = 0;
//                }
//                /** 本次统计数 - 上次统计数 ÷  上次统计数 = 环比增长率 */
//                BigDecimal rate = new BigDecimal((cardTotal-cardTotalYesterday));
//                if(cardTotalYesterday != 0){
//                    rate = rate.divide(new BigDecimal(cardTotalYesterday), 3, BigDecimal.ROUND_HALF_UP);
//                    rate = rate.multiply(new BigDecimal(100));
//                }else{
//                    rate = BigDecimal.ZERO;
//                }

                //城市 总租户、总付费租户
                StringBuffer cityDetail = new StringBuffer();
                cityDetail.append((deposit.getCity().substring(0, 2))).append("   ");
                cityDetail.append(totalDepositStr).append("   ");
                cityDetail.append(cardTotalStr).append("   ");
                cityDetail.append(cardPayTotalStr).append("\n");
//                cityDetail.append(rate.doubleValue()).append("%\n");

                JSONObject jsonObj = new JSONObject();
                jsonObj.put("num", totalDeposit);//根据总押户排序
                jsonObj.put("content", cityDetail.toString());
                cityDetailList.add(jsonObj);

                //汇总
                num1 += cardTotal;
                num2 += cardPayTotal;
                num3 += totalDeposit;
//                num1Yesterday += cardTotalYesterday;
            }
        }

        //统计内容
        StringBuffer content = new StringBuffer();
        content.append("【每日统计】\n");
        content.append("开始时间：").append(startTime).append("\n");
        content.append("结束时间：").append(endTime).append("\n\n");

        //汇总
        String num1Str = String.valueOf(num1);
        String num2Str = String.valueOf(num2);
        String num3Str = String.valueOf(num3);
        num1Str = StringUtils.rightPad(num1Str, 6, "  ");
        num2Str = StringUtils.rightPad(num2Str, 6, "  ");
        num3Str = StringUtils.rightPad(num3Str, 6, "  ");

//        /** 本次统计数 - 上次统计数 ÷  上次统计数 = 环比增长率 */
//        BigDecimal rate = new BigDecimal((num1-num1Yesterday));
//        if(num1Yesterday != 0){
//            rate = rate.divide(new BigDecimal(num1Yesterday), 3, BigDecimal.ROUND_HALF_UP);
//            rate = rate.multiply(new BigDecimal(100));
//        }else{
//            rate = BigDecimal.ZERO;
//        }

        content.append("           总押户   总租户   付费租户\n");
        content.append("总计").append("   ");
        content.append(num3Str).append("   ");
        content.append(num1Str).append("   ");
        content.append(num2Str).append("\n");
//        content.append(rate.doubleValue()).append("%\n");

        Collections.sort(cityDetailList, (a, b) -> b.getIntValue("num") - a.getIntValue("num"));
        cityDetailList.forEach(cityDetail -> {
            content.append(cityDetail.getString("content"));
        });


        //构建钉钉消息报文
        JSONObject textMsg = new JSONObject();
        textMsg.put("msgtype", "text");
        JSONObject jsonContent = new JSONObject();
        jsonContent.put("content", content.toString());
        textMsg.put("text", jsonContent);

        try {
            String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
            String url = HttpUtils.WEBHOOK_TOKEN_TEST;
            if ("prod".equals(pushType)) {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDWeekReportStatistics();
            } else {
                url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
            }
            log.info("推送dingding数据 = {}", textMsg.toJSONString());

            String msg = HttpUtils.sendPushMes(url, textMsg.toJSONString());

            log.info("推送dingding结果 = {}", msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }



    /**
     * 统计昨日的 总在租数、总付费在租数
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/08 20:50
     * @param cardTotalYesterdayMap      昨日 总在租数
     * @param cardPayTotalYesterdayMap   昨日 总付费在租数
     * @return void
     **/
    private void statisticsYesterdayData(Map<String, Integer> cardTotalYesterdayMap, Map<String, Integer> cardPayTotalYesterdayMap){

        Calendar date = Calendar.getInstance();
        date.add(Calendar.DATE, -1);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = dateFormat.format(date.getTime());
        log.info("###statisticsYesterdayData 统计昨日的 总在租数、总付费在租数  dateStr = "+dateStr);

        QueryWrapper<StatUserDayTimepackCard> wrapper = new QueryWrapper<>();
        wrapper.gt("ctime", dateStr+" 00:00:00");
        wrapper.le("ctime", dateStr+" 23:59:59");

        List<StatUserDayTimepackCard> list = statUserDayTimepackCardDao.selectList(wrapper);
        list.forEach(dto -> {

            //今日已激活的月卡总数
            int userActiveCardUsedTotal = Objects.isNull(dto.getUserActiveCardUsedTotal()) ? 0 : dto.getUserActiveCardUsedTotal();
            //今日已激活的付费月卡总数
            int userActiveCardUsedPayTotal = Objects.isNull(dto.getUserActiveCardUsedPayTotal()) ? 0 : dto.getUserActiveCardUsedPayTotal();
            //今日已退款月卡总数
            int dayTimepackCardRefundTotal = Objects.isNull(dto.getDayTimepackCardRefundTotal()) ? 0 : dto.getDayTimepackCardRefundTotal();
            //今日已丢失扣款月卡总数
            int dayTimepackCardLossTotal = Objects.isNull(dto.getDayTimepackCardLossTotal()) ? 0 : dto.getDayTimepackCardLossTotal();

            int cardTotal = userActiveCardUsedTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;
            int cardPayTotal = userActiveCardUsedPayTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;

            cardTotalYesterdayMap.put(dto.getCity(), cardTotal);
            cardPayTotalYesterdayMap.put(dto.getCity(), cardPayTotal);
        });
        log.info("###statisticsYesterdayData 统计昨日的 总在租数 = "+JSONObject.toJSONString(cardTotalYesterdayMap));
        log.info("###statisticsYesterdayData 统计昨日的 总付费在租数 = "+JSONObject.toJSONString(cardPayTotalYesterdayMap));
    }



    public Map<String, StatUserDayTimepackCard> getTimepackeCardDay() {
        log.info("###getTimepackeCardDay 开始执行");

        Calendar toDate = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        String startTime = sdf.format(toDate.getTime());

        toDate.add(Calendar.DATE, 1);
        String endTime = sdf.format(toDate.getTime());

        log.info("###getTimepackeCardDay startTime:{},endTime:{}", startTime, endTime);

        StatUserDayDespositQueryDto queryDto = new StatUserDayDespositQueryDto();
        queryDto.setStartTime(startTime);
        queryDto.setEndTime(endTime);

        //当前时间
        Date ctime = new Date();

        List<FeeStandard> feeStandardList = getFeeCity();

        log.info("###getTimepackeCardDay 城市列表 = {}", JSONObject.toJSONString(feeStandardList));

        Map<String, StatUserDayTimepackCard> userDayDepositMap = new HashMap<>();

        feeStandardList.forEach(feeStandard -> {
            int Count = 0;
            String province = feeStandard.getProvince();
            String city = feeStandard.getCity();
            //查询条件
            queryDto.setCity(city);
            queryDto.setProvince(province);

            /**-----------月卡新规则统计-------------**/
            StatUserDayTimepackCard card = new StatUserDayTimepackCard();
            card.setProvince(province);
            card.setCity(city);//城市
            card.setCtime(ctime);//创建时间
            card.setStatCycle(StatCycleType.DAY.getStatCycle());

            StatUserDayDespositDto dto = statUserDayDepositService.getUserActivationCardTotal(queryDto);//获取有效月卡总数(包含未付费) status=2 and active_status>=0  包括未激活的卡
            Count = dto.getNum();
            card.setUserActivationCardTotal(Count);

            dto = statUserDayDepositService.getUserActivationCardPayTotal(queryDto);//有效付费月卡总数(有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status>=0 and fee>1) 包括未激活的卡
            Count = dto.getNum();
            card.setUserActivationCardPayTotal(Count);

            dto = statUserDayDepositService.getUserActiveCardUsedTotal(queryDto);//获取已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
            Count = dto.getNum();
            card.setUserActiveCardUsedTotal(Count);

            dto = statUserDayDepositService.getUserActiveCardUsedPayTotal(queryDto);//已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
            Count = dto.getNum();
            card.setUserActiveCardUsedPayTotal(Count);

            dto = statUserDayDepositService.getDayTimepackCardPurchaseTotal(queryDto);//今日新增月卡总数，包含自费，企业，包含今日购买又退款的等等    pay_time=今天 and status>1
            Count = dto.getNum();
            card.setDayTimepackCardPurchaseTotal(Count);

            dto = statUserDayDepositService.getDayTimepackCardPurchasePayTotal(queryDto);//今日新增付费购买月卡总数，包含自费，企业，包含今日购买又退款的等等    pay_time=今天 and status>1 and fee>1
            Count = dto.getNum();
            card.setDayTimepackCardPurchasePayTotal(Count);

            dto = statUserDayDepositService.getDayTimepackCardLossTotal(queryDto);//今日退款扣除月卡总数，包含自费，优惠券,企业等等    refund_time=昨天 and status=9
            Count = dto.getNum();
            card.setDayTimepackCardLossTotal(Count);

            dto = statUserDayDepositService.getDayTimepackCardRefundTotal(queryDto);//今日退款月卡总数，包含自费，企业等等    refund_time=今天 and status=7
            Count = dto.getNum();
            card.setDayTimepackCardRefundTotal(Count);

            dto = statUserDayDepositService.getDayTimepackCardExpireTotal(queryDto);//今日到期月卡总数，包含自费，优惠券，企业等等    valid_time=今天 and status=2
            Count = dto.getNum();
            card.setDayTimepackCardExpireTotal(Count);

            //TODO 2020-4-20 新增2日内到期月卡总数统计
            dto = statUserDayDepositService.getDayTimepackCardExpireTwoTotal(queryDto);//2日内到期月卡总数，包含自费，优惠券，企业等等
            Count = dto.getNum();
            card.setDayTimepackCardExpireTwoTotal(Count);
            //TODO 2020-4-20 新增3日内到期月卡总数统计
            dto = statUserDayDepositService.getDayTimepackCardExpireThreeTotal(queryDto);//3日内到期月卡总数，包含自费，优惠券，企业等等
            Count = dto.getNum();
            card.setDayTimepackCardExpireThreeTotal(Count);

            //TODO 2020-4-20 新增续费用户数统计 付费的
            dto = statUserDayDepositService.getDayTimepackCardExpireRenewOneTotal(queryDto);//新增今日过期且今日续费用户数，包含自费，企业等等
            Count = dto.getNum();
            card.setDayTimepackCardExpireRenewOneTotal(Count);
            //TODO 2020-4-20 新增2日内过期且今日续费用户数
            dto = statUserDayDepositService.getDayTimepackCardExpireRenewTwoTotal(queryDto);//新增2日内过期且今日续费用户数，包含自费，企业等等
            Count = dto.getNum();
            card.setDayTimepackCardExpireRenewTwoTotal(Count);
            //TODO 2020-4-20 新增3日内过期且今日续费用户数
            dto = statUserDayDepositService.getDayTimepackCardExpireRenewThreeTotal(queryDto);//新增2日内过期且今日续费用户数，包含自费，企业等等
            Count = dto.getNum();
            card.setDayTimepackCardExpireRenewThreeTotal(Count);


            // 10日内退款数
            queryDto.setDayNum(10);
            dto = statUserDayDepositService.getDayTimepackCardLossTotalByDay(queryDto);
            Count = dto.getNum();
            card.setTenTimepackCardRefundTotal(Count);

            // 30日内退款数
            queryDto.setDayNum(30);
            dto = statUserDayDepositService.getDayTimepackCardLossTotalByDay(queryDto);
            Count = dto.getNum();
            card.setThirtyTimepackCardRefundTotal(Count);

            // 60日内退款数
            queryDto.setDayNum(60);
            dto = statUserDayDepositService.getDayTimepackCardLossTotalByDay(queryDto);
            Count = dto.getNum();
            card.setSixtyTimepackCardRefundTotal(Count);

            // 90日内退款数TimepackgeCardDay
            queryDto.setDayNum(90);
            dto = statUserDayDepositService.getDayTimepackCardLossTotalByDay(queryDto);
            Count = dto.getNum();
            card.setNinetyTimepackCardRefundTotal(Count);

            // 180日内退款数
            queryDto.setDayNum(180);
            dto = statUserDayDepositService.getDayTimepackCardLossTotalByDay(queryDto);
            Count = dto.getNum();
            card.setHalfTimepackCardRefundTotal(Count);

            // 今日净新增月卡总数
            dto = statUserDayDepositService.getGeneralUserTimePackNetNewCount(queryDto);
            Count = dto.getNum();
            card.setDayTimepackCardPurchaseAdditionsTotal(Count);

            // 今日押金数（个人 + 企业 + 延押）  add by 2020年6月16日 19:06:10
            dto = statUserDayDepositService.getTotalDeposit(queryDto);
            Integer totalDeposit = dto.getNum();
            dto = statUserDayDepositService.getTotalDepositByCompany(queryDto);
            totalDeposit += dto.getNum();
            dto = statUserDayDepositService.getTotalDepositByDelay(queryDto);
            totalDeposit += dto.getNum();
            card.setTotalDeposit(totalDeposit);
            dto.setCity(city);

            //同一城市、同一天不可出现第二条数据、TODO 防止脏数据
            QueryWrapper wrapper = new QueryWrapper<StatUserDayTimepackCard>();
            wrapper.eq("province", province);
            wrapper.eq("city", city);
            wrapper.ge("ctime", queryDto.getStartTime());//大于等于
            wrapper.lt("ctime", queryDto.getEndTime());//小于
            int selectCount = card.selectCount(wrapper);
            if(selectCount == 0){
                //保存统计数据
                card.insert();
            }

            userDayDepositMap.put(dto.getCity(), card);
        });


//        /** 增加 美团渠道数据 */
//        StatUserDayTimepackCard card = new StatUserDayTimepackCard();
//        card.setProvince("美团");
//        card.setCity("美团");//城市
//        card.setCtime(ctime);//创建时间
//        card.setStatCycle(StatCycleType.DAY.getStatCycle());
//
//        //获取已激活的月卡总数（美团渠道）  status=2 and active_status>0
//        Integer num = statUserDayDepositService.getUserActiveCardUsedTotalByMt(queryDto);
//        card.setUserActiveCardUsedTotal(num);
//
//        //今日退款月卡总数（美团渠道）    refund_time=今天 and status=7
//        num = statUserDayDepositService.getDayTimepackCardRefundTotalByMt(queryDto);
//        card.setDayTimepackCardRefundTotal(num);
//
//        //今日丢失月卡总数（美团渠道）    utime=今天 and status=9
//        num = statUserDayDepositService.getDayTimepackCardLossTotalByMt(queryDto);
//        card.setDayTimepackCardLossTotal(num);
//
//        //已激活的付费月卡总数（美团渠道）  status=2 and active_status>0 and fee>1
//        num = statUserDayDepositService.getUserActiveCardUsedPayTotalByMt(queryDto);
//        card.setUserActiveCardUsedPayTotal(num);
//
//        card.insert();
//
//        userDayDepositMap.put(card.getCity(), card);



        return userDayDepositMap;
    }


    public List<FeeStandard> getFeeCity() {
        QueryWrapper<FeeStandard> wrapper = new QueryWrapper<>();
        wrapper.eq("is_deleted", false);
        wrapper.orderByAsc("id");
        List<FeeStandard> list = feeStandardDao.selectList(wrapper);
        return list;
    }


}
