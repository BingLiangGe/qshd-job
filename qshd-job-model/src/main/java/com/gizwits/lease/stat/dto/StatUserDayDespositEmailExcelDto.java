package com.gizwits.lease.stat.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户每日/周押金租金统计 数据导出
 */
@Data
public class StatUserDayDespositEmailExcelDto {
    /**
     * 添加时间
     */
    private Date ctime;


    /**
     * 有效月租用户总数  去重用户
     */
    private Integer monthRentManCount1 = 0;
    private Integer monthRentManCount2 = 0;
    private Integer monthRentManCount3 = 0;
    private Integer monthRentManCount4 = 0;

    private Integer monthRentManCountTatol = 0;
    private Integer monthRentManCountChange = 0;//变化数 由当日统计-昨日统计

    private Integer monthRentManCount1Change = 0;
    private Integer monthRentManCount2Change = 0;
    private Integer monthRentManCount3Change = 0;
    private Integer monthRentManCount4Change = 0;


    /**
     * 新月卡规则统计
     */

    //在租数
    private Integer userActiveCardUsedTotal1 = 0;//深圳
    private Integer userActiveCardUsedTotal2 = 0;//广州
    private Integer userActiveCardUsedTotal3 = 0;//东莞
    private Integer userActiveCardUsedTotal4 = 0;//佛山
    private Integer userActiveCardUsedTotal5 = 0;//惠州
    private Integer userActiveCardUsedTotal6 = 0;//福州
    private Integer userActiveCardUsedTotal7 = 0;//泰州
    private Integer userActiveCardUsedTotal8 = 0;//淮安
    private Integer userActiveCardUsedTotal9 = 0;//厦门
    private Integer userActiveCardUsedTotal10 = 0;//镇江
    private Integer userActiveCardUsedTotal11 = 0;//清远
    private Integer userActiveCardUsedTotal12 = 0;//韶关

    private Integer userActiveCardUsedTotalAll = 0;//总在租数
    private Integer userActiveCardUsedTotalAllChange = 0;//总在租环比

    private Integer userActiveCardUsedPayTotalAll = 0;//付费总数
    private Integer dayTimepackCardRefundTotalAll = 0;//退款总数

    private Integer userActiveCardUsedPayTotalAllChange = 0;//付费总数变化
    private Integer dayTimepackCardRefundTotalAllChange = 0;//退款总数变化

    //总1日内到期数
    private Integer dayTimepackCardExpireTotalAll = 0;//1日到期总数
    private Integer dayTimepackCardExpireTotalAll2 = 0;//2日到期总数
    private Integer dayTimepackCardExpireTotalAll3 = 0;//3日到期总数

    private Integer dayTimepackCardExpireRenewTotalAll = 0;//1日续费总数
    private Integer dayTimepackCardExpireRenewTotalAll2 = 0;//2日续费总数
    private Integer dayTimepackCardExpireRenewTotalAll3 = 0;//3日续费总数

    //总1日内到期环比
    private Integer dayTimepackCardExpireTotalAllChange = 0;//1日到期总数变化
    private Integer dayTimepackCardExpireTotalAllChange2 = 0;//2日到期总数变化
    private Integer dayTimepackCardExpireTotalAllChange3 = 0;//3日到期总数变化

    private Integer dayTimepackCardExpireTotalRenewAllChange = 0;//1日续费总数变化
    private Integer dayTimepackCardExpireTotalRenewAllChange2 = 0;//1日续费总数变化
    private Integer dayTimepackCardExpireTotalRenewAllChange3 = 0;//1日续费总数变化


    //今日已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
    private Integer userActiveCardUsedPayTotal1 = 0;//深圳市付费在租数
    private Integer userActiveCardUsedPayTotal2 = 0;
    private Integer userActiveCardUsedPayTotal3 = 0;
    private Integer userActiveCardUsedPayTotal4 = 0;
    private Integer userActiveCardUsedPayTotal5 = 0;
    private Integer userActiveCardUsedPayTotal6 = 0;
    private Integer userActiveCardUsedPayTotal7 = 0;
    private Integer userActiveCardUsedPayTotal8 = 0;
    private Integer userActiveCardUsedPayTotal9 = 0;//厦门市付费在租数
    private Integer userActiveCardUsedPayTotal10 = 0;//镇江市付费在租数
    private Integer userActiveCardUsedPayTotal11 = 0;//清远市付费在租数
    private Integer userActiveCardUsedPayTotal12 = 0;//韶关市付费在租数

