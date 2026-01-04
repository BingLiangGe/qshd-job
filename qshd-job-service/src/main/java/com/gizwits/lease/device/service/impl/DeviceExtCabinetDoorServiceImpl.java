package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.dto.DeviceCommandLogDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoorDisableLog;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorDisableLogService;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.CabinetControlLogUtil;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.CabinetVersionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 电池柜门 服务实现类
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
@Slf4j
@Service
public class DeviceExtCabinetDoorServiceImpl implements DeviceExtCabinetDoorService {
//
    @Autowired
    private RedisService redisService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private DeviceExtCabinetDoorDisableLogService deviceExtCabinetDoorDisableLogService;

    @Autowired
    private CabinetControlLogUtil cabinetControlLogUtil;
    @Override
    public BoliweiStateRParam getBoliweiStateRParam(Device device, int timeMillis) {
        JSONObject doorsJson = redisService.getDoors(device.getMac());
        BoliweiStateRParam boliweiStateRParam = null;
        if (isGetFromCache(timeMillis, doorsJson)) {
            boliweiStateRParam = JSONObject.toJavaObject(doorsJson, BoliweiStateRParam.class);
        }
        if ((null == boliweiStateRParam) || CollectionUtils.isEmpty(boliweiStateRParam.getDoors())) {
            boliweiStateRParam = getDoorsFromCloud(device);
        }
        return boliweiStateRParam;
    }
    /**
     * 查询禁仓回访柜子信息
     */
    @Override
    public void sendCabinetDisableLogQuery() {

        List<DeviceExtCabinetDoorDisableLog> list = deviceExtCabinetDoorDisableLogService.getDeviceExtCabinetDoorGroupMac();
        if(!CommonUtil.isNullOrEmpty(list)){
            for (DeviceExtCabinetDoorDisableLog disableLog : list){
                Device device = deviceService.getDeviceByMac(disableLog.getCabinetMac());
                if(Objects.nonNull(device)) {
                    boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);
                    long sendTime = System.currentTimeMillis();
                    if (isNewCabinet) {
                        RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
                        remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.REPORT_ALL_STATUS.getType());
                        boliweiCtrlService.remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);

                    } else {
                        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_STATE_A);
                        protocol.setTs(Long.toString(sendTime));
                        String data = JSONObject.toJSONString(protocol);
                        log.info("【禁仓回访】给设备{}发送{},查询整柜情况", device.getMac(), data);
                        if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null)) {
                            log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
                        }
                    }
                }
            }
        }
    }

    private boolean isGetFromCache(int timeMillis, JSONObject doorsJson) {
        if (null == doorsJson) {
            return false;
        }
        if (System.currentTimeMillis() - doorsJson.getDate("status_time").getTime() < timeMillis) {
            return true;
        }
        return false;
    }


    private BoliweiStateRParam getDoorsFromCloud(Device device) {
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet(device);

        long sendTime = System.currentTimeMillis();
        if (isNewCabinet) {

            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType(CabinetAndrProtocolType.REPORT_ALL_STATUS.getType());
            boliweiCtrlService.remoteControllerAndrCabinet(device, remoteControllerAndrCabinetDto);

        } else {
            BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_STATE_A);

            protocol.setTs(Long.toString(sendTime));
            String data = JSONObject.toJSONString(protocol);
            log.info("【博力威】给设备{}发送{},查询整柜情况", device.getMac(), data);
            if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data, null)) {
                log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
            }

        }
        for (int i = 0; i < 200; i++) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            JSONObject doorsJson = redisService.getDoors(device.getMac());
            if (doorsJson == null) {
                continue;
            }
            Date status_time = doorsJson.getDate("status_time");
            if (status_time == null || status_time.getTime() < sendTime) {
                continue;
            }
            return JSONObject.toJavaObject(doorsJson, BoliweiStateRParam.class);
        }

        LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_TIMEOUT);
        return null;
    }
}
