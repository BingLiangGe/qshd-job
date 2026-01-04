package com.gizwits.lease.message.entity.dto;

import java.io.Serializable;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : PushRangeUserDto
 * @date :     2020/5/14 11:17
 * @description : 推送范围
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class PushRangeDto implements Serializable {

    /**
     * 推送全部 默认为true,自定义时为false
     */
    private boolean isSendAll=true;

    /**
     *推送范围  城市区域
     */
    private CityRangeDto cityRangeDto;
    /**
     * 推送范围 用户属性
     */
    private UserRangeDto userRangeDto;

    public boolean isSendAll() {
        return isSendAll;
    }

    public void setSendAll(boolean sendAll) {
        isSendAll = sendAll;
    }

    public CityRangeDto getCityRangeDto() {
        return cityRangeDto;
    }

    public void setCityRangeDto(CityRangeDto cityRangeDto) {
        this.cityRangeDto = cityRangeDto;
    }

    public UserRangeDto getUserRangeDto() {
        return userRangeDto;
    }

    public void setUserRangeDto(UserRangeDto userRangeDto) {
        this.userRangeDto = userRangeDto;
    }

    @Override
    public String toString() {
        return "PushRangeDto{" +
                "isSendAll=" + isSendAll +
                ", userCityDto=" + cityRangeDto +
                ", pushRangeUserDto=" + userRangeDto +
                '}';
    }
}