    //今日退款月卡总数，包含自费，企业等等   refund_time=今天 and status=7
    private Integer dayTimepackCardRefundTotal1 = 0;//深圳市流失数
    private Integer dayTimepackCardRefundTotal2 = 0;
    private Integer dayTimepackCardRefundTotal3 = 0;
    private Integer dayTimepackCardRefundTotal4 = 0;
    private Integer dayTimepackCardRefundTotal5 = 0;
    private Integer dayTimepackCardRefundTotal6 = 0;
    private Integer dayTimepackCardRefundTotal7 = 0;
    private Integer dayTimepackCardRefundTotal8 = 0;
    private Integer dayTimepackCardRefundTotal9 = 0;//厦门市流失数
    private Integer dayTimepackCardRefundTotal10 = 0;//镇江流失数
    private Integer dayTimepackCardRefundTotal11 = 0;//清远市流失数
    private Integer dayTimepackCardRefundTotal12 = 0;//韶关市流失数


    //1日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpireTotal1 = 0;//深圳
    private Integer dayTimepackCardExpireTotal2 = 0;
    private Integer dayTimepackCardExpireTotal3 = 0;
    private Integer dayTimepackCardExpireTotal4 = 0;
    private Integer dayTimepackCardExpireTotal5 = 0;
    private Integer dayTimepackCardExpireTotal6 = 0;
    private Integer dayTimepackCardExpireTotal7 = 0;
    private Integer dayTimepackCardExpireTotal8 = 0;
    private Integer dayTimepackCardExpireTotal9 = 0;//厦门
    private Integer dayTimepackCardExpireTotal10 = 0;//镇江
    private Integer dayTimepackCardExpireTotal11 = 0;//清远
    private Integer dayTimepackCardExpireTotal12 = 0;//韶关


    //2日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpire2Total1 = 0;//深圳
    private Integer dayTimepackCardExpire2Total2 = 0;
    private Integer dayTimepackCardExpire2Total3 = 0;
    private Integer dayTimepackCardExpire2Total4 = 0;
    private Integer dayTimepackCardExpire2Total5 = 0;
    private Integer dayTimepackCardExpire2Total6 = 0;
    private Integer dayTimepackCardExpire2Total7 = 0;
    private Integer dayTimepackCardExpire2Total8 = 0;
    private Integer dayTimepackCardExpire2Total9 = 0;//厦门
    private Integer dayTimepackCardExpire2Total10 = 0;//镇江
    private Integer dayTimepackCardExpire2Total11 = 0;//清远
    private Integer dayTimepackCardExpire2Total12 = 0;//韶关


    //3日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpire3Total1 = 0;//深圳
    private Integer dayTimepackCardExpire3Total2 = 0;
    private Integer dayTimepackCardExpire3Total3 = 0;
    private Integer dayTimepackCardExpire3Total4 = 0;
    private Integer dayTimepackCardExpire3Total5 = 0;
    private Integer dayTimepackCardExpire3Total6 = 0;
    private Integer dayTimepackCardExpire3Total7 = 0;
    private Integer dayTimepackCardExpire3Total8 = 0;
    private Integer dayTimepackCardExpire3Total9 = 0;//厦门
    private Integer dayTimepackCardExpire3Total10 = 0;//镇江
    private Integer dayTimepackCardExpire3Total11 = 0;//清远
    private Integer dayTimepackCardExpire3Total12 = 0;//韶关



