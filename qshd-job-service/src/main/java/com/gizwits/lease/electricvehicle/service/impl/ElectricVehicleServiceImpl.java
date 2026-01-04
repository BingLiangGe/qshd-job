package com.gizwits.lease.electricvehicle.service.impl;

import com.gizwits.lease.electricvehicle.dao.ElectricVehicleDao;
import com.gizwits.lease.electricvehicle.service.ElectricVehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ElectricVehicleServiceImpl implements ElectricVehicleService {

    @Autowired
    private ElectricVehicleDao electricVehicleDao;

    @Override
    public Integer lastUseElectricVehicle(Integer enterpriseId) {
        return electricVehicleDao.lastUseElectricVehicle(enterpriseId);
    }
}
