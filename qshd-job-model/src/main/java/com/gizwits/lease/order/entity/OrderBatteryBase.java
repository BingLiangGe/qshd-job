package com.gizwits.lease.order.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;
@Data
@TableName("order_base")
public class OrderBatteryBase extends Model<OrderBatteryBase> {

	private static final long serialVersionUID = 1L;

	@TableId("order_no")
	private String orderNo;
	@TableId("battery_sno")
	private String batterySno;
	@TableId("battery_bar_code")
	private String batteryBarCode;

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

}
