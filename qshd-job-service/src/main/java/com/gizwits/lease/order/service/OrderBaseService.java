package com.gizwits.lease.order.service;

import com.gizwits.lease.order.entity.OrderBatteryBase;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
public interface OrderBaseService{

	List<OrderBatteryBase> getDeviceBatteryList(Integer orderStatus);

	/**
	 * 获得所有进行中的订单
	 * @return
	 */
	void handOrderBase() throws IOException;

	/**
	 * 逾期10点发短信
	 */
	void tenHandOrderBase();

	/**
	 * 逾期13点发短信
	 */
	void fifteenHandOrderBase();

	/**
	 * 逾期11点发短信
	 */
	void elevenHandOrderBase();

	/**
	 * BD小程序账号暂存电池资产日报
	 */
	void dBBatteryPush();

}
