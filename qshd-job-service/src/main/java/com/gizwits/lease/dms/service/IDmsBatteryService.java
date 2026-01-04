package com.gizwits.lease.dms.service;


import java.text.ParseException;
import java.util.Date;

/**
 * <p>
 * dms电池设备表 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
public interface IDmsBatteryService{

    void lostBttery() throws ParseException;


    /**
     * 根据时间查询总电池数
     * @param
     * @return
     */
    Integer getCountBatteryByTime(Date time);

    /**
     * 新增电池数
     * @param time
     * @return
     */
    Integer getAddBattery(String time);

    /**
     * 丢失电池数
     * @param time
     * @return
     */
    Integer getLoseBattery(String time);

}
