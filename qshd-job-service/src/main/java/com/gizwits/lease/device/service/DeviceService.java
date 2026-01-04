package com.gizwits.lease.device.service;

import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.vo.CabinetDoorVo;
import com.gizwits.lease.device.vo.DeviceBatteryReportVo;
import com.gizwits.lease.order.entity.OrderBatteryBase;

import java.util.List;
import java.util.Map;


/**
 * <p>
 * 设备表 服务类
 * </p>
 *
 * @author zhl
 * @since 2017-07-11
 */
public interface DeviceService{


    Device getDeviceByMac(String mac);

    /**
     * 获取异常同步信息的设备
     *
     * @return
     */
	List<DeviceBatteryReportVo> getUncontrolledBatteryReport(int timeCacheMillis, Map<String, String> params);

	List<OrderBatteryBase> getBatteryInUserOrder();

	List<CabinetDoorVo> getRedisCabinetBoorsAndSno(int timeCacheMillis);


	List<DeviceBatteryReportVo> getControlledBatteryReport(int timeCacheMillis, Map<String, String> params);

	List<Device> getAllOnLineCabinetDevice();
    /**
     * 柜子下发密码
     * @param device
     * @param password
     * @return
     */
    boolean sendPassword(Device device, String password);

}
