package com.gizwits.lease.order.entity.dto;


import java.util.Date;

/**
 * DB手中电池数
 */
public class BDBatteryDto {

    /**
     * 用户id
     */
    private Integer userId;
    /**
     * 联系电话
     */
    private String mobile;
    /**
     * 操作时间
     */
    private Date ctime;

    /**
     * 电池条码
     */
    private String barCode;

    /**
     * 站点名
     */
    private String name;

    /**
     * 操作仓门
     */
    private Integer doorId;

    /**
     * 禁仓原因
     */
    private String reason;

    /**
     * 时长
     */
    private Double duration;

    /**
     * bD姓名
     */
    private String bDname;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDoorId() {
        return doorId;
    }

    public void setDoorId(Integer doorId) {
        this.doorId = doorId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Double getDuration() {
        return duration;
    }

    public void setDuration(Double duration) {
        this.duration = duration;
    }

    public String getbDname() {
        return bDname;
    }

    public void setbDname(String bDname) {
        this.bDname = bDname;
    }
}
