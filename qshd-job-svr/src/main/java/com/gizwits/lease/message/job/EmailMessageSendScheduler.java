package com.gizwits.lease.message.job;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.stat.dao.StatUserDayDepositDao;
import com.gizwits.lease.stat.dao.StatUserDayTimepackCardDao;
import com.gizwits.lease.stat.dto.StatUserDayDespositEmailExcelDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositListDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositQueryDto;
import com.gizwits.lease.stat.dto.StatUserDayTimepackCardListDto;
import com.gizwits.lease.utils.JxlExcelUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 邮箱定时发送数据
 * Created by yinhui on 2017/8/8.
 */
@RestController
@Component
public class EmailMessageSendScheduler {
    protected static Logger log = LoggerFactory.getLogger(EmailMessageSendScheduler.class);

    @Autowired
    private StatUserDayDepositDao statUserDayDepositDao;
    @Autowired
    private StatUserDayTimepackCardDao statUserDayTimepackCardDao;

    public static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");


    @RequestMapping("/testSendEmailMessage")
    public void testSendEmailMessage(String pwd) {
        log.info("###testSendEmailMessage 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            startSendEmailMessage();
        }else{
            log.info("###testSendEmailMessage 手动触发失败、密码不对");
        }
    }

//    @Scheduled( fixedRate = 1000*60*60)//启动时执行一次，之后每隔N分钟执行一次
    @Scheduled(cron = "0 0 7 * * ?")
    public void startSendEmailMessage() {
        String logPrefix = "###startSendEmailMessage 定时每日发送邮件在租、流失、到期统计";
        log.info("{}  开始", logPrefix);
        long times  = System.currentTimeMillis();

        //开始时间
        Date date = new Date();
        SimpleDateFormat sdfstat = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat fileTimeName = new SimpleDateFormat("yyyy-MM-dd HH_mm_ss");
        String time = sdf.format(date);

        ExportHelper<StatUserDayDespositQueryDto, String> helperCard = new ExportHelper<>();
        ExportHelper<StatUserDayDespositQueryDto, String> helperLapsed = new ExportHelper<>();
        ExportHelper<StatUserDayDespositQueryDto, String> helperOverdue = new ExportHelper<>();

        String[] QueryCity = {
                "深圳市", "广州市", "东莞市", "佛山市",
                //新增城市
                "惠州市", "福州市", "泰州市", "淮安市", "厦门市",
                //新增城市
                "镇江市", "清远市",
                //新增城市
                "韶关市",
        };


        /**  在租用户数 Excel  */
        String[] TitleCard = {"日期",

                "深圳市在租数", "广州市在租数", "东莞市在租数", "佛山市在租数",
                //新增城市
                "惠州市在租数", "福州市在租数", "泰州市在租数", "淮安市在租数", "厦门市在租数",
                //新增城市
                "镇江市在租数", "清远市在租数",
                //新增城市
                "韶关市在租数",

                "总在租数", "总在租环比",

                "深圳市环比", "广州市环比", "东莞市环比", "佛山市环比",
                //新增城市
                "惠州市环比", "福州市环比", "泰州市环比", "淮安市环比", "厦门市环比",
                //新增城市
                "镇江市环比", "清远市环比",
                //新增城市
                "韶关市环比",

                "深圳市付费在租数", "广州市付费在租数", "东莞市付费在租数", "佛山市付费在租数",
                //新增城市
                "惠州市付费在租数", "福州市付费在租数", "泰州市付费在租数", "淮安市付费在租数", "厦门市付费在租数",
                //新增城市
                "镇江市付费在租数", "清远市付费在租数",
                //新增城市
                "韶关市付费在租数",

                "总付费在租数", "总付费环比",

                "深圳市付费环比", "广州市付费环比", "东莞市付费环比", "佛山市付费环比",
                //新增城市
                "惠州市付费环比", "福州市付费环比", "泰州市付费环比", "淮安市付费环比", "厦门市付费环比",
                //新增城市
                "镇江市付费环比", "清远市付费环比",
                //新增城市
                "韶关市付费环比",

        };
        String[] propertiesCard = {"ctime",

                //"深圳市在租数", "广州市在租数", "东莞市在租数", "佛山市在租数",
                "userActiveCardUsedTotal1", "userActiveCardUsedTotal2", "userActiveCardUsedTotal3", "userActiveCardUsedTotal4",
                //"惠州市在租数", "福州市在租数", "泰州市在租数", "淮安市在租数", "厦门市在租数",
                "userActiveCardUsedTotal5", "userActiveCardUsedTotal6", "userActiveCardUsedTotal7", "userActiveCardUsedTotal8", "userActiveCardUsedTotal9",
                //"镇江市在租数", "清远市在租数",
                "userActiveCardUsedTotal10", "userActiveCardUsedTotal11",
                //"韶关市在租数",
                "userActiveCardUsedTotal12",

                //"总在租数", "总在租环比",
                "userActiveCardUsedTotalAll", "userActiveCardUsedTotalAllChange",

                //"深圳市环比", "广州市环比", "东莞市环比", "佛山市环比",
                "userActiveCardUsedTotal1Change", "userActiveCardUsedTotal2Change", "userActiveCardUsedTotal3Change", "userActiveCardUsedTotal4Change",
                //"惠州市环比", "福州市环比", "泰州市环比", "淮安市环比", "厦门市环比",
                "userActiveCardUsedTotal5Change", "userActiveCardUsedTotal6Change", "userActiveCardUsedTotal7Change", "userActiveCardUsedTotal8Change","userActiveCardUsedTotal9Change",
                //"镇江市环比", "清远市环比",
                "userActiveCardUsedTotal10Change", "userActiveCardUsedTotal11Change",
                //"韶关市环比",
                "userActiveCardUsedTotal12Change",

                //"深圳市付费在租数", "广州市付费在租数", "东莞市付费在租数", "佛山市付费在租数",
                "userActiveCardUsedPayTotal1", "userActiveCardUsedPayTotal2", "userActiveCardUsedPayTotal3", "userActiveCardUsedPayTotal4",
                //"惠州市付费在租数", "福州市付费在租数", "泰州市付费在租数", "淮安市付费在租数", "厦门市付费在租数",
                "userActiveCardUsedPayTotal5", "userActiveCardUsedPayTotal6", "userActiveCardUsedPayTotal7", "userActiveCardUsedPayTotal8", "userActiveCardUsedPayTotal9",
                //"镇江市付费在租数", "清远市付费在租数",
                "userActiveCardUsedPayTotal10", "userActiveCardUsedPayTotal11",
                //"韶关市付费在租数",
                "userActiveCardUsedPayTotal12",

                //"总付费在租数", "总付费环比",
                "userActiveCardUsedPayTotalAll", "userActiveCardUsedPayTotalAllChange",

                //"深圳市付费环比", "广州市付费环比", "东莞市付费环比", "佛山市付费环比",
                "userActiveCardUsedPayTotal1Change", "userActiveCardUsedPayTotal2Change", "userActiveCardUsedPayTotal3Change", "userActiveCardUsedPayTotal4Change",
                //"惠州市付费环比", "福州市付费环比", "泰州市付费环比", "淮安市付费环比", "厦门市付费环比",
                "userActiveCardUsedPayTotal5Change", "userActiveCardUsedPayTotal6Change", "userActiveCardUsedPayTotal7Change", "userActiveCardUsedPayTotal8Change","userActiveCardUsedPayTotal9Change",
                //"镇江市付费环比", "清远市付费环比"
                "userActiveCardUsedPayTotal10Change", "userActiveCardUsedPayTotal11Change",
                //"韶关市付费环比",
                "userActiveCardUsedPayTotal12Change",
        };


        /**  流失用户数 Excel  */
        String[] TitleLapsed = {"日期",
                "深圳市流失数", "广州市流失数", "东莞市流失数", "佛山市流失数",
                //新增城市
                "惠州市流失数", "福州市流失数", "泰州市流失数", "淮安市流失数", "厦门市流失数",
                //新增城市
                "镇江市流失数", "清远市流失数",
                //新增城市
                "韶关市流失数",

                "总流失数", "总流失环比",

                "深圳市流失环比", "广州市流失环比", "东莞市流失环比", "佛山市流失环比",
                //新增城市
                "惠州市流失环比", "福州市流失环比", "泰州市流失环比", "淮安市流失环比", "厦门市流失环比",
                //新增城市
                "镇江市流失环比", "清远市流失环比",
                //新增城市
                "韶关市流失环比",

        };
        String[] propertiesLapsed = {"ctime",
                //"深圳市流失数", "广州市流失数", "东莞市流失数", "佛山市流失数",
                "dayTimepackCardRefundTotal1", "dayTimepackCardRefundTotal2", "dayTimepackCardRefundTotal3", "dayTimepackCardRefundTotal4",
                //"惠州市流失数", "福州市流失数", "泰州市流失数", "淮安市流失数", "厦门市流失数",
                "dayTimepackCardRefundTotal5", "dayTimepackCardRefundTotal6", "dayTimepackCardRefundTotal7", "dayTimepackCardRefundTotal8","dayTimepackCardRefundTotal9",
                //"镇江市流失数", "清远市流失数",
                "dayTimepackCardRefundTotal10", "dayTimepackCardRefundTotal11",
                //"韶关市流失数",
                "dayTimepackCardRefundTotal12",

                //"总流失数", "总流失环比",
                "dayTimepackCardRefundTotalAll", "dayTimepackCardRefundTotalAllChange",

                //"深圳市流失环比", "广州市流失环比", "东莞市流失环比", "佛山市流失环比",
                "dayTimepackCardRefundTotal1Change", "dayTimepackCardRefundTotal2Change", "dayTimepackCardRefundTotal3Change", "dayTimepackCardRefundTotal4Change",
                //"惠州市流失环比", "福州市流失环比", "泰州市流失环比", "淮安市流失环比", "厦门市流失环比",
                "dayTimepackCardRefundTotal5Change", "dayTimepackCardRefundTotal6Change", "dayTimepackCardRefundTotal7Change", "dayTimepackCardRefundTotal8Change","dayTimepackCardRefundTotal9Change",
                //"镇江市流失环比", "清远市流失环比",
                "dayTimepackCardRefundTotal10Change", "dayTimepackCardRefundTotal11Change",
                //"韶关市流失环比",
                "dayTimepackCardRefundTotal12Change",
        };


        /**  明日到期数 Excel  */
        String[] TitleOverdue = {"日期",
                "深圳市1日内到期数","深圳市1日内续费数","深圳市1日内续费率",
                "深圳市2日内到期数","深圳市2日内续费数","深圳市2日内续费率",
                "深圳市3日内到期数","深圳市3日内续费数","深圳市3日内续费率",

                "广州市1日内到期数","广州市1日内续费数","广州市1日内续费率",
                "广州市2日内到期数","广州市2日内续费数","广州市2日内续费率",
                "广州市3日内到期数","广州市3日内续费数","广州市3日内续费率",

                "东莞市1日内到期数","东莞市1日内续费数","东莞市1日内续费率",
                "东莞市2日内到期数","东莞市2日内续费数","东莞市2日内续费率",
                "东莞市3日内到期数","东莞市3日内续费数","东莞市3日内续费率",

                "佛山市1日内到期数","佛山市1日内续费数","佛山市1日内续费率",
                "佛山市2日内到期数","佛山市2日内续费数","佛山市2日内续费率",
                "佛山市3日内到期数","佛山市3日内续费数","佛山市3日内续费率",

                "惠州市1日内到期数","惠州市1日内续费数","惠州市1日内续费率",
                "惠州市2日内到期数","惠州市2日内续费数","惠州市2日内续费率",
                "惠州市3日内到期数","惠州市3日内续费数","惠州市3日内续费率",

                "福州市1日内到期数","福州市1日内续费数","福州市1日内续费率",
                "福州市2日内到期数","福州市2日内续费数","福州市2日内续费率",
                "福州市3日内到期数","福州市3日内续费数","福州市3日内续费率",

                "泰州市1日内到期数","泰州市1日内续费数","泰州市1日内续费率",
                "泰州市2日内到期数","泰州市2日内续费数","泰州市2日内续费率",
                "泰州市3日内到期数","泰州市3日内续费数","泰州市3日内续费率",

                "淮安市1日内到期数","淮安市1日内续费数","淮安市1日内续费率",
                "淮安市2日内到期数","淮安市2日内续费数","淮安市2日内续费率",
                "淮安市3日内到期数","淮安市3日内续费数","淮安市3日内续费率",

                "厦门市1日内到期数","厦门市1日内续费数","厦门市1日内续费率",
                "厦门市2日内到期数","厦门市2日内续费数","厦门市2日内续费率",
                "厦门市3日内到期数","厦门市3日内续费数","厦门市3日内续费率",

                "镇江市1日内到期数","镇江市1日内续费数","镇江市1日内续费率",
                "镇江市2日内到期数","镇江市2日内续费数","镇江市2日内续费率",
                "镇江市3日内到期数","镇江市3日内续费数","镇江市3日内续费率",

                "清远市1日内到期数","清远市1日内续费数","清远市1日内续费率",
                "清远市2日内到期数","清远市2日内续费数","清远市2日内续费率",
                "清远市3日内到期数","清远市3日内续费数","清远市3日内续费率",

                "韶关市1日内到期数","韶关市1日内续费数","韶关市1日内续费率",
                "韶关市2日内到期数","韶关市2日内续费数","韶关市2日内续费率",
                "韶关市3日内到期数","韶关市3日内续费数","韶关市3日内续费率",


                "总1日内到期数","总1日内续费数",
                "总2日内到期数","总2日内续费数",
                "总3日内到期数","总3日内续费数",

                "总1日内到期环比","总1日内续费环比",
                "总2日内到期环比","总2日内续费环比",
                "总3日内到期环比","总3日内续费环比",


                "深圳市1日内到期环比","深圳市1日续费环比",
                "深圳市2日内到期环比","深圳市2日续费环比",
                "深圳市3日内到期环比","深圳市3日续费环比",

                "广州市1日内到期环比","广州市1日续费环比",
                "广州市2日内到期环比","广州市2日续费环比",
                "广州市3日内到期环比","广州市3日续费环比",

                "东莞市1日内到期环比","东莞市1日续费环比",
                "东莞市2日内到期环比","东莞市2日续费环比",
                "东莞市3日内到期环比","东莞市3日续费环比",

                "佛山市1日内到期环比","佛山市1日续费环比",
                "佛山市2日内到期环比","佛山市2日续费环比",
                "佛山市3日内到期环比","佛山市3日续费环比",

                "惠州市1日内到期环比","惠州市1日续费环比",
                "惠州市2日内到期环比","惠州市2日续费环比",
                "惠州市3日内到期环比","惠州市3日续费环比",

                "福州市1日内到期环比","福州市1日续费环比",
                "福州市2日内到期环比","福州市2日续费环比",
                "福州市3日内到期环比","福州市3日续费环比",

                "泰州市1日内到期环比","泰州市1日续费环比",
                "泰州市2日内到期环比","泰州市2日续费环比",
                "泰州市3日内到期环比","泰州市3日续费环比",

                "淮安市1日内到期环比","淮安市1日续费环比",
                "淮安市2日内到期环比","淮安市2日续费环比",
                "淮安市3日内到期环比","淮安市3日续费环比",

                "厦门市1日内到期环比","厦门市1日续费环比",
                "厦门市2日内到期环比","厦门市2日续费环比",
                "厦门市3日内到期环比","厦门市3日续费环比",

                "镇江市1日内到期环比","镇江市1日续费环比",
                "镇江市2日内到期环比","镇江市2日续费环比",
                "镇江市3日内到期环比","镇江市3日续费环比",

                "清远市1日内到期环比","清远市1日续费环比",
                "清远市2日内到期环比","清远市2日续费环比",
                "清远市3日内到期环比","清远市3日续费环比",

                "韶关市1日内到期环比","韶关市1日续费环比",
                "韶关市2日内到期环比","韶关市2日续费环比",
                "韶关市3日内到期环比","韶关市3日续费环比",
        };
        String[] propertiesOverdue = {"ctime",
                //深圳1
                "dayTimepackCardExpireTotal1",  "dayTimepackCardExpireRenewTotal1",  "dayTimepackCardExpireRenewRateTotal1",
                "dayTimepackCardExpire2Total1", "dayTimepackCardExpireRenew2Total1", "dayTimepackCardExpireRenewRate2Total1",
                "dayTimepackCardExpire3Total1", "dayTimepackCardExpireRenew3Total1", "dayTimepackCardExpireRenewRate3Total1",
                //广州2
                "dayTimepackCardExpireTotal2",  "dayTimepackCardExpireRenewTotal2",  "dayTimepackCardExpireRenewRateTotal2",
                "dayTimepackCardExpire2Total2", "dayTimepackCardExpireRenew2Total2", "dayTimepackCardExpireRenewRate2Total2",
                "dayTimepackCardExpire3Total2", "dayTimepackCardExpireRenew3Total2", "dayTimepackCardExpireRenewRate3Total2",
                //东莞3
                "dayTimepackCardExpireTotal3",  "dayTimepackCardExpireRenewTotal3",  "dayTimepackCardExpireRenewRateTotal3",
                "dayTimepackCardExpire2Total3", "dayTimepackCardExpireRenew2Total3", "dayTimepackCardExpireRenewRate2Total3",
                "dayTimepackCardExpire3Total3", "dayTimepackCardExpireRenew3Total3", "dayTimepackCardExpireRenewRate3Total3",
                //佛山4
                "dayTimepackCardExpireTotal4",  "dayTimepackCardExpireRenewTotal4",  "dayTimepackCardExpireRenewRateTotal4",
                "dayTimepackCardExpire2Total4", "dayTimepackCardExpireRenew2Total4", "dayTimepackCardExpireRenewRate2Total4",
                "dayTimepackCardExpire3Total4", "dayTimepackCardExpireRenew3Total4", "dayTimepackCardExpireRenewRate3Total4",
                //惠州市5
                "dayTimepackCardExpireTotal5",  "dayTimepackCardExpireRenewTotal5",  "dayTimepackCardExpireRenewRateTotal5",
                "dayTimepackCardExpire2Total5", "dayTimepackCardExpireRenew2Total5", "dayTimepackCardExpireRenewRate2Total5",
                "dayTimepackCardExpire3Total5", "dayTimepackCardExpireRenew3Total5", "dayTimepackCardExpireRenewRate3Total5",
                //福州市6
                "dayTimepackCardExpireTotal6",  "dayTimepackCardExpireRenewTotal6",  "dayTimepackCardExpireRenewRateTotal6",
                "dayTimepackCardExpire2Total6", "dayTimepackCardExpireRenew2Total6", "dayTimepackCardExpireRenewRate2Total6",
                "dayTimepackCardExpire3Total6", "dayTimepackCardExpireRenew3Total6", "dayTimepackCardExpireRenewRate3Total6",
                //泰州市7
                "dayTimepackCardExpireTotal7",  "dayTimepackCardExpireRenewTotal7",  "dayTimepackCardExpireRenewRateTotal7",
                "dayTimepackCardExpire2Total7", "dayTimepackCardExpireRenew2Total7", "dayTimepackCardExpireRenewRate2Total7",
                "dayTimepackCardExpire3Total7", "dayTimepackCardExpireRenew3Total7", "dayTimepackCardExpireRenewRate3Total7",
                //淮安市8
                "dayTimepackCardExpireTotal8",  "dayTimepackCardExpireRenewTotal8",  "dayTimepackCardExpireRenewRateTotal8",
                "dayTimepackCardExpire2Total8", "dayTimepackCardExpireRenew2Total8", "dayTimepackCardExpireRenewRate2Total8",
                "dayTimepackCardExpire3Total8", "dayTimepackCardExpireRenew3Total8", "dayTimepackCardExpireRenewRate3Total8",
                //厦门市9
                "dayTimepackCardExpireTotal9",  "dayTimepackCardExpireRenewTotal9",  "dayTimepackCardExpireRenewRateTotal9",
                "dayTimepackCardExpire2Total9", "dayTimepackCardExpireRenew2Total9", "dayTimepackCardExpireRenewRate2Total9",
                "dayTimepackCardExpire3Total9", "dayTimepackCardExpireRenew3Total9", "dayTimepackCardExpireRenewRate3Total9",
                //镇江市10
                "dayTimepackCardExpireTotal10",  "dayTimepackCardExpireRenewTotal10",  "dayTimepackCardExpireRenewRateTotal10",
                "dayTimepackCardExpire2Total10", "dayTimepackCardExpireRenew2Total10", "dayTimepackCardExpireRenewRate2Total10",
                "dayTimepackCardExpire3Total10", "dayTimepackCardExpireRenew3Total10", "dayTimepackCardExpireRenewRate3Total10",
                //清远市11
                "dayTimepackCardExpireTotal11",  "dayTimepackCardExpireRenewTotal11",  "dayTimepackCardExpireRenewRateTotal11",
                "dayTimepackCardExpire2Total11", "dayTimepackCardExpireRenew2Total11", "dayTimepackCardExpireRenewRate2Total11",
                "dayTimepackCardExpire3Total11", "dayTimepackCardExpireRenew3Total11", "dayTimepackCardExpireRenewRate3Total11",
                //韶关市12
                "dayTimepackCardExpireTotal12",  "dayTimepackCardExpireRenewTotal12",  "dayTimepackCardExpireRenewRateTotal12",
                "dayTimepackCardExpire2Total12", "dayTimepackCardExpireRenew2Total12", "dayTimepackCardExpireRenewRate2Total12",
                "dayTimepackCardExpire3Total12", "dayTimepackCardExpireRenew3Total12", "dayTimepackCardExpireRenewRate3Total12",



                //总1日内到期数
                "dayTimepackCardExpireTotalAll", "dayTimepackCardExpireRenewTotalAll",
                "dayTimepackCardExpireTotalAll2","dayTimepackCardExpireRenewTotalAll2",
                "dayTimepackCardExpireTotalAll3","dayTimepackCardExpireRenewTotalAll3",
                //总1日内到期环比
                "dayTimepackCardExpireTotalAllChange","dayTimepackCardExpireTotalRenewAllChange",
                "dayTimepackCardExpireTotalAllChange2","dayTimepackCardExpireTotalRenewAllChange2",
                "dayTimepackCardExpireTotalAllChange3","dayTimepackCardExpireTotalRenewAllChange3",


                //深圳市1日到期环比
                "dayTimepackCardExpireTotal1Change1","dayTimepackCardExpireRenewTotal1Change1",
                "dayTimepackCardExpireTotal2Change1","dayTimepackCardExpireRenewTotal2Change1",
                "dayTimepackCardExpireTotal3Change1","dayTimepackCardExpireRenewTotal3Change1",
                //广州市1日到期环比
                "dayTimepackCardExpireTotal1Change2","dayTimepackCardExpireRenewTotal1Change2",
                "dayTimepackCardExpireTotal2Change2","dayTimepackCardExpireRenewTotal2Change2",
                "dayTimepackCardExpireTotal3Change2","dayTimepackCardExpireRenewTotal3Change2",
                //东莞市1日到期环比
                "dayTimepackCardExpireTotal1Change3","dayTimepackCardExpireRenewTotal1Change3",
                "dayTimepackCardExpireTotal2Change3","dayTimepackCardExpireRenewTotal2Change3",
                "dayTimepackCardExpireTotal3Change3","dayTimepackCardExpireRenewTotal3Change3",
                //佛山市1日到期环比
                "dayTimepackCardExpireTotal1Change4","dayTimepackCardExpireRenewTotal1Change4",
                "dayTimepackCardExpireTotal2Change4","dayTimepackCardExpireRenewTotal2Change4",
                "dayTimepackCardExpireTotal3Change4","dayTimepackCardExpireRenewTotal3Change4",
                //惠州市1日到期环比
                "dayTimepackCardExpireTotal1Change5","dayTimepackCardExpireRenewTotal1Change5",
                "dayTimepackCardExpireTotal2Change5","dayTimepackCardExpireRenewTotal2Change5",
                "dayTimepackCardExpireTotal3Change5","dayTimepackCardExpireRenewTotal3Change5",
                //福州市1日到期环比
                "dayTimepackCardExpireTotal1Change6","dayTimepackCardExpireRenewTotal1Change6",
                "dayTimepackCardExpireTotal2Change6","dayTimepackCardExpireRenewTotal2Change6",
                "dayTimepackCardExpireTotal3Change6","dayTimepackCardExpireRenewTotal3Change6",
                //泰州市1日到期环比
                "dayTimepackCardExpireTotal1Change7","dayTimepackCardExpireRenewTotal1Change7",
                "dayTimepackCardExpireTotal2Change7","dayTimepackCardExpireRenewTotal2Change7",
                "dayTimepackCardExpireTotal3Change7","dayTimepackCardExpireRenewTotal3Change7",
                //淮安市1日到期环比
                "dayTimepackCardExpireTotal1Change8","dayTimepackCardExpireRenewTotal1Change8",
                "dayTimepackCardExpireTotal2Change8","dayTimepackCardExpireRenewTotal2Change8",
                "dayTimepackCardExpireTotal3Change8","dayTimepackCardExpireRenewTotal3Change8",
                //厦门市1日到期环比
                "dayTimepackCardExpireTotal1Change9","dayTimepackCardExpireRenewTotal1Change9",
                "dayTimepackCardExpireTotal2Change9","dayTimepackCardExpireRenewTotal2Change9",
                "dayTimepackCardExpireTotal3Change9","dayTimepackCardExpireRenewTotal3Change9",
                //镇江市1日到期环比
                "dayTimepackCardExpireTotal1Change10","dayTimepackCardExpireRenewTotal1Change10",
                "dayTimepackCardExpireTotal2Change10","dayTimepackCardExpireRenewTotal2Change10",
                "dayTimepackCardExpireTotal3Change10","dayTimepackCardExpireRenewTotal3Change10",
                //清远市1日到期环比
                "dayTimepackCardExpireTotal1Change11","dayTimepackCardExpireRenewTotal1Change11",
                "dayTimepackCardExpireTotal2Change11","dayTimepackCardExpireRenewTotal2Change11",
                "dayTimepackCardExpireTotal3Change11","dayTimepackCardExpireRenewTotal3Change11",
                //韶关市1日到期环比
                "dayTimepackCardExpireTotal1Change12","dayTimepackCardExpireRenewTotal1Change12",
                "dayTimepackCardExpireTotal2Change12","dayTimepackCardExpireRenewTotal2Change12",
                "dayTimepackCardExpireTotal3Change12","dayTimepackCardExpireRenewTotal3Change12",
        };





        Calendar fromDate = Calendar.getInstance();
        Calendar toDate = Calendar.getInstance();
        fromDate.add(Calendar.MONTH, -1);//取上个月
        toDate.add(Calendar.DATE, +1);//取当天统计的数据
        String startTime = sdfstat.format(fromDate.getTime());
        String endTime = sdfstat.format(toDate.getTime());

        StatUserDayDespositQueryDto queryDto = new StatUserDayDespositQueryDto();
        Pageable<StatUserDayDespositQueryDto> pageable = getPageable();

        //月卡总数
        Map<Object, List<StatUserDayTimepackCardListDto>> listMapCard = new HashMap<>();
        queryDto.setStartTime(startTime);
        queryDto.setEndTime(endTime);
        for (String city : QueryCity) {
            queryDto.setCity(city);
            helperCard.setQuery(queryDto);
            pageable.setQuery(helperCard.getQuery());
            listMapCard = this.getCardCityList(pageable, queryDto, listMapCard);
        }

        //月卡总数
        helperCard.setTitles(TitleCard);
        helperCard.setProperties(propertiesCard);
        List<StatUserDayDespositEmailExcelDto> emailExcelDtoListCard = this.listStatUserTimePackageCardData(listMapCard, TitleCard);


        //流失总数
        helperLapsed.setTitles(TitleLapsed);
        helperLapsed.setProperties(propertiesLapsed);
        //流失总数
        List<StatUserDayDespositEmailExcelDto> emailExcelDtoListLapsed = this.listStatUserTimePackageLapsedData(listMapCard, TitleLapsed);


        //明日到期数
        helperOverdue.setTitles(TitleOverdue);
        helperOverdue.setProperties(propertiesOverdue);
        //明日到期数
        List<StatUserDayDespositEmailExcelDto> emailExcelDtoListOverdue = this.listStatUserTimePackageOverdueData(listMapCard, TitleOverdue);


        String filePath = SysConfigUtils.get(CommonSystemConfig.class).getEmailExportXlsPath();
        String[] fileName = {
                "在租用户数-" + fileTimeName.format(date) + ".xls",
                "流失用户数-" + fileTimeName.format(date) + ".xls",
                "明日到期数-" + fileTimeName.format(date) + ".xls",
        };


        //判断文件是否存在
        isChartPathExist(filePath);
        FileOutputStream fileOutputStream = null;
        try {
            String ExportFileTitleName = "默认";
            /*fileOutputStream = new FileOutputStream(filePath + fileName[0]);
            ExportFileTitleName = fileName[0].substring(0, fileName[0].length() - 4);
            export(ExportFileTitleName, helper, emailExcelDtoList, fileOutputStream);*/
            //月卡总数
            fileOutputStream = new FileOutputStream(filePath + fileName[0]);
            ExportFileTitleName = fileName[0].substring(0, fileName[0].length() - 4);
            export(ExportFileTitleName, helperCard, emailExcelDtoListCard, fileOutputStream);

            //流失总数
            fileOutputStream = new FileOutputStream(filePath + fileName[1]);
            ExportFileTitleName = fileName[1].substring(0, fileName[1].length() - 4);
            export(ExportFileTitleName, helperLapsed, emailExcelDtoListLapsed, fileOutputStream);

            //明日到期总数
            fileOutputStream = new FileOutputStream(filePath + fileName[2]);
            ExportFileTitleName = fileName[2].substring(0, fileName[2].length() - 4);
            export(ExportFileTitleName, helperOverdue, emailExcelDtoListOverdue, fileOutputStream);

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }


        String EmailTitle = fileName[0].substring(0, fileName[0].length() - 4);
        sendMail(EmailTitle, fileName, filePath);

        //结束时间
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - times) );
    }

    public void sendMail(String EmailTtile, String[] fileNameList, String filePath) {
        //开始发送邮件
        MailOperation send = new MailOperation();
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";

        String[] to = SysConfigUtils.get(CommonSystemConfig.class).getToEmailAddress();// 收件人
//        String[] to = {"hujianbo@qishihuandian.com"};// 收件人

        String[] toCC = SysConfigUtils.get(CommonSystemConfig.class).getToCCEmailAddress();//抄送人
//        String[] toCC ={"hujianbo@qishihuandian.com"};

        log.warn("###sendMail to:{}", JSONObject.toJSONString(to));
        log.warn("###sendMail toCC:{}", JSONObject.toJSONString(toCC));

        String subject = EmailTtile;//"输入邮件主题";
        //邮箱内容
        StringBuffer sb = new StringBuffer();
        MailBean mb = new MailBean();
        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        for (String fileName : fileNameList) {
            mb.attachFile(filePath + fileName);
        }
        try {
            String res = send.sendMail(mb);
            log.info("邮件发送结果 = "+res);
        } catch (Exception e) {
            log.error("###sendMail 邮件发送异常", e);
        }
    }



    //新月卡规则统计 月卡总数
    private List<StatUserDayDespositEmailExcelDto> listStatUserTimePackageCardData(Map<Object, List<StatUserDayTimepackCardListDto>> listMap, String[] TitleCard) {
        List<StatUserDayDespositEmailExcelDto> emailExcelDtoList = new ArrayList<>();
        String city = null;
        for (Object key : listMap.keySet()) {
            StatUserDayDespositEmailExcelDto emailExcelDto = new StatUserDayDespositEmailExcelDto();
            List<StatUserDayTimepackCardListDto> mapk1 = listMap.get(key);
            int cootCardTotal = 0;
            int cootCardPayTotal = 0;
            for (int i = 0; i < mapk1.size(); i++) {
                StatUserDayTimepackCardListDto statUserDayTimepackCardListDto = mapk1.get(i);
                if (Objects.isNull(emailExcelDto.getCtime())) {
                    emailExcelDto.setCtime(statUserDayTimepackCardListDto.getCtime());
                }
                //今日已激活的月卡总数
                int userActiveCardUsedTotal = Objects.isNull(statUserDayTimepackCardListDto.getUserActiveCardUsedTotal()) ? 0 : statUserDayTimepackCardListDto.getUserActiveCardUsedTotal();
                //今日已激活的付费月卡总数
                int userActiveCardUsedPayTotal = Objects.isNull(statUserDayTimepackCardListDto.getUserActiveCardUsedPayTotal()) ? 0 : statUserDayTimepackCardListDto.getUserActiveCardUsedPayTotal();
                //今日已退款月卡总数
                int dayTimepackCardRefundTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardRefundTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardRefundTotal();
                //今日已丢失扣款月卡总数
                int dayTimepackCardLossTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardLossTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardLossTotal();
                //明日到期月卡总数
                int dayTimepackCardExpireTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireTotal();

                int cardTotal = userActiveCardUsedTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;
                int cardPayTotal = userActiveCardUsedPayTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;


                // 深圳
                for (int a = 1; a < TitleCard.length; a++) {
                    if (TitleCard[a].length() > 3) {
                        city = TitleCard[a].substring(0, 3);
                        log.info("a = {}, city = {}, cardTotal ={}, cardPayTotal = {}", a, city, cardTotal, cardPayTotal);
                        if (statUserDayTimepackCardListDto.getCity().equals(city)) {
                            if (a == 1) {//总数
                                emailExcelDto.setUserActiveCardUsedTotal1(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 2) {
                                emailExcelDto.setUserActiveCardUsedTotal2(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 3) {
                                emailExcelDto.setUserActiveCardUsedTotal3(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 4) {
                                emailExcelDto.setUserActiveCardUsedTotal4(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 5) {
                                emailExcelDto.setUserActiveCardUsedTotal5(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 6) {
                                emailExcelDto.setUserActiveCardUsedTotal6(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 7) {
                                emailExcelDto.setUserActiveCardUsedTotal7(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 8) {
                                emailExcelDto.setUserActiveCardUsedTotal8(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 9) {
                                emailExcelDto.setUserActiveCardUsedTotal9(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 10) {
                                emailExcelDto.setUserActiveCardUsedTotal10(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 11) {
                                emailExcelDto.setUserActiveCardUsedTotal11(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }
                            if (a == 12) {
                                emailExcelDto.setUserActiveCardUsedTotal12(cardTotal);
                                cootCardTotal = cootCardTotal + cardTotal;
                            }


                            //前面数 加几个 这里就得往后推几个
                            if (a == 27) {//付费总数
                                emailExcelDto.setUserActiveCardUsedPayTotal1(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 28) {
                                emailExcelDto.setUserActiveCardUsedPayTotal2(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 29) {
                                emailExcelDto.setUserActiveCardUsedPayTotal3(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 30) {
                                emailExcelDto.setUserActiveCardUsedPayTotal4(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 31) {
                                emailExcelDto.setUserActiveCardUsedPayTotal5(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 32) {
                                emailExcelDto.setUserActiveCardUsedPayTotal6(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 33) {
                                emailExcelDto.setUserActiveCardUsedPayTotal7(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 34) {
                                emailExcelDto.setUserActiveCardUsedPayTotal8(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 35) {
                                emailExcelDto.setUserActiveCardUsedPayTotal9(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 36) {
                                emailExcelDto.setUserActiveCardUsedPayTotal10(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 37) {
                                emailExcelDto.setUserActiveCardUsedPayTotal11(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }
                            if (a == 38) {
                                emailExcelDto.setUserActiveCardUsedPayTotal12(cardPayTotal);
                                cootCardPayTotal = cootCardPayTotal + cardPayTotal;
                            }


                        }
                    }
                }
                emailExcelDto.setUserActiveCardUsedTotalAll(cootCardTotal);//计算总数
                emailExcelDto.setUserActiveCardUsedPayTotalAll(cootCardPayTotal);//计算付费总数
                log.info("cootCardTotal = {}, cootCardPayTotal = {}", cootCardTotal, cootCardPayTotal);
            }
            emailExcelDtoList.add(emailExcelDto);
        }
        Collections.sort(emailExcelDtoList, new SortByAge());
        int num = 0;
        int coot = 0, cootPay = 0;
        int rent1 = 0, rent2 = 0, rent3 = 0, rent4 = 0, rent5 = 0, rent6 = 0, rent7 = 0, rent8 = 0, rent9 = 0, rent10 = 0, rent11 = 0, rent12 = 0;
        int rentPay1 = 0, rentPay2 = 0, rentPay3 = 0, rentPay4 = 0, rentPay5 = 0, rentPay6 = 0, rentPay7 = 0, rentPay8 = 0, rentPay9 = 0, rentPay10 = 0, rentPay11 = 0, rentPay12 = 0;

        int cootChange = 0, cootPayChange = 0;

        int rent1Change = 0, rent2Change = 0, rent3Change = 0, rent4Change = 0, rent5Change = 0, rent6Change = 0, rent7Change = 0, rent8Change = 0, rent9Change = 0, rent10Change = 0, rent11Change = 0, rent12Change = 0;

        int rent1PayChange = 0, rent2PayChange = 0, rent3PayChange = 0, rent4PayChange = 0, rent5PayChange = 0, rent6PayChange = 0, rent7PayChange = 0, rent8PayChange = 0, rent9PayChange = 0, rent10PayChange = 0, rent11PayChange = 0, rent12PayChange = 0;

        for (StatUserDayDespositEmailExcelDto emailExcelDto : emailExcelDtoList) {

            coot = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotalAll()) ? 0 : emailExcelDto.getUserActiveCardUsedTotalAll();//总数
            cootPay = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotalAll()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotalAll();//付费总数

            rent1 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal1()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal1();
            rent2 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal2()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal2();
            rent3 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal3()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal3();
            rent4 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal4()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal4();
            rent5 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal5()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal5();
            rent6 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal6()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal6();
            rent7 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal7()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal7();
            rent8 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal8()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal8();
            rent9 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal9()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal9();
            rent10 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal10()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal10();
            rent11 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal11()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal11();
            rent12 = Objects.isNull(emailExcelDto.getUserActiveCardUsedTotal12()) ? 0 : emailExcelDto.getUserActiveCardUsedTotal12();

            rentPay1 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal1()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal1();
            rentPay2 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal2()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal2();
            rentPay3 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal3()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal3();
            rentPay4 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal4()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal4();
            rentPay5 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal5()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal5();
            rentPay6 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal6()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal6();
            rentPay7 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal7()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal7();
            rentPay8 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal8()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal8();
            rentPay9 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal9()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal9();
            rentPay10 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal10()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal10();
            rentPay11 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal11()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal11();
            rentPay12 = Objects.isNull(emailExcelDto.getUserActiveCardUsedPayTotal12()) ? 0 : emailExcelDto.getUserActiveCardUsedPayTotal12();


            if (num > 0) {

                cootChange = coot - cootChange;
                cootPayChange = cootPay - cootPayChange;

                rent1Change = rent1 - rent1Change;
                rent2Change = rent2 - rent2Change;
                rent3Change = rent3 - rent3Change;
                rent4Change = rent4 - rent4Change;
                rent5Change = rent5 - rent5Change;
                rent6Change = rent6 - rent6Change;
                rent7Change = rent7 - rent7Change;
                rent8Change = rent8 - rent8Change;
                rent9Change = rent9 - rent9Change;
                rent10Change = rent10 - rent10Change;
                rent11Change = rent11 - rent11Change;
                rent12Change = rent12 - rent12Change;

                rent1PayChange = rentPay1 - rent1PayChange;
                rent2PayChange = rentPay2 - rent2PayChange;
                rent3PayChange = rentPay3 - rent3PayChange;
                rent4PayChange = rentPay4 - rent4PayChange;
                rent5PayChange = rentPay5 - rent5PayChange;
                rent6PayChange = rentPay6 - rent6PayChange;
                rent7PayChange = rentPay7 - rent7PayChange;
                rent8PayChange = rentPay8 - rent8PayChange;
                rent9PayChange = rentPay9 - rent9PayChange;
                rent10PayChange = rentPay10 - rent10PayChange;
                rent11PayChange = rentPay11 - rent11PayChange;
                rent12PayChange = rentPay12 - rent12PayChange;

                emailExcelDto.setUserActiveCardUsedTotalAllChange(cootChange);
                emailExcelDto.setUserActiveCardUsedPayTotalAllChange(cootPayChange);

                emailExcelDto.setUserActiveCardUsedTotal1Change(rent1Change);
                emailExcelDto.setUserActiveCardUsedTotal2Change(rent2Change);
                emailExcelDto.setUserActiveCardUsedTotal3Change(rent3Change);
                emailExcelDto.setUserActiveCardUsedTotal4Change(rent4Change);
                emailExcelDto.setUserActiveCardUsedTotal5Change(rent5Change);
                emailExcelDto.setUserActiveCardUsedTotal6Change(rent6Change);
                emailExcelDto.setUserActiveCardUsedTotal7Change(rent7Change);
                emailExcelDto.setUserActiveCardUsedTotal8Change(rent8Change);
                emailExcelDto.setUserActiveCardUsedTotal9Change(rent9Change);
                emailExcelDto.setUserActiveCardUsedTotal10Change(rent10Change);
                emailExcelDto.setUserActiveCardUsedTotal11Change(rent11Change);
                emailExcelDto.setUserActiveCardUsedTotal12Change(rent12Change);

                emailExcelDto.setUserActiveCardUsedPayTotal1Change(rent1PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal2Change(rent2PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal3Change(rent3PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal4Change(rent4PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal5Change(rent5PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal6Change(rent6PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal7Change(rent7PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal8Change(rent8PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal9Change(rent9PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal10Change(rent10PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal11Change(rent11PayChange);
                emailExcelDto.setUserActiveCardUsedPayTotal12Change(rent12PayChange);

            }
            num++;

            cootChange = coot;
            cootPayChange = cootPay;

            rent1Change = rent1;
            rent2Change = rent2;
            rent3Change = rent3;
            rent4Change = rent4;
            rent5Change = rent5;
            rent6Change = rent6;
            rent7Change = rent7;
            rent8Change = rent8;
            rent9Change = rent9;
            rent10Change = rent10;
            rent11Change = rent11;
            rent12Change = rent12;

            rent1PayChange = rentPay1;
            rent2PayChange = rentPay2;
            rent3PayChange = rentPay3;
            rent4PayChange = rentPay4;
            rent5PayChange = rentPay5;
            rent6PayChange = rentPay6;
            rent7PayChange = rentPay7;
            rent8PayChange = rentPay8;
            rent9PayChange = rentPay9;
            rent10PayChange = rentPay10;
            rent11PayChange = rentPay11;
            rent12PayChange = rentPay12;
        }
        return emailExcelDtoList;
    }

    //流失用户总数
    private List<StatUserDayDespositEmailExcelDto> listStatUserTimePackageLapsedData(Map<Object, List<StatUserDayTimepackCardListDto>> listMap, String[] TitleCard) {
        List<StatUserDayDespositEmailExcelDto> emailExcelDtoList = new ArrayList<>();
        String city = null;
        for (Object key : listMap.keySet()) {
            StatUserDayDespositEmailExcelDto emailExcelDto = new StatUserDayDespositEmailExcelDto();
            List<StatUserDayTimepackCardListDto> mapk1 = listMap.get(key);
            int cootCardRefundTotal = 0;
            for (int i = 0; i < mapk1.size(); i++) {
                StatUserDayTimepackCardListDto statUserDayTimepackCardListDto = mapk1.get(i);
                if (Objects.isNull(emailExcelDto.getCtime())) {
                    emailExcelDto.setCtime(statUserDayTimepackCardListDto.getCtime());
                }
                //今日已退款月卡总数
                int dayTimepackCardRefundTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardRefundTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardRefundTotal();

                // 深圳
                for (int a = 1; a < TitleCard.length; a++) {
                    if (TitleCard[a].length() > 3) {
                        city = TitleCard[a].substring(0, 3);
                        if (statUserDayTimepackCardListDto.getCity().equals(city)) {
                            if (a == 1) {
                                emailExcelDto.setDayTimepackCardRefundTotal1(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 2) {
                                emailExcelDto.setDayTimepackCardRefundTotal2(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 3) {
                                emailExcelDto.setDayTimepackCardRefundTotal3(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 4) {
                                emailExcelDto.setDayTimepackCardRefundTotal4(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 5) {
                                emailExcelDto.setDayTimepackCardRefundTotal5(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 6) {
                                emailExcelDto.setDayTimepackCardRefundTotal6(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 7) {
                                emailExcelDto.setDayTimepackCardRefundTotal7(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 8) {
                                emailExcelDto.setDayTimepackCardRefundTotal8(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 9) {
                                emailExcelDto.setDayTimepackCardRefundTotal9(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 10) {
                                emailExcelDto.setDayTimepackCardRefundTotal10(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 11) {
                                emailExcelDto.setDayTimepackCardRefundTotal11(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }
                            if (a == 12) {
                                emailExcelDto.setDayTimepackCardRefundTotal12(dayTimepackCardRefundTotal);
                                cootCardRefundTotal = cootCardRefundTotal + dayTimepackCardRefundTotal;
                            }

                        }
                    }
                }
                emailExcelDto.setDayTimepackCardRefundTotalAll(cootCardRefundTotal);//计算退款总数
            }
            emailExcelDtoList.add(emailExcelDto);
        }
        Collections.sort(emailExcelDtoList, new SortByAge());
        int num = 0;
        int cootRefund = 0;
        int cootRefund1 = 0, cootRefund2 = 0, cootRefund3 = 0, cootRefund4 = 0, cootRefund5 = 0, cootRefund6 = 0, cootRefund7 = 0, cootRefund8 = 0, cootRefund9 = 0, cootRefund10 = 0, cootRefund11 = 0, cootRefund12 = 0;

        int cootRefundChange = 0;
        int cootRefund1Change = 0, cootRefund2Change = 0, cootRefund3Change = 0, cootRefund4Change = 0, cootRefund5Change = 0, cootRefund6Change = 0, cootRefund7Change = 0, cootRefund8Change = 0, cootRefund9Change = 0, cootRefund10Change = 0, cootRefund11Change = 0, cootRefund12Change = 0;

        for (StatUserDayDespositEmailExcelDto emailExcelDto : emailExcelDtoList) {

            cootRefund = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotalAll()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotalAll();//退款总数

            cootRefund1 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal1()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal1();
            cootRefund2 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal2()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal2();
            cootRefund3 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal3()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal3();
            cootRefund4 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal4()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal4();
            cootRefund5 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal5()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal5();
            cootRefund6 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal6()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal6();
            cootRefund7 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal7()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal7();
            cootRefund8 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal8()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal8();
            cootRefund9 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal9()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal9();
            cootRefund10 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal10()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal10();
            cootRefund11 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal11()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal11();
            cootRefund12 = Objects.isNull(emailExcelDto.getDayTimepackCardRefundTotal12()) ? 0 : emailExcelDto.getDayTimepackCardRefundTotal12();

            if (num > 0) {

                cootRefundChange = cootRefund - cootRefundChange;

                cootRefund1Change = cootRefund1 - cootRefund1Change;
                cootRefund2Change = cootRefund2 - cootRefund2Change;
                cootRefund3Change = cootRefund3 - cootRefund3Change;
                cootRefund4Change = cootRefund4 - cootRefund4Change;
                cootRefund5Change = cootRefund5 - cootRefund5Change;
                cootRefund6Change = cootRefund6 - cootRefund6Change;
                cootRefund7Change = cootRefund7 - cootRefund7Change;
                cootRefund8Change = cootRefund8 - cootRefund8Change;
                cootRefund9Change = cootRefund9 - cootRefund9Change;
                cootRefund10Change = cootRefund10 - cootRefund10Change;
                cootRefund11Change = cootRefund11 - cootRefund11Change;
                cootRefund12Change = cootRefund12 - cootRefund12Change;

                emailExcelDto.setDayTimepackCardRefundTotalAllChange(cootRefundChange);

                emailExcelDto.setDayTimepackCardRefundTotal1Change(cootRefund1Change);
                emailExcelDto.setDayTimepackCardRefundTotal2Change(cootRefund2Change);
                emailExcelDto.setDayTimepackCardRefundTotal3Change(cootRefund3Change);
                emailExcelDto.setDayTimepackCardRefundTotal4Change(cootRefund4Change);
                emailExcelDto.setDayTimepackCardRefundTotal5Change(cootRefund5Change);
                emailExcelDto.setDayTimepackCardRefundTotal6Change(cootRefund6Change);
                emailExcelDto.setDayTimepackCardRefundTotal7Change(cootRefund7Change);
                emailExcelDto.setDayTimepackCardRefundTotal8Change(cootRefund8Change);
                emailExcelDto.setDayTimepackCardRefundTotal9Change(cootRefund9Change);
                emailExcelDto.setDayTimepackCardRefundTotal10Change(cootRefund10Change);
                emailExcelDto.setDayTimepackCardRefundTotal11Change(cootRefund11Change);
                emailExcelDto.setDayTimepackCardRefundTotal12Change(cootRefund12Change);

            }
            num++;
            cootRefundChange = cootRefund;

            cootRefund1Change = cootRefund1;
            cootRefund2Change = cootRefund2;
            cootRefund3Change = cootRefund3;
            cootRefund4Change = cootRefund4;
            cootRefund5Change = cootRefund5;
            cootRefund6Change = cootRefund6;
            cootRefund7Change = cootRefund7;
            cootRefund8Change = cootRefund8;
            cootRefund9Change = cootRefund9;
            cootRefund10Change = cootRefund10;
            cootRefund11Change = cootRefund11;
            cootRefund12Change = cootRefund12;

        }
        return emailExcelDtoList;
    }

    //明日到期总数
    private List<StatUserDayDespositEmailExcelDto> listStatUserTimePackageOverdueData(Map<Object, List<StatUserDayTimepackCardListDto>> listMap, String[] TitleCard) {
        List<StatUserDayDespositEmailExcelDto> emailExcelDtoList = new ArrayList<>();
        String city = null;
        for (Object key : listMap.keySet()) {
            StatUserDayDespositEmailExcelDto emailExcelDto = new StatUserDayDespositEmailExcelDto();
            List<StatUserDayTimepackCardListDto> mapk1 = listMap.get(key);
            int cootCardExpireTotal = 0 ,cootCardExpire2Total =0 ,cootCardExpire3Total=0;
            int cootCardExpireRenewTotal=0,cootCardExpireRenew2Total=0,cootCardExpireRenew3Total=0;
            for (int i = 0; i < mapk1.size(); i++) {
                StatUserDayTimepackCardListDto statUserDayTimepackCardListDto = mapk1.get(i);
                if (Objects.isNull(emailExcelDto.getCtime())) {
                    emailExcelDto.setCtime(statUserDayTimepackCardListDto.getCtime());
                }
                //明日到期月卡总数
                int dayTimepackCardExpireTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireTotal();
                int dayTimepackCardExpireTwoTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireTwoTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireTwoTotal();
                int dayTimepackCardExpireThreeTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireThreeTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireThreeTotal();
                //续费数
                int dayTimepackCardExpireRenewOneTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireRenewOneTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireRenewOneTotal();
                int dayTimepackCardExpireRenewTwoTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireRenewTwoTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireRenewTwoTotal();
                int dayTimepackCardExpireRenewThreeTotal = Objects.isNull(statUserDayTimepackCardListDto.getDayTimepackCardExpireRenewThreeTotal()) ? 0 : statUserDayTimepackCardListDto.getDayTimepackCardExpireRenewThreeTotal();
                //续费率
                DecimalFormat df=new DecimalFormat("0.00");
                BigDecimal dayTimepackCardExpireRenewRateTotal1 = dayTimepackCardExpireTotal == 0 ? new BigDecimal(0).setScale(2, BigDecimal.ROUND_HALF_UP) :
                        new BigDecimal(df.format((float)dayTimepackCardExpireRenewOneTotal / dayTimepackCardExpireTotal));

                BigDecimal dayTimepackCardExpireRenewRateTotal2 = dayTimepackCardExpireTwoTotal == 0 ? new BigDecimal(0).setScale(2, BigDecimal.ROUND_HALF_UP) :
                        new BigDecimal(df.format((float)dayTimepackCardExpireRenewTwoTotal / dayTimepackCardExpireTwoTotal));

                BigDecimal dayTimepackCardExpireRenewRateTotal3 = dayTimepackCardExpireThreeTotal == 0 ? new BigDecimal(0).setScale(2, BigDecimal.ROUND_HALF_UP) :
                        new BigDecimal(df.format((float)dayTimepackCardExpireRenewThreeTotal / dayTimepackCardExpireThreeTotal));

                // 深圳
                for (int a = 1; a < TitleCard.length; a++) {
                    if (TitleCard[a].length() > 3) {
                        city = TitleCard[a].substring(0, 3);
                        if (statUserDayTimepackCardListDto.getCity().equals(city)) {
                            //深圳
                            if (a == 1) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal1(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 2) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal1(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 3) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal1(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 4) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total1(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 5) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total1(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 6) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total1(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 7) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total1(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 8) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total1(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 9) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total1(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }

                            //广州
                            if (a == 10) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal2(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 11) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal2(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 12) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal2(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 13) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total2(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 14) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total2(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 15) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total2(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 16) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total2(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 17) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total2(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 18) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total2(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }

                            //东莞
                            if (a == 19) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal3(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 20) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal3(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 21) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal3(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 22) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total3(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 23) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total3(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 24) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total3(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 25) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total3(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 26) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total3(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 27) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total3(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }

                            //佛山
                            if (a == 28) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal4(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 29) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal4(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 30) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal4(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 31) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total4(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 32) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total4(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 33) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total4(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 34) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total4(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 35) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total4(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 36) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total4(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //惠州市
                            if (a == 37) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal5(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 38) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal5(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 39) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal5(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 40) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total5(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 41) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total5(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 42) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total5(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 43) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total5(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 44) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total5(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 45) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total5(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //福州市
                            if (a == 46) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal6(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 47) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal6(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 48) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal6(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 49) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total6(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 50) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total6(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 51) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total6(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 52) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total6(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 53) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total6(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 54) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total6(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //泰州市
                            if (a == 55) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal7(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 56) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal7(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 57) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal7(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 58) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total7(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 59) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total7(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 60) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total7(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 61) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total7(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 62) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total7(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 63) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total7(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //淮安市
                            if (a == 64) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal8(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 65) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal8(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 66) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal8(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 67) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total8(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 68) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total8(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 69) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total8(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 70) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total8(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 71) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total8(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 72) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total8(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //厦门市
                            if (a == 73) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal9(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 74) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal9(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 75) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal9(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 76) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total9(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 77) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total9(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 78) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total9(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 79) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total9(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 80) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total9(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 81) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total9(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }

                            //镇江市
                            if (a == 82) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal10(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 83) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal10(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 84) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal10(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 85) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total10(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 86) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total10(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 87) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total10(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 88) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total10(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 89) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total10(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 90) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total10(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //清远市
                            if (a == 91) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal11(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 92) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal11(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 93) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal11(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 94) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total11(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 95) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total11(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 96) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total11(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 97) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total11(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 98) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total11(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 99) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total11(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }


                            //韶关市
                            if (a == 100) {//1日到期数
                                emailExcelDto.setDayTimepackCardExpireTotal12(dayTimepackCardExpireTotal);
                                cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 101) {//1日续费数
                                emailExcelDto.setDayTimepackCardExpireRenewTotal12(dayTimepackCardExpireRenewOneTotal);
                                cootCardExpireRenewTotal = cootCardExpireRenewTotal + dayTimepackCardExpireRenewOneTotal;
                            }
                            if (a == 102) {//1日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRateTotal12(dayTimepackCardExpireRenewRateTotal1);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireRenewRateTotal1;
                            }
                            if (a == 103) {//2日到期数
                                emailExcelDto.setDayTimepackCardExpire2Total12(dayTimepackCardExpireTwoTotal);
                                cootCardExpire2Total = cootCardExpire2Total + dayTimepackCardExpireTwoTotal;
                            }
                            if (a == 104) {//2日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew2Total12(dayTimepackCardExpireRenewTwoTotal);
                                cootCardExpireRenew2Total = cootCardExpireRenew2Total + dayTimepackCardExpireRenewTwoTotal;
                            }
                            if (a == 105) {//2日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate2Total12(dayTimepackCardExpireRenewRateTotal2);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }
                            if (a == 106) {//3日过期数
                                emailExcelDto.setDayTimepackCardExpire3Total12(dayTimepackCardExpireThreeTotal);
                                cootCardExpire3Total = cootCardExpire3Total + dayTimepackCardExpireThreeTotal;
                            }
                            if (a == 107) {//3日续费数
                                emailExcelDto.setDayTimepackCardExpireRenew3Total12(dayTimepackCardExpireRenewThreeTotal);
                                cootCardExpireRenew3Total = cootCardExpireRenew3Total + dayTimepackCardExpireRenewThreeTotal;
                            }
                            if (a == 108) {//3日续费率
                                emailExcelDto.setDayTimepackCardExpireRenewRate3Total12(dayTimepackCardExpireRenewRateTotal3);
                                //cootCardExpireTotal = cootCardExpireTotal + dayTimepackCardExpireTotal;
                            }

                        }
                    }
                }
                emailExcelDto.setDayTimepackCardExpireTotalAll(cootCardExpireTotal);//计算1日到期总数
                emailExcelDto.setDayTimepackCardExpireTotalAll2(cootCardExpire2Total);//计算2日到期总数
                emailExcelDto.setDayTimepackCardExpireTotalAll3(cootCardExpire3Total);//计算3日到期总数

                emailExcelDto.setDayTimepackCardExpireRenewTotalAll(cootCardExpireRenewTotal);//计算1日续费总数
                emailExcelDto.setDayTimepackCardExpireRenewTotalAll2(cootCardExpireRenew2Total);//计算2日续费总数
                emailExcelDto.setDayTimepackCardExpireRenewTotalAll3(cootCardExpireRenew3Total);//计算3日续费总数
            }
            emailExcelDtoList.add(emailExcelDto);
        }
        Collections.sort(emailExcelDtoList, new SortByAge());
        int num = 0;

        int cootExpireAll = 0,cootExpireAll2 = 0,cootExpireAll3 = 0;
        int cootExpireRenewAll = 0,cootExpireRenewAll2 = 0,cootExpireRenewAll3 = 0;

        int cootExpire1 = 0, cootExpire2 = 0, cootExpire3 = 0, cootExpire4 = 0, cootExpire5 = 0, cootExpire6 = 0, cootExpire7 = 0, cootExpire8 = 0, cootExpire9 = 0, cootExpire10 = 0, cootExpire11 = 0, cootExpire12 = 0;//1日内过期
        int cootExpire21 = 0, cootExpire22 = 0, cootExpire23 = 0, cootExpire24 = 0, cootExpire25 = 0, cootExpire26 = 0, cootExpire27 = 0, cootExpire28 = 0, cootExpire29 = 0, cootExpire210 = 0, cootExpire211 = 0, cootExpire212 = 0;//2日内过期
        int cootExpire31 = 0, cootExpire32 = 0, cootExpire33 = 0, cootExpire34 = 0, cootExpire35 = 0, cootExpire36 = 0, cootExpire37 = 0, cootExpire38 = 0, cootExpire39 = 0, cootExpire310 = 0, cootExpire311 = 0, cootExpire312 = 0;//3日内过期

        int cootExpireRenew1 = 0, cootExpireRenew2 = 0, cootExpireRenew3 = 0, cootExpireRenew4 = 0, cootExpireRenew5 = 0, cootExpireRenew6 = 0, cootExpireRenew7 = 0, cootExpireRenew8 = 0, cootExpireRenew9 = 0, cootExpireRenew10 = 0, cootExpireRenew11 = 0, cootExpireRenew12 = 0;//1日内续费
        int cootExpireRenew21 = 0, cootExpireRenew22 = 0, cootExpireRenew23 = 0, cootExpireRenew24 = 0, cootExpireRenew25 = 0, cootExpireRenew26 = 0, cootExpireRenew27 = 0, cootExpireRenew28 = 0, cootExpireRenew29 = 0, cootExpireRenew210 = 0, cootExpireRenew211 = 0, cootExpireRenew212 = 0;//2日内续费
        int cootExpireRenew31 = 0, cootExpireRenew32 = 0, cootExpireRenew33 = 0, cootExpireRenew34 = 0, cootExpireRenew35 = 0, cootExpireRenew36 = 0, cootExpireRenew37 = 0, cootExpireRenew38 = 0, cootExpireRenew39 = 0, cootExpireRenew310 = 0, cootExpireRenew311 = 0, cootExpireRenew312 = 0;//3日内续费

        int cootExpireChangeAll = 0,cootExpireChangeAll2 = 0,cootExpireChangeAll3  = 0;
        int cootExpireChangeRenewAll = 0,cootExpireChangeRenewAll2 = 0,cootExpireChangeRenewAll3  = 0;

        int cootExpire1Change = 0, cootExpire2Change = 0, cootExpire3Change = 0, cootExpire4Change = 0, cootExpire5Change = 0, cootExpire6Change = 0, cootExpire7Change = 0, cootExpire8Change = 0, cootExpire9Change = 0, cootExpire10Change = 0, cootExpire11Change = 0, cootExpire12Change = 0;//1日到期变化数
        int cootExpire1Change2 = 0, cootExpire2Change2 = 0, cootExpire3Change2 = 0, cootExpire4Change2 = 0, cootExpire5Change2 = 0, cootExpire6Change2 = 0, cootExpire7Change2 = 0, cootExpire8Change2 = 0, cootExpire9Change2 = 0, cootExpire10Change2 = 0, cootExpire11Change2 = 0, cootExpire12Change2 = 0;//2日到期变化数
        int cootExpire1Change3 = 0, cootExpire2Change3 = 0, cootExpire3Change3 = 0, cootExpire4Change3 = 0, cootExpire5Change3 = 0, cootExpire6Change3 = 0, cootExpire7Change3 = 0, cootExpire8Change3 = 0, cootExpire9Change3 = 0, cootExpire10Change3 = 0, cootExpire11Change3 = 0, cootExpire12Change3 = 0;//3日到期变化数

        int cootExpireRenew1Change = 0, cootExpireRenew2Change = 0, cootExpireRenew3Change = 0, cootExpireRenew4Change = 0, cootExpireRenew5Change = 0, cootExpireRenew6Change = 0, cootExpireRenew7Change = 0, cootExpireRenew8Change = 0, cootExpireRenew9Change = 0, cootExpireRenew10Change = 0, cootExpireRenew11Change = 0, cootExpireRenew12Change = 0;//1日续费变化数
        int cootExpireRenew1Change2 = 0, cootExpireRenew2Change2 = 0, cootExpireRenew3Change2 = 0, cootExpireRenew4Change2 = 0, cootExpireRenew5Change2 = 0, cootExpireRenew6Change2 = 0, cootExpireRenew7Change2 = 0, cootExpireRenew8Change2 = 0, cootExpireRenew9Change2 = 0, cootExpireRenew10Change2 = 0, cootExpireRenew11Change2 = 0, cootExpireRenew12Change2 = 0;//2日续费变化数
        int cootExpireRenew1Change3 = 0, cootExpireRenew2Change3 = 0, cootExpireRenew3Change3 = 0, cootExpireRenew4Change3 = 0, cootExpireRenew5Change3 = 0, cootExpireRenew6Change3 = 0, cootExpireRenew7Change3 = 0, cootExpireRenew8Change3 = 0, cootExpireRenew9Change3 = 0, cootExpireRenew10Change3 = 0, cootExpireRenew11Change3 = 0, cootExpireRenew12Change3 = 0;//3日续费变化数

        for (StatUserDayDespositEmailExcelDto emailExcelDto : emailExcelDtoList) {

            cootExpireAll = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotalAll()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotalAll();//总1日内到期
            cootExpireAll2 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotalAll2()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotalAll2();//总2日内到期
            cootExpireAll3 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotalAll3()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotalAll3();//总3日内到期

            cootExpireRenewAll = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotalRenewAllChange()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotalRenewAllChange();//总1日内续费
            cootExpireRenewAll2 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotalRenewAllChange2()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotalRenewAllChange2();//总2日内续费
            cootExpireRenewAll3 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotalRenewAllChange3()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotalRenewAllChange3();//总3日内续费

            //1日内过期
            cootExpire1 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal1()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal1();
            cootExpire2 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal2()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal2();
            cootExpire3 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal3()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal3();
            cootExpire4 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal4()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal4();
            cootExpire5 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal5()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal5();
            cootExpire6 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal6()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal6();
            cootExpire7 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal7()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal7();
            cootExpire8 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal8()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal8();
            cootExpire9 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal9()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal9();
            cootExpire10 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal10()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal10();
            cootExpire11 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal11()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal11();
            cootExpire12 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireTotal12()) ? 0 : emailExcelDto.getDayTimepackCardExpireTotal12();

            //2日内过期数
            cootExpire21 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total1()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total1();
            cootExpire22 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total2()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total2();
            cootExpire23 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total3()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total3();
            cootExpire24 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total4()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total4();
            cootExpire25 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total5()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total5();
            cootExpire26 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total6()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total6();
            cootExpire27 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total7()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total7();
            cootExpire28 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total8()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total8();
            cootExpire29 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total9()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total9();
            cootExpire210 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total10()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total10();
            cootExpire211 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total11()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total11();
            cootExpire212 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire2Total12()) ? 0 : emailExcelDto.getDayTimepackCardExpire2Total12();

            //3日内过期数
            cootExpire31 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total1()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total1();
            cootExpire32 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total2()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total2();
            cootExpire33 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total3()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total3();
            cootExpire34 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total4()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total4();
            cootExpire35 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total5()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total5();
            cootExpire36 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total6()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total6();
            cootExpire37 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total7()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total7();
            cootExpire38 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total8()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total8();
            cootExpire39 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total9()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total9();
            cootExpire310 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total10()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total10();
            cootExpire311 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total11()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total11();
            cootExpire312 = Objects.isNull(emailExcelDto.getDayTimepackCardExpire3Total12()) ? 0 : emailExcelDto.getDayTimepackCardExpire3Total12();


            //1日内续费数
            cootExpireRenew1 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal1()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal1();
            cootExpireRenew2 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal2()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal2();
            cootExpireRenew3 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal3()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal3();
            cootExpireRenew4 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal4()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal4();
            cootExpireRenew5 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal5()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal5();
            cootExpireRenew6 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal6()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal6();
            cootExpireRenew7 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal7()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal7();
            cootExpireRenew8 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal8()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal8();
            cootExpireRenew9 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal9()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal9();
            cootExpireRenew10 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal10()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal10();
            cootExpireRenew11 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal11()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal11();
            cootExpireRenew12 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenewTotal12()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenewTotal12();

            //2日内续费数
            cootExpireRenew21 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total1()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total1();
            cootExpireRenew22 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total2()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total2();
            cootExpireRenew23 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total3()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total3();
            cootExpireRenew24 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total4()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total4();
            cootExpireRenew25 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total5()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total5();
            cootExpireRenew26 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total6()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total6();
            cootExpireRenew27 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total7()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total7();
            cootExpireRenew28 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total8()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total8();
            cootExpireRenew29 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total9()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total9();
            cootExpireRenew210 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total10()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total10();
            cootExpireRenew211 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total11()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total11();
            cootExpireRenew212 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew2Total12()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew2Total12();

            //3日内续费数
            cootExpireRenew31 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total1()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total1();
            cootExpireRenew32 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total2()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total2();
            cootExpireRenew33 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total3()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total3();
            cootExpireRenew34 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total4()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total4();
            cootExpireRenew35 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total5()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total5();
            cootExpireRenew36 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total6()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total6();
            cootExpireRenew37 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total7()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total7();
            cootExpireRenew38 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total8()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total8();
            cootExpireRenew39 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total9()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total9();
            cootExpireRenew310 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total10()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total10();
            cootExpireRenew311 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total11()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total11();
            cootExpireRenew312 = Objects.isNull(emailExcelDto.getDayTimepackCardExpireRenew3Total12()) ? 0 : emailExcelDto.getDayTimepackCardExpireRenew3Total12();

            if (num > 0) {
                //总到期变化
                cootExpireChangeAll = cootExpireAll - cootExpireChangeAll;
                cootExpireChangeAll2 = cootExpireAll2 - cootExpireChangeAll2;
                cootExpireChangeAll3 = cootExpireAll3 - cootExpireChangeAll3;
                //总续费变化
                cootExpireChangeRenewAll = cootExpireRenewAll - cootExpireChangeRenewAll;
                cootExpireChangeRenewAll2 = cootExpireRenewAll2 - cootExpireChangeRenewAll2;
                cootExpireChangeRenewAll3 = cootExpireRenewAll3 - cootExpireChangeRenewAll3;

                //1日内到期变化
                cootExpire1Change = cootExpire1 - cootExpire1Change;
                cootExpire2Change = cootExpire2 - cootExpire2Change;
                cootExpire3Change = cootExpire3 - cootExpire3Change;
                cootExpire4Change = cootExpire4 - cootExpire4Change;
                cootExpire5Change = cootExpire5 - cootExpire5Change;
                cootExpire6Change = cootExpire6 - cootExpire6Change;
                cootExpire7Change = cootExpire7 - cootExpire7Change;
                cootExpire8Change = cootExpire8 - cootExpire8Change;
                cootExpire9Change = cootExpire9 - cootExpire9Change;
                cootExpire10Change = cootExpire10 - cootExpire10Change;
                cootExpire11Change = cootExpire11 - cootExpire11Change;
                cootExpire12Change = cootExpire12 - cootExpire12Change;

                //2日内到期变化
                cootExpire1Change2 = cootExpire21 - cootExpire1Change2;
                cootExpire2Change2 = cootExpire22 - cootExpire2Change2;
                cootExpire3Change2 = cootExpire23 - cootExpire3Change2;
                cootExpire4Change2 = cootExpire24 - cootExpire4Change2;
                cootExpire5Change2 = cootExpire25 - cootExpire5Change2;
                cootExpire6Change2 = cootExpire26 - cootExpire6Change2;
                cootExpire7Change2 = cootExpire27 - cootExpire7Change2;
                cootExpire8Change2 = cootExpire28 - cootExpire8Change2;
                cootExpire9Change2 = cootExpire29 - cootExpire9Change2;
                cootExpire10Change2 = cootExpire210 - cootExpire10Change2;
                cootExpire11Change2 = cootExpire211 - cootExpire11Change2;
                cootExpire12Change2 = cootExpire212 - cootExpire12Change2;

                //3日内到期变化
                cootExpire1Change3 = cootExpire31 - cootExpire1Change3;
                cootExpire2Change3 = cootExpire32 - cootExpire2Change3;
                cootExpire3Change3 = cootExpire33 - cootExpire3Change3;
                cootExpire4Change3 = cootExpire34 - cootExpire4Change3;
                cootExpire5Change3 = cootExpire35 - cootExpire5Change3;
                cootExpire6Change3 = cootExpire36 - cootExpire6Change3;
                cootExpire7Change3 = cootExpire37 - cootExpire7Change3;
                cootExpire8Change3 = cootExpire38 - cootExpire8Change3;
                cootExpire9Change3 = cootExpire39 - cootExpire9Change3;
                cootExpire10Change3 = cootExpire310 - cootExpire10Change3;
                cootExpire11Change3 = cootExpire311 - cootExpire11Change3;
                cootExpire12Change3 = cootExpire312 - cootExpire12Change3;

                //1日内续费变化
                cootExpireRenew1Change = cootExpireRenew1 - cootExpireRenew1Change;
                cootExpireRenew2Change = cootExpireRenew2 - cootExpireRenew2Change;
                cootExpireRenew3Change = cootExpireRenew3 - cootExpireRenew3Change;
                cootExpireRenew4Change = cootExpireRenew4 - cootExpireRenew4Change;
                cootExpireRenew5Change = cootExpireRenew5 - cootExpireRenew5Change;
                cootExpireRenew6Change = cootExpireRenew6 - cootExpireRenew6Change;
                cootExpireRenew7Change = cootExpireRenew7 - cootExpireRenew7Change;
                cootExpireRenew8Change = cootExpireRenew8 - cootExpireRenew8Change;
                cootExpireRenew9Change = cootExpireRenew9 - cootExpireRenew9Change;
                cootExpireRenew10Change = cootExpireRenew10 - cootExpireRenew10Change;
                cootExpireRenew11Change = cootExpireRenew11 - cootExpireRenew11Change;
                cootExpireRenew12Change = cootExpireRenew12 - cootExpireRenew12Change;

                //2日内续费变化
                cootExpireRenew1Change2 = cootExpireRenew21 - cootExpireRenew1Change2;
                cootExpireRenew2Change2 = cootExpireRenew22 - cootExpireRenew2Change2;
                cootExpireRenew3Change2 = cootExpireRenew23 - cootExpireRenew3Change2;
                cootExpireRenew4Change2 = cootExpireRenew24 - cootExpireRenew4Change2;
                cootExpireRenew5Change2 = cootExpireRenew25 - cootExpireRenew5Change2;
                cootExpireRenew6Change2 = cootExpireRenew26 - cootExpireRenew6Change2;
                cootExpireRenew7Change2 = cootExpireRenew27 - cootExpireRenew7Change2;
                cootExpireRenew8Change2 = cootExpireRenew28 - cootExpireRenew8Change2;
                cootExpireRenew9Change2 = cootExpireRenew29 - cootExpireRenew9Change2;
                cootExpireRenew10Change2 = cootExpireRenew210 - cootExpireRenew10Change2;
                cootExpireRenew11Change2 = cootExpireRenew211 - cootExpireRenew11Change2;
                cootExpireRenew12Change2 = cootExpireRenew212 - cootExpireRenew12Change2;

                //3日内续费变化
                cootExpireRenew1Change3 = cootExpireRenew31 - cootExpireRenew1Change3;
                cootExpireRenew2Change3 = cootExpireRenew32 - cootExpireRenew2Change3;
                cootExpireRenew3Change3 = cootExpireRenew33 - cootExpireRenew3Change3;
                cootExpireRenew4Change3 = cootExpireRenew34 - cootExpireRenew4Change3;
                cootExpireRenew5Change3 = cootExpireRenew35 - cootExpireRenew5Change3;
                cootExpireRenew6Change3 = cootExpireRenew36 - cootExpireRenew6Change3;
                cootExpireRenew7Change3 = cootExpireRenew37 - cootExpireRenew7Change3;
                cootExpireRenew8Change3 = cootExpireRenew38 - cootExpireRenew8Change3;
                cootExpireRenew9Change3 = cootExpireRenew39 - cootExpireRenew9Change3;
                cootExpireRenew10Change3 = cootExpireRenew310 - cootExpireRenew10Change3;
                cootExpireRenew11Change3 = cootExpireRenew311 - cootExpireRenew11Change3;
                cootExpireRenew12Change3 = cootExpireRenew312 - cootExpireRenew12Change3;


                //总到期
                emailExcelDto.setDayTimepackCardExpireTotalAllChange(cootExpireChangeAll);
                emailExcelDto.setDayTimepackCardExpireTotalAllChange2(cootExpireChangeAll2);
                emailExcelDto.setDayTimepackCardExpireTotalAllChange3(cootExpireChangeAll3);
                //总续费
                emailExcelDto.setDayTimepackCardExpireTotalRenewAllChange(cootExpireChangeRenewAll);
                emailExcelDto.setDayTimepackCardExpireTotalRenewAllChange2(cootExpireChangeRenewAll2);
                emailExcelDto.setDayTimepackCardExpireTotalRenewAllChange3(cootExpireChangeRenewAll3);

                //到期变化
                //深圳
                emailExcelDto.setDayTimepackCardExpireTotal1Change1(cootExpire1Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change1(cootExpire1Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change1(cootExpire1Change3);//3日到期变化
                //广州
                emailExcelDto.setDayTimepackCardExpireTotal1Change2(cootExpire2Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change2(cootExpire2Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change2(cootExpire2Change3);//3日到期变化
                //东莞
                emailExcelDto.setDayTimepackCardExpireTotal1Change3(cootExpire3Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change3(cootExpire3Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change3(cootExpire3Change3);//3日到期变化
                //佛山
                emailExcelDto.setDayTimepackCardExpireTotal1Change4(cootExpire4Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change4(cootExpire4Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change4(cootExpire4Change3);//3日到期变化
                //惠州
                emailExcelDto.setDayTimepackCardExpireTotal1Change5(cootExpire5Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change5(cootExpire5Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change5(cootExpire5Change3);//3日到期变化
                //福州
                emailExcelDto.setDayTimepackCardExpireTotal1Change6(cootExpire6Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change6(cootExpire6Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change6(cootExpire6Change3);//3日到期变化
                //泰州
                emailExcelDto.setDayTimepackCardExpireTotal1Change7(cootExpire7Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change7(cootExpire7Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change7(cootExpire7Change3);//3日到期变化
                //淮安
                emailExcelDto.setDayTimepackCardExpireTotal1Change8(cootExpire8Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change8(cootExpire8Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change8(cootExpire8Change3);//3日到期变化
                //厦门
                emailExcelDto.setDayTimepackCardExpireTotal1Change9(cootExpire9Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change9(cootExpire9Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change9(cootExpire9Change3);//3日到期变化
                //镇江
                emailExcelDto.setDayTimepackCardExpireTotal1Change10(cootExpire10Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change10(cootExpire10Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change10(cootExpire10Change3);//3日到期变化
                //清远
                emailExcelDto.setDayTimepackCardExpireTotal1Change11(cootExpire11Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change11(cootExpire11Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change11(cootExpire11Change3);//3日到期变化
                //韶关
                emailExcelDto.setDayTimepackCardExpireTotal1Change12(cootExpire12Change);//1日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal2Change12(cootExpire12Change2);//2日到期变化
                emailExcelDto.setDayTimepackCardExpireTotal3Change12(cootExpire12Change3);//3日到期变化

                //到期续费变化
                //深圳
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change1(cootExpireRenew1Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change1(cootExpireRenew1Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change1(cootExpireRenew1Change3);//3日到期续费变化
                //广州
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change2(cootExpireRenew2Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change2(cootExpireRenew2Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change2(cootExpireRenew2Change3);//3日到期续费变化
                //东莞
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change3(cootExpireRenew3Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change3(cootExpireRenew3Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change3(cootExpireRenew3Change3);//3日到期续费变化
                //佛山
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change4(cootExpireRenew4Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change4(cootExpireRenew4Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change4(cootExpireRenew4Change3);//3日到期续费变化
                //惠州
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change5(cootExpireRenew5Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change5(cootExpireRenew5Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change5(cootExpireRenew5Change3);//3日到期续费变化
                //福州
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change6(cootExpireRenew6Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change6(cootExpireRenew6Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change6(cootExpireRenew6Change3);//3日到期续费变化
                //泰州
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change7(cootExpireRenew7Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change7(cootExpireRenew7Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change7(cootExpireRenew7Change3);//3日到期续费变化
                //淮安
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change8(cootExpireRenew8Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change8(cootExpireRenew8Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change8(cootExpireRenew8Change3);//3日到期续费变化
                //厦门
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change9(cootExpireRenew9Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change9(cootExpireRenew9Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change9(cootExpireRenew9Change3);//3日到期续费变化
                //镇江
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change10(cootExpireRenew10Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change10(cootExpireRenew10Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change10(cootExpireRenew10Change3);//3日到期续费变化
                //清远
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change11(cootExpireRenew11Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change11(cootExpireRenew11Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change11(cootExpireRenew11Change3);//3日到期续费变化
                //韶关
                emailExcelDto.setDayTimepackCardExpireRenewTotal1Change12(cootExpireRenew12Change);//1日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal2Change12(cootExpireRenew12Change2);//2日到期续费变化
                emailExcelDto.setDayTimepackCardExpireRenewTotal3Change12(cootExpireRenew12Change3);//3日到期续费变化

            }
            num++;

            cootExpireChangeAll = cootExpireAll;  //总1日内到期总变化数
            cootExpireChangeAll2 = cootExpireAll2;//总2日内到期总变化数
            cootExpireChangeAll3 = cootExpireAll3;//总3日内到期总变化数

            cootExpireChangeRenewAll = cootExpireRenewAll;  //总1日内到期续费总变化数
            cootExpireChangeRenewAll2 = cootExpireRenewAll2;//总2日内到期续费总变化数
            cootExpireChangeRenewAll3 = cootExpireRenewAll3;//总3日内到期续费总变化数

            //1日内到期变化
            cootExpire1Change = cootExpire1;
            cootExpire2Change = cootExpire2;
            cootExpire3Change = cootExpire3;
            cootExpire4Change = cootExpire4;
            cootExpire5Change = cootExpire5;
            cootExpire6Change = cootExpire6;
            cootExpire7Change = cootExpire7;
            cootExpire8Change = cootExpire8;
            cootExpire9Change = cootExpire9;
            cootExpire10Change = cootExpire10;
            cootExpire11Change = cootExpire11;
            cootExpire12Change = cootExpire12;

            //2日内到期变化
            cootExpire1Change2 = cootExpire21;
            cootExpire2Change2 = cootExpire22;
            cootExpire3Change2 = cootExpire23;
            cootExpire4Change2 = cootExpire24;
            cootExpire5Change2 = cootExpire25;
            cootExpire6Change2 = cootExpire26;
            cootExpire7Change2 = cootExpire27;
            cootExpire8Change2 = cootExpire28;
            cootExpire9Change2 = cootExpire29;
            cootExpire10Change2 = cootExpire210;
            cootExpire11Change2 = cootExpire211;
            cootExpire12Change2 = cootExpire212;

            //3日内到期变化
            cootExpire1Change3 = cootExpire31;
            cootExpire2Change3 = cootExpire32;
            cootExpire3Change3 = cootExpire33;
            cootExpire4Change3 = cootExpire34;
            cootExpire5Change3 = cootExpire35;
            cootExpire6Change3 = cootExpire36;
            cootExpire7Change3 = cootExpire37;
            cootExpire8Change3 = cootExpire38;
            cootExpire9Change3 = cootExpire39;
            cootExpire10Change3 = cootExpire310;
            cootExpire11Change3 = cootExpire311;
            cootExpire12Change3 = cootExpire312;

            //1日内续费变化
            cootExpireRenew1Change = cootExpireRenew1;
            cootExpireRenew2Change = cootExpireRenew2;
            cootExpireRenew3Change = cootExpireRenew3;
            cootExpireRenew4Change = cootExpireRenew4;
            cootExpireRenew5Change = cootExpireRenew5;
            cootExpireRenew6Change = cootExpireRenew6;
            cootExpireRenew7Change = cootExpireRenew7;
            cootExpireRenew8Change = cootExpireRenew8;
            cootExpireRenew9Change = cootExpireRenew9;
            cootExpireRenew10Change = cootExpireRenew10;
            cootExpireRenew11Change = cootExpireRenew11;
            cootExpireRenew12Change = cootExpireRenew12;

            //2日内续费变化
            cootExpireRenew1Change2 = cootExpireRenew21;
            cootExpireRenew2Change2 = cootExpireRenew22;
            cootExpireRenew3Change2 = cootExpireRenew23;
            cootExpireRenew4Change2 = cootExpireRenew24;
            cootExpireRenew5Change2 = cootExpireRenew25;
            cootExpireRenew6Change2 = cootExpireRenew26;
            cootExpireRenew7Change2 = cootExpireRenew27;
            cootExpireRenew8Change2 = cootExpireRenew28;
            cootExpireRenew9Change2 = cootExpireRenew29;
            cootExpireRenew10Change2 = cootExpireRenew210;
            cootExpireRenew11Change2 = cootExpireRenew211;
            cootExpireRenew12Change2 = cootExpireRenew212;

            //3日内续费变化
            cootExpireRenew1Change3 = cootExpireRenew31;
            cootExpireRenew2Change3 = cootExpireRenew32;
            cootExpireRenew3Change3 = cootExpireRenew33;
            cootExpireRenew4Change3 = cootExpireRenew34;
            cootExpireRenew5Change3 = cootExpireRenew35;
            cootExpireRenew6Change3 = cootExpireRenew36;
            cootExpireRenew7Change3 = cootExpireRenew37;
            cootExpireRenew8Change3 = cootExpireRenew38;
            cootExpireRenew9Change3 = cootExpireRenew39;
            cootExpireRenew10Change3 = cootExpireRenew310;
            cootExpireRenew11Change3 = cootExpireRenew311;
            cootExpireRenew12Change3 = cootExpireRenew312;
        }
        return emailExcelDtoList;
    }
    class SortByAge implements Comparator {
        @Override
        public int compare(Object o1, Object o2) {
            StatUserDayDespositEmailExcelDto s1 = (StatUserDayDespositEmailExcelDto) o1;
            StatUserDayDespositEmailExcelDto s2 = (StatUserDayDespositEmailExcelDto) o2;

            if (s1.getCtime().getTime() > s2.getCtime().getTime()) {

                return 1;
            }
            return -1;
        }
    }

    //押金月卡统计表
    private Map<Object, List<StatUserDayDespositListDto>> getCityList(Pageable pageable, StatUserDayDespositQueryDto queryDto, Map<Object, List<StatUserDayDespositListDto>> listMap) {
        List<StatUserDayDespositListDto> list4 = statUserDayDepositDao.getStatUserDayDespositListToCity(pageable, queryDto);
        log.warn("{} 市：{},{}", queryDto.getCity(), list4.size(), JSONObject.toJSONString((queryDto)));
        //开始时间
        Date date = new Date();
        String time = sdf.format(date);
        for (StatUserDayDespositListDto dto : list4) {
            time = sdf.format(dto.getCtime());
            List<StatUserDayDespositListDto> listDtoList = listMap.get(time);
            if (!Objects.nonNull(listDtoList)) {
                listDtoList = new ArrayList<>();
            }
            listDtoList.add(dto);
            listMap.put(time, listDtoList);
        }
        return listMap;
    }

    //月卡新规则统计表
    private Map<Object, List<StatUserDayTimepackCardListDto>> getCardCityList(Pageable pageable, StatUserDayDespositQueryDto queryDto, Map<Object, List<StatUserDayTimepackCardListDto>> listMap) {
        List<StatUserDayTimepackCardListDto> list4 = statUserDayTimepackCardDao.getStatUserDayTimepackCardListToCity(pageable, queryDto);
        log.warn("{} 市：{},{}", queryDto.getCity(), list4.size(), JSONObject.toJSONString((queryDto)));
        //开始时间
        Date date = new Date();
        String time = sdf.format(date);
        for (StatUserDayTimepackCardListDto dto : list4) {
            time = sdf.format(dto.getCtime());
            List<StatUserDayTimepackCardListDto> listDtoList = listMap.get(time);
            if (!Objects.nonNull(listDtoList)) {
                listDtoList = new ArrayList<>();
            }
            listDtoList.add(dto);
            listMap.put(time, listDtoList);
        }
        return listMap;
    }
    private <T> Pageable<T> getPageable() {
        Pageable<T> pageable = new Pageable<>();
        pageable.setSize(getDefaultExportSize());
        return pageable;
    }

    private void export(String filename, ExportHelper<?, ?> helper, List<?> map, OutputStream os) {

        try {
            JxlExcelUtils.listToExcel(map, helper.getTitles(), helper.getProperties(), filename, os);

        } catch (ExcelException e) {
            log.error(e.getMessage());
        }
    }

    private int getDefaultExportSize() {
        return SysConfigUtils.get(CommonSystemConfig.class).getDefaultExportSize();
    }

    /**
     * 判断文件夹是否存在，如果不存在则新建
     *
     * @param dirPath 文件夹路径
     */
    private static void isChartPathExist(String dirPath) {
        File file = new File(dirPath);
        if (!file.exists()) {
            file.mkdirs();
        }
    }
}