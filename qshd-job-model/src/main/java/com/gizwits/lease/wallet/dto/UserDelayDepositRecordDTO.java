package com.gizwits.lease.wallet.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户延押记录
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/19 14:40
 **/
public class UserDelayDepositRecordDTO {

    private Integer id;

    /**
     * 用户id
     **/
    private Integer userId;
    private String mobile;

    /**
     * 延押开始日期
     **/
    private Date startTime;

    /**
     * 延押结束日期
     **/
    private Date endTime;

    /**
     * 延押金额
     **/
    private BigDecimal delayMoney;

    /**
     * 延押天数
     **/
    private BigDecimal delayDays;

    /**
     * 充值订单号
     **/
    private String chargeOrderNo;

    /**
     * 关联的企业ID
     **/
    private Integer companyId;

    /**
     * 企业名称
     **/
    private String companyName;

    /**
     * 延押状态（0=有效， 1=过期）
     **/
    private Integer status;

    /**
     * 是否删除（0=正常，1=删除）
     **/
    private Integer isDeleted;

    private Date ctime;

    private Date utime;

    private String province;

    private String city;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getDelayMoney() {
        return delayMoney;
    }

    public void setDelayMoney(BigDecimal delayMoney) {
        this.delayMoney = delayMoney;
    }

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo == null ? null : chargeOrderNo.trim();
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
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

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public BigDecimal getDelayDays() {
        return delayDays;
    }

    public void setDelayDays(BigDecimal delayDays) {
        this.delayDays = delayDays;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}