    //1日过期续费月卡总数
    private Integer dayTimepackCardExpireRenewTotal1 = 0;//深圳
    private Integer dayTimepackCardExpireRenewTotal2 = 0;
    private Integer dayTimepackCardExpireRenewTotal3 = 0;
    private Integer dayTimepackCardExpireRenewTotal4 = 0;
    private Integer dayTimepackCardExpireRenewTotal5 = 0;
    private Integer dayTimepackCardExpireRenewTotal6 = 0;
    private Integer dayTimepackCardExpireRenewTotal7 = 0;
    private Integer dayTimepackCardExpireRenewTotal8 = 0;
    private Integer dayTimepackCardExpireRenewTotal9 = 0;//厦门
    private Integer dayTimepackCardExpireRenewTotal10 = 0;//镇江
    private Integer dayTimepackCardExpireRenewTotal11 = 0;//清远
    private Integer dayTimepackCardExpireRenewTotal12 = 0;//韶关


    //2日过期续费月卡总数
    private Integer dayTimepackCardExpireRenew2Total1 = 0;//深圳
    private Integer dayTimepackCardExpireRenew2Total2 = 0;
    private Integer dayTimepackCardExpireRenew2Total3 = 0;
    private Integer dayTimepackCardExpireRenew2Total4 = 0;
    private Integer dayTimepackCardExpireRenew2Total5 = 0;
    private Integer dayTimepackCardExpireRenew2Total6 = 0;
    private Integer dayTimepackCardExpireRenew2Total7 = 0;
    private Integer dayTimepackCardExpireRenew2Total8 = 0;
    private Integer dayTimepackCardExpireRenew2Total9 = 0;//厦门
    private Integer dayTimepackCardExpireRenew2Total10 = 0;//镇江
    private Integer dayTimepackCardExpireRenew2Total11 = 0;//清远
    private Integer dayTimepackCardExpireRenew2Total12 = 0;//韶关


    //3日过期续费月卡总数
    private Integer dayTimepackCardExpireRenew3Total1 = 0;//深圳
    private Integer dayTimepackCardExpireRenew3Total2 = 0;
    private Integer dayTimepackCardExpireRenew3Total3 = 0;
    private Integer dayTimepackCardExpireRenew3Total4 = 0;
    private Integer dayTimepackCardExpireRenew3Total5 = 0;
    private Integer dayTimepackCardExpireRenew3Total6 = 0;
    private Integer dayTimepackCardExpireRenew3Total7 = 0;
    private Integer dayTimepackCardExpireRenew3Total8 = 0;
    private Integer dayTimepackCardExpireRenew3Total9 = 0;//厦门
    private Integer dayTimepackCardExpireRenew3Total10 = 0;//镇江
    private Integer dayTimepackCardExpireRenew3Total11 = 0;//清远
    private Integer dayTimepackCardExpireRenew3Total12 = 0;//韶关


    //1日续费率
    private BigDecimal dayTimepackCardExpireRenewRateTotal1 = BigDecimal.ZERO;//深圳
    private BigDecimal dayTimepackCardExpireRenewRateTotal2 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal3 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal4 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal5 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal6 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal7 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal8 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRateTotal9 = BigDecimal.ZERO;//厦门
    private BigDecimal dayTimepackCardExpireRenewRateTotal10 = BigDecimal.ZERO;//镇江
    private BigDecimal dayTimepackCardExpireRenewRateTotal11 = BigDecimal.ZERO;//清远
    private BigDecimal dayTimepackCardExpireRenewRateTotal12 = BigDecimal.ZERO;//韶关


    //2日续费率
    private BigDecimal dayTimepackCardExpireRenewRate2Total1 = BigDecimal.ZERO;//深圳
    private BigDecimal dayTimepackCardExpireRenewRate2Total2 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total3 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total4 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total5 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total6 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total7 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total8 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate2Total9 = BigDecimal.ZERO;//厦门
    private BigDecimal dayTimepackCardExpireRenewRate2Total10 = BigDecimal.ZERO;//镇江
    private BigDecimal dayTimepackCardExpireRenewRate2Total11 = BigDecimal.ZERO;//清远
    private BigDecimal dayTimepackCardExpireRenewRate2Total12 = BigDecimal.ZERO;//韶关


