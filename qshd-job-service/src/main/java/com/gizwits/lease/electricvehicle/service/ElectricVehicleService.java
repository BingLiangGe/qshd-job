package com.gizwits.lease.electricvehicle.service;

/**
 * 车辆业务逻辑类
 */
public interface ElectricVehicleService {


    /**
     *上个月使用车辆
     */
    Integer lastUseElectricVehicle(Integer enterpriseId);
}
