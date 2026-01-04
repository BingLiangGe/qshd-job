package com.gizwits.lease.trade.service;

import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;

/**
 * Created by zhl on 2017/6/30.
 */
public interface TradeWeixinService {

    /**
     * 线下退款 企业付款到银行卡API
     * @param meituanRefundChargeOrder
     * @return
     */
    MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder);

    /**
     * 查询企业付款到银行卡到账结果
     * @param meituanRefundChargeOrder
     */
    MeituanRefundChargeOrder queryOfflineRefundOrderResult(MeituanRefundChargeOrder meituanRefundChargeOrder);
}
