package com.gizwits.lease.message.entity.dto;

import java.io.Serializable;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : PushRangeUserDto
 * @date :     2020/5/14 11:17
 * @description : push推送 城市属性
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class CityRangeDto implements Serializable {

    /**
     * 推送全部 默认为true,自定义时为false
     */
    private boolean isSendAll=true;

    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;

    public boolean isSendAll() {
        return isSendAll;
    }

    public void setSendAll(boolean sendAll) {
        isSendAll = sendAll;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return "UserCityDto{" +
                "isSendAll=" + isSendAll +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                '}';
    }
}
