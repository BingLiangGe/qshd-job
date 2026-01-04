package com.gizwits.lease.leasecar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车电租赁逾期记录表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-13 17:38:31
 */
@TableName("lease_car_contract_overdue_record")
public class LeaseCarContractOverdueRecord implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 *
	 */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;

	/**
	 * 租约编号
	 */
	@TableField("contract_no")
	private String contractNo;

	/**
	 * 用户ID
	 */
	@TableField("user_id")
	private Integer userId;

	/**
	 * 逾期金额
	 */
	@TableField("overdue_amount")
	private BigDecimal overdueAmount;

	/**
	 * 创建时间
	 */
	@TableField("ctime")
	private Date ctime;

	/**
	 * 备注
	 */
	@TableField("remarks")
	private String remarks;

	/**
	 * 是否删除：0未删除 1已删除、默认0
	 */
	@TableField("is_deleted")
	private Integer isDeleted;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public BigDecimal getOverdueAmount() {
		return overdueAmount;
	}

	public void setOverdueAmount(BigDecimal overdueAmount) {
		this.overdueAmount = overdueAmount;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}
}