    //3日续费率
    private BigDecimal dayTimepackCardExpireRenewRate3Total1 = BigDecimal.ZERO;//深圳
    private BigDecimal dayTimepackCardExpireRenewRate3Total2 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total3 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total4 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total5 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total6 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total7 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total8 = BigDecimal.ZERO;
    private BigDecimal dayTimepackCardExpireRenewRate3Total9 = BigDecimal.ZERO;//厦门
    private BigDecimal dayTimepackCardExpireRenewRate3Total10 = BigDecimal.ZERO;//镇江
    private BigDecimal dayTimepackCardExpireRenewRate3Total11 = BigDecimal.ZERO;//清远
    private BigDecimal dayTimepackCardExpireRenewRate3Total12 = BigDecimal.ZERO;//韶关


    /**
     * 变化数
     */
    //今日已激活的月卡总数 变化数
    private Integer userActiveCardUsedTotal1Change = 0;//深圳市环比
    private Integer userActiveCardUsedTotal2Change = 0;
    private Integer userActiveCardUsedTotal3Change = 0;
    private Integer userActiveCardUsedTotal4Change = 0;
    private Integer userActiveCardUsedTotal5Change = 0;
    private Integer userActiveCardUsedTotal6Change = 0;
    private Integer userActiveCardUsedTotal7Change = 0;
    private Integer userActiveCardUsedTotal8Change = 0;
    private Integer userActiveCardUsedTotal9Change = 0;//厦门市环比
    private Integer userActiveCardUsedTotal10Change = 0;//镇江市环比
    private Integer userActiveCardUsedTotal11Change = 0;//清远市环比
    private Integer userActiveCardUsedTotal12Change = 0;//韶关市环比


    //今日已激活的付费月卡总数 变化数
    private Integer userActiveCardUsedPayTotal1Change = 0;//深圳市付费环比
    private Integer userActiveCardUsedPayTotal2Change = 0;
    private Integer userActiveCardUsedPayTotal3Change = 0;
    private Integer userActiveCardUsedPayTotal4Change = 0;
    private Integer userActiveCardUsedPayTotal5Change = 0;
    private Integer userActiveCardUsedPayTotal6Change = 0;
    private Integer userActiveCardUsedPayTotal7Change = 0;
    private Integer userActiveCardUsedPayTotal8Change = 0;
    private Integer userActiveCardUsedPayTotal9Change = 0;//厦门市付费环比
    private Integer userActiveCardUsedPayTotal10Change = 0;//镇江市付费环比
    private Integer userActiveCardUsedPayTotal11Change = 0;//清远市付费环比
    private Integer userActiveCardUsedPayTotal12Change = 0;//韶关市付费环比


    ////今日退款月卡总数 变化数
    private Integer dayTimepackCardRefundTotal1Change = 0;//深圳市流失环比
    private Integer dayTimepackCardRefundTotal2Change = 0;
    private Integer dayTimepackCardRefundTotal3Change = 0;
    private Integer dayTimepackCardRefundTotal4Change = 0;
    private Integer dayTimepackCardRefundTotal5Change = 0;
    private Integer dayTimepackCardRefundTotal6Change = 0;
    private Integer dayTimepackCardRefundTotal7Change = 0;
    private Integer dayTimepackCardRefundTotal8Change = 0;
    private Integer dayTimepackCardRefundTotal9Change = 0;//厦门市流失环比
    private Integer dayTimepackCardRefundTotal10Change = 0;//镇江市流失环比
    private Integer dayTimepackCardRefundTotal11Change = 0;//清远市流失环比
    private Integer dayTimepackCardRefundTotal12Change = 0;//韶关市流失环比

    //深圳市1日到期环比
    private Integer dayTimepackCardExpireTotal1Change1 = 0;//1日到期月卡变化，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    private Integer dayTimepackCardExpireTotal1Change2 = 0;//1日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal1Change3 = 0;//1日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal1Change4 = 0;//1日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal1Change5 = 0;
    private Integer dayTimepackCardExpireTotal1Change6 = 0;
    private Integer dayTimepackCardExpireTotal1Change7 = 0;
    private Integer dayTimepackCardExpireTotal1Change8 = 0;
    private Integer dayTimepackCardExpireTotal1Change9 = 0;
    private Integer dayTimepackCardExpireTotal1Change10 = 0;//镇江
    private Integer dayTimepackCardExpireTotal1Change11 = 0;//清远
    private Integer dayTimepackCardExpireTotal1Change12 = 0;//韶关

