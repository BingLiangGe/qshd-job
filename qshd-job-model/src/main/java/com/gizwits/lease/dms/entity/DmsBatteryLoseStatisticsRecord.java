package com.gizwits.lease.dms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * 疑似电池丢失统计记录
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/04 14:29
 **/
@TableName("dms_battery_lose_statistics_record")
public class DmsBatteryLoseStatisticsRecord implements Serializable {
    private static final long serialVersionUID = -1755680383437373708L;

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 统计时间
     **/
    @TableField("ctime")
    private Date ctime;

    /**
     * 电池条码
     **/
    @TableField("bar_code")
    private String barCode;

    /**
     * 最后上报时间
     **/
    @TableField("last_report_time")
    private Date lastReportTime;

    /**
     * 最后状态
     **/
    @TableField("last_status")
    private Integer lastStatus;

    /**
     * 最后位置-经纬度
     **/
    @TableField("last_location")
    private String lastLocation;

    /**
     * 最后位置-中文地址
     **/
    @TableField("last_address")
    private String lastAddress;

    /**
     * 最后上报电量百分比
     **/
    @TableField("last_report_soc")
    private Integer lastReportSoc;

    /**
     * 电池所属城市
     **/
    @TableField("city")
    private String city;

    /**
     * 最后用户ID
     **/
    @TableField("last_user_id")
    private Integer lastUserId;

    /**
     * 联系方式
     **/
    @TableField("contact")
    private String contact;

    /**
     * 状态，0：观察期，1：已疑似丢失
     **/
    @TableField("status")
    private Integer status;

    /**
     * 删除标识，0：未删除，1：已删除
     **/
    @TableField("is_deleted")
    private Integer isDeleted;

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

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getLastStatus() {
        return lastStatus;
    }

    public void setLastStatus(Integer lastStatus) {
        this.lastStatus = lastStatus;
    }

    public String getLastLocation() {
        return lastLocation;
    }

    public void setLastLocation(String lastLocation) {
        this.lastLocation = lastLocation;
    }

    public String getLastAddress() {
        return lastAddress;
    }

    public void setLastAddress(String lastAddress) {
        this.lastAddress = lastAddress;
    }

    public Integer getLastUserId() {
        return lastUserId;
    }

    public void setLastUserId(Integer lastUserId) {
        this.lastUserId = lastUserId;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getLastReportTime() {
        return lastReportTime;
    }

    public void setLastReportTime(Date lastReportTime) {
        this.lastReportTime = lastReportTime;
    }

    public Integer getLastReportSoc() {
        return lastReportSoc;
    }

    public void setLastReportSoc(Integer lastReportSoc) {
        this.lastReportSoc = lastReportSoc;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}