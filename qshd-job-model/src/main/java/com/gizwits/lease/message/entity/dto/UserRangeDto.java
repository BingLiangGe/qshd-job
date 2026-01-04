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
public class UserRangeDto implements Serializable {

    /**
     * 推送属性  用户类型 1 个人用户  2 企业用户
     */
    private UserTypeDto userTypeDto;
    /**
     * 推送属性 用户渠道 0为全部 1 美团   2 其他
     */
    private UserChannelDto userChannelDto;
    /**
     * 推送属性 用户实名认证状态 0为 全部 1 已认证  2 未认证
     */
    private UserRealStatusDto userRealStatusDto;
    /**
     * 推送属性 用户积分级别
     */
    private UserLevelDto userLevelDto;

    public UserTypeDto getUserTypeDto() {
        return userTypeDto;
    }

    public void setUserTypeDto(UserTypeDto userTypeDto) {
        this.userTypeDto = userTypeDto;
    }

    public UserChannelDto getUserChannelDto() {
        return userChannelDto;
    }

    public void setUserChannelDto(UserChannelDto userChannelDto) {
        this.userChannelDto = userChannelDto;
    }

    public UserRealStatusDto getUserRealStatusDto() {
        return userRealStatusDto;
    }

    public void setUserRealStatusDto(UserRealStatusDto userRealStatusDto) {
        this.userRealStatusDto = userRealStatusDto;
    }

    public UserLevelDto getUserLevelDto() {
        return userLevelDto;
    }

    public void setUserLevelDto(UserLevelDto userLevelDto) {
        this.userLevelDto = userLevelDto;
    }

    @Override
    public String toString() {
        return "PushRangeUserDto{" +
                "userTypeDto=" + userTypeDto +
                ", userChannelDto=" + userChannelDto +
                ", userRealStatusDto=" + userRealStatusDto +
                ", userLevelDto=" + userLevelDto +
                '}';
    }
}
