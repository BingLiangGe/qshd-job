package com.gizwits.lease.electricvehicle.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;

import java.util.List;

/**
 * 车辆登记表
 */
public interface ElectricVehicleDao extends MyBaseMapper<ElectricVehicle> {

    List<ElectricVehicle> list(ElectricVehicle electricVehicle);


    Integer useElectricVehicle(Integer enterpriseId);

    Integer lastUseElectricVehicle(Integer enterpriseId);

    Integer countVehicle();



}
