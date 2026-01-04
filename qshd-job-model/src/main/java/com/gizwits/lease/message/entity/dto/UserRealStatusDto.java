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
public class UserRealStatusDto implements Serializable {
    /**
     * 推送全部 默认为true,自定义时为false
     */
    private boolean isSendAll=true;
    /**
     * 用户实名认证状态 1 已认证  2 未认证
     */
    private Integer userRealStatus;

    public boolean isSendAll() {
        return isSendAll;
    }

    public void setSendAll(boolean sendAll) {
        isSendAll = sendAll;
    }

    public Integer getUserRealStatus() {
        return userRealStatus;
    }

    public void setUserRealStatus(Integer userRealStatus) {
        this.userRealStatus = userRealStatus;
    }

    @Override
    public String toString() {
        return "UserRealStatusDto{" +
                "isSendAll=" + isSendAll +
                ", userRealStatus=" + userRealStatus +
                '}';
    }
}
