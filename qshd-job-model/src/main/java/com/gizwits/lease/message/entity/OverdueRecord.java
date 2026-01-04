package com.gizwits.lease.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 2020-07-24 逾期记录
 * </p>
 *
 * @author zhousy
 * @since 2020-07-24
 */
@TableName("overdue_record")
public class OverdueRecord {

    private static final long serialVersionUID = 1L;

    /**
     * 公共消息ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 修改时间
     */
	private Date utime;
    /**
     * 订单号
     */
	@TableField("order_no")
	private String orderNo;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 月卡到期时间
     */
	@TableField("valid_time")
	private Date validTime;
    /**
     * 是否逾期 0 逾期； 1 未逾期（已买卡/已归还电池）
     */
	@TableField("revert_type")
	private Integer revertType;
    /**
     * 10点是否发送短信 0  未发送；1 已发送(逾期24小时之内)
     */
	@TableField("send_at_ten")
	private Integer sendAtTen;
    /**
     * 11点是否发送短信 0  未发送；1 已发送（24小时至48小时 ）
     */
	@TableField("send_at_fifteen")
	private Integer sendAtFifteen;
    /**
     * 13点是否发送短信 0  未发送；1 已发送（48小时至72小时）
     */
	@TableField("send_at_eleven")
	private Integer sendAtEleven;

	/**
	 * 手机号
	 */
	private String mobile;

	/**
	 * 电池条码
	 */
	@TableField("bar_code")
	private String barCode;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Date getValidTime() {
		return validTime;
	}

	public void setValidTime(Date validTime) {
		this.validTime = validTime;
	}

	public Integer getRevertType() {
		return revertType;
	}

	public void setRevertType(Integer revertType) {
		this.revertType = revertType;
	}

	public Integer getSendAtTen() {
		return sendAtTen;
	}

	public void setSendAtTen(Integer sendAtTen) {
		this.sendAtTen = sendAtTen;
	}

	public Integer getSendAtFifteen() {
		return sendAtFifteen;
	}

	public void setSendAtFifteen(Integer sendAtFifteen) {
		this.sendAtFifteen = sendAtFifteen;
	}

	public Integer getSendAtEleven() {
		return sendAtEleven;
	}

	public void setSendAtEleven(Integer sendAtEleven) {
		this.sendAtEleven = sendAtEleven;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}
}
