package com.gizwits.lease.dms.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 疑似电池丢失统计记录
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/04 14:29
 **/
public class DmsBatteryLoseStatisticsRecordDTO implements Serializable {
    private static final long serialVersionUID = -258235216470511224L;

    /**
     * 统计时间
     **/
    private Date ctime;

    /**
     * 电池条码
     **/
    private String barCode;

    /**
     * 最后上报时间
     **/
    private Date lastReportTime;

    /**
     * 最后状态
     **/
    private Integer lastStatus;
    private String lastStatusStr;

    /**
     * 最后位置-经纬度
     **/
    private String lastLocation;

    /**
     * 最后位置-中文地址
     **/
    private String lastAddress;

    /**
     * 最后上报电量百分比
     **/
    private Integer lastReportSoc;

    /**
     * 电池所属城市
     **/
    private String city;

    /**
     * 最后用户ID
     **/
    private Integer lastUserId;

    /**
     * 联系方式
     **/
    private String contact;

    /**
     * 电池mac地址
     **/
    private String mac;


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

    public String getLastStatusStr() {
        return lastStatusStr;
    }

    public void setLastStatusStr(String lastStatusStr) {
        this.lastStatusStr = lastStatusStr;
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

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }
}