package com.gizwits.lease.meituan.service;

import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrderLog;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
public interface MeituanRefundChargeOrderService {
    /**
     * 插入线下退款日志
     * @param log
     * @return
     */
    boolean insertOfflineRefundDatalog(MeituanRefundChargeOrderLog log);

    /**
     * 定时任务 自动审核并提交退款
     */
    void automaticAuditRefundOrder();

    /**
     * 定时任务 订单退款处理结果，查询昨日提交订单退款结果，并更正订单状态
     */
    void automaticQueryRefundOrderResult();

    /**
     * 定时任务 历史订单退款处理结果，查询 历史提交订单退款结果，并更正订单状态
     */
    void automaticQueryRefundOrderToCtimeResult();
}
