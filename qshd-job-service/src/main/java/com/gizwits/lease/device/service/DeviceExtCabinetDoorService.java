package com.gizwits.lease.device.service;

import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.device.entity.Device;

/**
 * <p>
 * 电池柜门 服务类
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
public interface DeviceExtCabinetDoorService{
    BoliweiStateRParam getBoliweiStateRParam(Device device, int timeMillis);
    /**
     * 查询禁仓回访柜子信息
     */
    void sendCabinetDisableLogQuery();

}