    private Integer dayTimepackCardExpireTotal2Change1 = 0;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change2 = 0;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change3 = 0;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change4 = 0;//2日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal2Change5 = 0;
    private Integer dayTimepackCardExpireTotal2Change6 = 0;
    private Integer dayTimepackCardExpireTotal2Change7 = 0;
    private Integer dayTimepackCardExpireTotal2Change8 = 0;
    private Integer dayTimepackCardExpireTotal2Change9 = 0;
    private Integer dayTimepackCardExpireTotal2Change10 = 0;//镇江
    private Integer dayTimepackCardExpireTotal2Change11 = 0;//清远
    private Integer dayTimepackCardExpireTotal2Change12 = 0;//韶关

    private Integer dayTimepackCardExpireTotal3Change1 = 0;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change2 = 0;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change3 = 0;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change4 = 0;//3日到期月卡变化，包含自费，优惠券，企业等等
    private Integer dayTimepackCardExpireTotal3Change5 = 0;
    private Integer dayTimepackCardExpireTotal3Change6 = 0;
    private Integer dayTimepackCardExpireTotal3Change7 = 0;
    private Integer dayTimepackCardExpireTotal3Change8 = 0;
    private Integer dayTimepackCardExpireTotal3Change9 = 0;
    private Integer dayTimepackCardExpireTotal3Change10 = 0;//镇江
    private Integer dayTimepackCardExpireTotal3Change11 = 0;//清远
    private Integer dayTimepackCardExpireTotal3Change12 = 0;//韶关

    private Integer dayTimepackCardExpireRenewTotal1Change1 = 0;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change2 = 0;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change3 = 0;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change4 = 0;//1日续费变化
    private Integer dayTimepackCardExpireRenewTotal1Change5 = 0;
    private Integer dayTimepackCardExpireRenewTotal1Change6 = 0;
    private Integer dayTimepackCardExpireRenewTotal1Change7 = 0;
    private Integer dayTimepackCardExpireRenewTotal1Change8 = 0;
    private Integer dayTimepackCardExpireRenewTotal1Change9 = 0;
    private Integer dayTimepackCardExpireRenewTotal1Change10 = 0;//镇江
    private Integer dayTimepackCardExpireRenewTotal1Change11 = 0;//清远
    private Integer dayTimepackCardExpireRenewTotal1Change12 = 0;//韶关

    private Integer dayTimepackCardExpireRenewTotal2Change1 = 0;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change2 = 0;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change3 = 0;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change4 = 0;//2日续费变化
    private Integer dayTimepackCardExpireRenewTotal2Change5 = 0;
    private Integer dayTimepackCardExpireRenewTotal2Change6 = 0;
    private Integer dayTimepackCardExpireRenewTotal2Change7 = 0;
    private Integer dayTimepackCardExpireRenewTotal2Change8 = 0;
    private Integer dayTimepackCardExpireRenewTotal2Change9 = 0;
    private Integer dayTimepackCardExpireRenewTotal2Change10 = 0;//镇江
    private Integer dayTimepackCardExpireRenewTotal2Change11 = 0;//清远
    private Integer dayTimepackCardExpireRenewTotal2Change12 = 0;//韶关

    private Integer dayTimepackCardExpireRenewTotal3Change1 = 0;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change2 = 0;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change3 = 0;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change4 = 0;//3日续费变化
    private Integer dayTimepackCardExpireRenewTotal3Change5 = 0;
    private Integer dayTimepackCardExpireRenewTotal3Change6 = 0;
    private Integer dayTimepackCardExpireRenewTotal3Change7 = 0;
    private Integer dayTimepackCardExpireRenewTotal3Change8 = 0;
    private Integer dayTimepackCardExpireRenewTotal3Change9 = 0;
    private Integer dayTimepackCardExpireRenewTotal3Change10 = 0;//镇江
    private Integer dayTimepackCardExpireRenewTotal3Change11 = 0;//清远
    private Integer dayTimepackCardExpireRenewTotal3Change12 = 0;//韶关

}