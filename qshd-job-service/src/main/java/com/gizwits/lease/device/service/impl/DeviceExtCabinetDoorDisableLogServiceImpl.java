package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.device.dao.DeviceExtCabinetDoorDisableLogDao;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoorDisableLog;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorDisableLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 禁仓回访日志记录 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-04-26
 */
@Service
public class DeviceExtCabinetDoorDisableLogServiceImpl implements DeviceExtCabinetDoorDisableLogService {

    @Autowired
    private DeviceExtCabinetDoorDisableLogDao deviceExtCabinetDoorDisableLogDao;

    /**
     * 查询10分钟前禁仓过的柜子仓信息
     *
     * @return
     */
    @Override
    public List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoor() {
        Calendar stat = Calendar.getInstance();
        stat.add(Calendar.MINUTE,-10);
        Date utime = stat.getTime();
        QueryWrapper<DeviceExtCabinetDoorDisableLog> QueryWrapper = new QueryWrapper<>();
        QueryWrapper.le("utime", utime).eq("is_delete",0);
        List<DeviceExtCabinetDoorDisableLog> deviceExtCabinetDoorDisableLog = deviceExtCabinetDoorDisableLogDao.selectList(QueryWrapper);
        return deviceExtCabinetDoorDisableLog;
    }

    /**
     * 查询10分钟前禁仓过的柜子，需要下发指令
     *
     * @return
     */
    @Override
    public List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoorGroupMac() {
        Calendar stat = Calendar.getInstance();
        stat.set(Calendar.MINUTE,-10);
        Date utime = stat.getTime();
        QueryWrapper<DeviceExtCabinetDoorDisableLog> QueryWrapper = new QueryWrapper<>();
        QueryWrapper.le("utime", utime).eq("is_delete",0).groupBy("cabinet_mac");
        List<DeviceExtCabinetDoorDisableLog> deviceExtCabinetDoorDisableLog = deviceExtCabinetDoorDisableLogDao.selectList(QueryWrapper);
        return deviceExtCabinetDoorDisableLog;
    }
}
