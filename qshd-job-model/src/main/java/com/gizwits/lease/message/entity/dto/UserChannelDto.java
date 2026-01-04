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
public class UserChannelDto implements Serializable {
    /**
     * 推送全部 默认为true,自定义时为false
     */
    private boolean isSendAll=true;
    /**
     * 用户渠道 1 美团  2 其他
     */
    private Integer userChannel;

    public boolean isSendAll() {
        return isSendAll;
    }

    public void setSendAll(boolean sendAll) {
        isSendAll = sendAll;
    }

    public Integer getUserChannel() {
        return userChannel;
    }

    public void setUserChannel(Integer userChannel) {
        this.userChannel = userChannel;
    }

    @Override
    public String toString() {
        return "UserChannelDto{" +
                "isSendAll=" + isSendAll +
                ", userChannel=" + userChannel +
                '}';
    }
}
