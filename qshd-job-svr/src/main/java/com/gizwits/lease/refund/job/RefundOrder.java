package com.gizwits.lease.refund.job;

import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : refund
 * @date :     2020/4/16 10:32
 * @description : 定时任务轮询退款
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
@Component
@RestController
public class RefundOrder {
    Logger log = LoggerFactory.getLogger(RefundOrder.class);

    @Autowired
    private MeituanRefundChargeOrderService meituanRefundChargeOrderService;

    /**
     * 定时轮询待审核的订单，自动审批并提交接口
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 */1 * * * ?")
    public void applyRefundOrder() {
        String logPrefix = "###applyRefundOrder 定时轮询待审核的订单，自动审批并提交接口";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();
        try {
            meituanRefundChargeOrderService.automaticAuditRefundOrder();
        } catch (Exception e) {
            log.error("定时轮询待审核的订单执行异常");
            log.error("{}", e);
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

    /**
     * 定时轮询订单退款处理结果，查询昨日提交订单退款结果，并更正订单状态
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "23 */1 * * * ?")
    public void queryRefundOrderResult() {
        String logPrefix = "###queryRefundOrderResult 定时轮询订单退款处理结果，查询昨日提交订单退款结果，并更正订单状态";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();
        try {
            meituanRefundChargeOrderService.automaticQueryRefundOrderResult();
        } catch (Exception e) {
            log.error("定时轮询订单退款处理结果执行异常");
            log.error("{}", e);
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

    /**
     * 定时轮询 历史订单退款处理结果，查询 历史未处理的提交订单退款结果，并更正订单状态
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "33 */2 * * * ?")
    public void queryRefundOrderToCtimeResult() {
        String logPrefix = "###queryRefundOrderToCtimeResult 定时轮询 历史订单退款处理结果，查询 历史未处理的提交订单退款结果，并更正订单状态";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();
        try {
            meituanRefundChargeOrderService.automaticQueryRefundOrderToCtimeResult();
        } catch (Exception e) {
            log.error("定时轮询历史订单退款处理结果执行异常");
            log.error("{}", e);
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }
}
