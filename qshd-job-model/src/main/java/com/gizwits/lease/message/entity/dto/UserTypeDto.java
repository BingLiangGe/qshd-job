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
public class UserTypeDto implements Serializable {
    /**
     * 推送全部 默认为true,自定义时为false
     */
    private boolean isSendAll=true;
    /**
     * 用户类型 1 个人用户  2 企业用户
     */
    private Integer userType;

    public boolean isSendAll() {
        return isSendAll;
    }

    public void setSendAll(boolean sendAll) {
        isSendAll = sendAll;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    @Override
    public String toString() {
        return "UserTypeDto{" +
                "isSendAll=" + isSendAll +
                ", userType=" + userType +
                '}';
    }
}
