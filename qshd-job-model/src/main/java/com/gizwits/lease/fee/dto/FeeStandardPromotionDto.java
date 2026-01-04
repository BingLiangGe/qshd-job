package com.gizwits.lease.fee.dto;

import java.math.BigDecimal;

/**
 * <p>
 * 促销优惠
 * </p>
 *
 * @author jw
 * @since 2020-02-20
 */
public class FeeStandardPromotionDto {
	private Integer id;
	private Integer feeStandardId;
	private BigDecimal fee;
	private Integer num;
	private BigDecimal discount;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getFeeStandardId() {
		return feeStandardId;
	}

	public void setFeeStandardId(Integer feeStandardId) {
		this.feeStandardId = feeStandardId;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

	public BigDecimal getDiscount() {
		return discount;
	}

	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}

	@Override
	public String toString() {
		return "FeeStandardPromotionDto{" +
				"id=" + id +
				", feeStandardId=" + feeStandardId +
				", fee=" + fee +
				", num=" + num +
				", discount=" + discount +
				'}';
	}
}
