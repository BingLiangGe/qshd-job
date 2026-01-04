package com.gizwits.lease.device.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 柜子数据采集
 * </p>
 *
 * @author zhousy
 * @since 2017-07-28
 */
@TableName("cabinet_door_sn")
public class CabinetDoorSn extends Model<CabinetDoorSn> {

    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    private String mac;
    /**
     * 柜子名称
     */
    private String name;
    /**
     * 仓门编号
     */
    @TableId("door_id")
    private Integer doorId;
    /**
     * 电池条码
     */
    private String sn;
    /**
     * 仓门禁用 状态 0 = 启用, 1 = 禁用
     */
    @TableId("door_enable")
    private Integer doorEnable;

    /**
     * 电量 单位 %
     */
    @TableId("energy_left")
    private Integer energyLeft;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 1 掉仓 0 正常
     */
    @TableId("if_sudden_change")
    private Integer ifSuddenChange;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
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

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public Integer getDoorEnable() {
        return doorEnable;
    }

    public void setDoorEnable(Integer doorEnable) {
        this.doorEnable = doorEnable;
    }

    public Integer getEnergyLeft() {
        return energyLeft;
    }

    public void setEnergyLeft(Integer energyLeft) {
        this.energyLeft = energyLeft;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Integer getIfSuddenChange() {
        return ifSuddenChange;
    }

    public void setIfSuddenChange(Integer ifSuddenChange) {
        this.ifSuddenChange = ifSuddenChange;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
