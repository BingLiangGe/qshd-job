package com.gizwits.lease.packages.service;

import com.gizwits.lease.packages.entity.TimePackageOrder;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 包时套餐订单 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
public interface TimePackageOrderService{
	/**
	 * 根据月卡订单号查询月卡
	 * @param orderNo
	 * @return
	 */
	TimePackageOrder getTimePackageOrder(String orderNo);

	/**
	 * 解冻月卡发送短信
	 * @param mobileNum
	 */
	void sendThawTimePackage(String mobileNum,String userName,Date blockedValidTime);



	/**
	 * 获取所有未激活的月卡
	 *
	 */
	List<TimePackageOrder> getAllInActivatedTimePackageOrder();

	/**
	 * 激活、冻结月卡
	 * @param userId
	 * @param province
	 * @param city
	 * @return
	 */
	TimePackageOrder getTimePackageOrder(Integer userId, String province, String city);

}
