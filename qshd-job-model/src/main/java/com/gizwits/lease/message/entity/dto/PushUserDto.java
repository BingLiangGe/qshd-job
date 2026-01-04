package com.gizwits.lease.message.entity.dto;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : PushUserDto
 * @date :     2020/6/11 14:33
 * @description : 消息推送
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class PushUserDto {
    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 设备ID
     */
    private String clientId;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}
