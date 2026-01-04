package com.gizwits.lease.integral.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;

/**
 * 积分策略
 */
@TableName("integral_strategy")
public class Strategy extends Model<Strategy> {

    private static final long serialVersionUID = 1L;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 策略名称
     */
    private String name;

    /**
     * 周期
     * Cycle
     */
    private Integer cycle;

    /**
     * 奖励次数
     */
    private Integer frequency;

    /**
     * 分值
     */
    private Integer score;

    /**
     * StrategyKey
     * 键
     */
    @TableField("strategy_key")
    private Integer strategyKey;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCycle() {
        return cycle;
    }

    public void setCycle(Integer cycle) {
        this.cycle = cycle;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getStrategyKey() {
        return strategyKey;
    }

    public void setStrategyKey(Integer strategyKey) {
        this.strategyKey = strategyKey;
    }
}
