package com.gizwits.lease.message.entity.dto;

import java.io.Serializable;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : PushRangeUserDto
 * @date :     2020/5/14 11:17
 * @description : 用户属性
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class UserLevelDto implements Serializable {

    /**
     * 13	青铜骑士	0	    9	        1
     * 14	白银骑士	10	    499	        2
     * 15	黄金骑士	500	    1999	    3
     * 16	铂金骑士	2000	4999	    4
     * 17	钻石骑士	5000	14999	    5
     * 18	至尊骑士	15000	99999999	6
     */

    /**
     * 推送全部 默认为true,自定义时为false
     */
    private boolean isSendAll=true;
    /**
     * 等级名称
     */
    private String levelName;
    /**
     * 积分最小值
     */
    private Integer LevelMini;
    /**
     * 积分最大值
     */
    private Integer levelMax;

    public boolean isSendAll() {
        return isSendAll;
    }

    public void setSendAll(boolean sendAll) {
        isSendAll = sendAll;
    }

    public Integer getLevelMini() {
        return LevelMini;
    }

    public void setLevelMini(Integer levelMini) {
        LevelMini = levelMini;
    }

    public Integer getLevelMax() {
        return levelMax;
    }

    public void setLevelMax(Integer levelMax) {
        this.levelMax = levelMax;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    @Override
    public String toString() {
        return "UserLevelDto{" +
                "isSendAll=" + isSendAll +
                ", levelName='" + levelName + '\'' +
                ", LevelMini=" + LevelMini +
                ", levelMax=" + levelMax +
                '}';
    }
}
