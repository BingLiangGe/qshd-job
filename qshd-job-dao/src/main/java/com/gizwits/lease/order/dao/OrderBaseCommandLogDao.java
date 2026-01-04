package com.gizwits.lease.order.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.order.entity.OrderBaseCommandLog;

import java.util.List;

/**
 * <p>
 * 订单表command，用户操作日志 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-05-05
 */
public interface OrderBaseCommandLogDao extends MyBaseMapper<OrderBaseCommandLog> {

    /**
     * 查询\过滤操作日志
     * @return
     */
    List<OrderBaseCommandLog> getOrderBaseCommand(String orderNo);

}