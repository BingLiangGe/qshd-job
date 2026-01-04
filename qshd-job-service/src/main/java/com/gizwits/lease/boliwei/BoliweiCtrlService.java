package com.gizwits.lease.boliwei;

import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.cabinet2.CabinetDoorConfig;
import com.gizwits.lease.device.cabinet2.OperationAssistantOpenDoorDto;
import com.gizwits.lease.device.cabinet2.OrderCtrlData;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageUpgradeNoticeDto;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.dms.dao.DmsBatteryLifeRecordMapper;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BoliweiUtil;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

@Service
@Slf4j
public class BoliweiCtrlService implements ApplicationEventPublisherAware {

    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private RedisService redisService;

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private RestTemplate restTemplate;


    @Autowired
    private DmsBatteryLifeRecordMapper dmsBatteryLifeRecordMapper;

    Logger logger = LoggerFactory.getLogger(BoliweiCtrlService.class);

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }


    /**
     * 2.0 的柜子统一远程调用接口封装
     *
     * @param deviceCabinet
     * @param remoteControllerAndrCabinetDto
     * @return
     */
    public boolean remoteControllerAndrCabinet(Device deviceCabinet, RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto) {

        boolean success = false;
        OrderBase orderBase = remoteControllerAndrCabinetDto.getOrderBase(); //订单号
        int cabinetAndrProtocolType = remoteControllerAndrCabinetDto.getCabinetAndrProtocolType(); //cabinetAndrProtocolType  枚举柜子控制类型
        boolean isReturnCheck = remoteControllerAndrCabinetDto.isReturnCheck(); //订单归还电池是否进行校验
        boolean isEx = remoteControllerAndrCabinetDto.isEx(); //是否是换电池的操作的流程
        CabinetDoorConfig cabinetDoorConfig = remoteControllerAndrCabinetDto.getCabinetDoorConfig(); //柜门配置相关类，包括柜门编号，柜子的禁用启用与否
        OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto = remoteControllerAndrCabinetDto.getOtaPackageUpgradeNoticeDto();
        DmsBatteryLifeRecord dmsBatteryLifeRecord = remoteControllerAndrCabinetDto.getBatteryLifeRecord();
        RequestObject<CabinetAndrProtocol> requestObject = new RequestObject<CabinetAndrProtocol>();
        CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
        cabinetAndrProtocol.setMac(deviceCabinet.getMac());
        cabinetAndrProtocol.setType(remoteControllerAndrCabinetDto.getCabinetAndrProtocolType());
        cabinetAndrProtocol.setFrom(remoteControllerAndrCabinetDto.getCabinetAndrProtocolFrom());
        long ts = System.currentTimeMillis();
        cabinetAndrProtocol.setTs(ts);


        switch (CabinetAndrProtocolType.get(cabinetAndrProtocolType)) {
            case REQUEST_QR_CODE:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                break;
            case SEND_BORROW://订单操作下发借指令
                OrderCtrlData orderCtrlDataBorrow = new OrderCtrlData();
                orderCtrlDataBorrow.setOrder_no(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
                orderCtrlDataBorrow.setIf_change_battery_process(false);

                Gson gsonBorrow = new Gson();
                String borrowStr = gsonBorrow.toJson(orderCtrlDataBorrow);
                cabinetAndrProtocol.setData(borrowStr);
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.WX_APP.getType());


                break;
            case SEND_RETURN:   //订单操作下发还指令
                OrderCtrlData orderCtrlDataReturn = new OrderCtrlData();
                orderCtrlDataReturn.setOrder_no(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
                orderCtrlDataReturn.setIs_return_check(isReturnCheck);
                orderCtrlDataReturn.setIf_change_battery_process(isEx);
                orderCtrlDataReturn.setSn(orderBase.getBatterySn());

                Gson gsonReturn = new Gson();
                String returnStr = gsonReturn.toJson(orderCtrlDataReturn);
                cabinetAndrProtocol.setData(returnStr);
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.WX_APP.getType());
                break;

            case REPORT_ALL_STATUS: //整柜状态查询
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                break;

            case SEND_DOOR_DISABLE_ENABLE://设置禁用或者启用仓门

                cabinetAndrProtocol.setData(cabinetDoorConfig);
                break;
            case SEND_DEVICE_REBOOT://重启柜子
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getRebootTypeDto());
                break;

            case SEND_DOOR_OPEN://开仓门

                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(cabinetDoorConfig.getDoor_no());
                break;

            case PUSH_OTA://OTA 升级

                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                String otaResult = new Gson().toJson(otaPackageUpgradeNoticeDto);
                cabinetAndrProtocol.setData(otaResult);
                break;

            case CABINET_SIMCARD_ICCID://查询流量卡的iccid 信息
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                break;

            case SEND_CABINET_SYNC:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getSync());
                break;

            case CABINET_EXIST_BACKEND: //柜子是否被导入到了后台
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getCabinetExistDto());
                break;

            case MANAGER_OPEN_DOOR: //运营人员通过运营助手操作，取出或者放入电池
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getOperationAssistantOpenDoorDto());
                break;

            case OUT_BATTERY_THRESHOLD:
                cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
                cabinetAndrProtocol.setData(remoteControllerAndrCabinetDto.getCabinetInfoConfig());
                break;

        }

        requestObject.setData(cabinetAndrProtocol);
        requestObject.setAppKey("cabinet2");
        requestObject.setVersion("qshd");

        HttpHeaders requestHeaders = new HttpHeaders();
//        requestHeaders.add("Authorization", user.getRemark ());
        requestHeaders.add("Version", "qshd");
        requestHeaders.add("content-type", "application/json; charset=utf-8");

        String requestParam = new Gson().toJson(requestObject);
        HttpEntity<String> requestEntity = new HttpEntity<String>(requestParam, requestHeaders);
        logger.error("request:{}",requestParam);
        String hostAddress = redisService.getCabinet2HostAddress(deviceCabinet.getMac());
        try {
//          NettyConfig.remoteCtrlUrl =  https://cabinet.qishilidian.com/app/android/remoteCtrl

            if (StringUtils.isNotEmpty(hostAddress)) {
                hostAddress = "http://" + hostAddress + "/app/android/remoteCtrl";
                //hostAddress = "http://" + "47.106.10.215:8087" + "/app/android/remoteCtrl";//micehal add 临时测试使用
                ResponseEntity<String> responseObject = restTemplate.exchange(hostAddress, HttpMethod.POST, requestEntity, String.class);
                success = (responseObject.getStatusCodeValue() == 200);

                if (success) {
                    if (!checkSendCommandAck(cabinetAndrProtocol, orderBase, dmsBatteryLifeRecord)) {
                        if (!CabinetAndrProtocolType.SEND_DEVICE_REBOOT.getType().equals(cabinetAndrProtocol.getType())) {
                            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_NO_ACK);
                        }

                    }

                } else {
                    logger.error("hostAddress={}====statusCode={}======body={}", hostAddress, responseObject.getStatusCode(), responseObject.getBody());
                }
            } else {
                if (Objects.nonNull(orderBase)) {
                    orderBase.setRemark("柜子离线");
                    orderBaseDao.updateById(orderBase);
                }
                logger.error("hostAddress:{} 获取不到,2.0柜子netty 所在服务器的ip,柜子未上线", hostAddress);
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
            }
        } catch (ResourceAccessException resourceAccessException) {
            logger.error("未知的域名" + hostAddress + "  " + resourceAccessException.toString());
            if (Objects.nonNull(orderBase)) {
                orderBase.setRemark("未知的域名");
                orderBaseDao.updateById(orderBase);
            }

            LeaseException.throwSystemException(LeaseExceEnums.UNKNOWNHOSTEXCEPTION);
        } catch (RestClientException restClientException) {
            logger.error("业务后台返回的数据格式框架无法解析" + restClientException.toString());
            if (Objects.nonNull(orderBase)) {
                orderBase.setRemark("业务后台返回的数据格式框架无法解析");
                orderBaseDao.updateById(orderBase);
            }

            LeaseException.throwSystemException(LeaseExceEnums.RESTCLIENTEXCEPTION);

        }

        return success;
    }

    /**
     * 借,还指令发送到柜子之后，这里阻塞等待柜子的ack 应答
     *
     * @param cabinetAndrProtocol
     * @param orderBase
     */
    public boolean checkSendCommandAck(CabinetAndrProtocol cabinetAndrProtocol, OrderBase orderBase, DmsBatteryLifeRecord dmsBatteryLifeRecord) {
        long startTime = System.currentTimeMillis();
        int cabinetAndrProtocolType = cabinetAndrProtocol.getType(); //cabinetAndrProtocolType  枚举柜子控制类型
        long ts = cabinetAndrProtocol.getTs();
        boolean isAck = false;
        String enableAckStrategy = SysConfigUtils.get(CommonSystemConfig.class).getEnableAckStrategy();
        boolean isDoorEnaleAck = false;

        if (CabinetAndrProtocolType.SEND_DOOR_DISABLE_ENABLE.getType().equals(cabinetAndrProtocolType)) {
            boolean doorEnableStatusOpt = false;
            for (int i = 0; i < 3; i++) {
                try {
                    Thread.currentThread().sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                Object cabinetDoorConfigObj = cabinetAndrProtocol.getData(); //柜门配置相关类，包括柜门编号，柜子的禁用启用与否
                if (cabinetDoorConfigObj instanceof CabinetDoorConfig) {

                    Integer ctrlFrom = ((CabinetDoorConfig) cabinetDoorConfigObj).getCtrlFrom();
                    log.warn("ctrlFrom-->"+ctrlFrom);
                    Integer doorNo = ((CabinetDoorConfig) cabinetDoorConfigObj).getDoor_no();
                    doorEnableStatusOpt = ((CabinetDoorConfig) cabinetDoorConfigObj).isForbidden_door();
                    log.warn("2.0禁用仓门返回数据：{}，ctrlFrom-->{}，doorEnableStatusOpt-->{}",cabinetDoorConfigObj.toString(),ctrlFrom,doorEnableStatusOpt);
                    if (1 == ctrlFrom) {
                        Integer ctrlType = redisService.getFaultDoorOpConfigRCommand(cabinetAndrProtocol.getMac(), doorNo);  //禁用状态 0 = 启用 1 = 禁用
                        log.warn("ctrlType----->"+ctrlType);
                        if (doorEnableStatusOpt) {//禁用
                            //if (DeviceCabinetDoorEnableStatus.DISABLE.getCode().equals(ctrlType)) {
                                redisService.cacheFaultDoorOpConfigRCommand(cabinetAndrProtocol.getMac(), doorNo,1);
                                isDoorEnaleAck = true;
                                break;
                            //}
                        } else { //启用
                            //if (DeviceCabinetDoorEnableStatus.ENABLE.getCode().equals(ctrlType)) {
                                redisService.cacheFaultDoorOpConfigRCommand(cabinetAndrProtocol.getMac(), doorNo,0);
                                isDoorEnaleAck = true;
                                break;
                            //}
                        }
                    }
                }

            }
            if (!isDoorEnaleAck) {
                if (doorEnableStatusOpt) {
                    LeaseException.throwSystemException(LeaseExceEnums.CABINET_DOOR_ENABLE_OPT_FAIL);
                } else {
                    LeaseException.throwSystemException(LeaseExceEnums.CABINET_DOOR_DISABLE_OPT_FAIL);
                }

            }

        }


        if ("true".equals(enableAckStrategy)) {
            if (CabinetAndrProtocolType.SEND_BORROW.getType().equals(cabinetAndrProtocolType)
                    || CabinetAndrProtocolType.SEND_RETURN.getType().equals(cabinetAndrProtocolType)
                    || CabinetAndrProtocolType.MANAGER_OPEN_DOOR.getType().equals(cabinetAndrProtocolType)
                    || CabinetAndrProtocolType.SEND_DEVICE_REBOOT.getType().equals(cabinetAndrProtocolType)
            ) {

                for (int i = 0; i < 6; i++) {
                    try {
                        Thread.currentThread().sleep(1000);
                        String tsStr = String.valueOf(ts);
                        String typeStr = String.valueOf(cabinetAndrProtocolType);
                        String result = redisService.getCacheCommandAck(cabinetAndrProtocol.getMac(), tsStr, typeStr);
                        if ("true".equals(result)) {
                            isAck = true;
                            break;
                        } else if ("false".equals(result)) {
                            logger.error("");
                            if (Objects.nonNull(dmsBatteryLifeRecord)) {
                                Object obj = cabinetAndrProtocol.getData();
                                if (obj instanceof OperationAssistantOpenDoorDto) {
                                    Integer ctrl_type = ((OperationAssistantOpenDoorDto) obj).getCtrl_type();
                                    logger.info("运营助手开空仓提醒返回ctrl_type=" + ctrl_type);
                                    if (1 == ctrl_type) {//1 放入电池 2 取出电池
                                        LeaseException.throwSystemException(LeaseExceEnums.SELECT_EMPTY_DOOR);
                                    } else if (2 == ctrl_type) {
                                        LeaseException.throwSystemException(LeaseExceEnums.SELECT_HAVE_BATTERY_DOOR);
                                    }
                                }
                            }
                            break;
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                if (!isAck) {
                    if (Objects.nonNull(orderBase)) {
                        String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                        orderBase.setRemark(OrderAbnormalReason.SEND_CMD_NO_ACK.getDescription());
                        orderBase.setAbnormalReason(OrderAbnormalReason.SEND_CMD_NO_ACK.getCode());
                        String originCommand = orderBase.getCommand();
                        String cmdType = "";
                        if (CabinetAndrProtocolType.SEND_BORROW.getType().equals(cabinetAndrProtocolType)) {
                            cmdType = "借电";
                        } else if (CabinetAndrProtocolType.SEND_RETURN.getType().equals(cabinetAndrProtocolType)) {
                            cmdType = "还电";
                        }
                        String commandRecord = originCommand + "--" + dateTime + ":" + cmdType + ";" + cabinetAndrProtocol.getMac() + ";" + OrderAbnormalReason.SEND_CMD_NO_ACK.getDescription();
                        if (commandRecord.length() >= 600) {
                            commandRecord = commandRecord.substring(commandRecord.length() - 600, commandRecord.length());
                        }
                        orderBase.setCommand(commandRecord);
                        orderBaseDao.updateById(orderBase);
                    }

                    if (Objects.nonNull(dmsBatteryLifeRecord)) {
                        dmsBatteryLifeRecord.setRemark(OrderAbnormalReason.SEND_CMD_NO_ACK.getDescription());
                        dmsBatteryLifeRecordMapper.updateById(dmsBatteryLifeRecord);
                    }

                }
            } else {
                isAck = true;//启动了ack 机制的情况下，不需要开启ack 机制的指令
            }
        } else {
            isAck = true;//代表没有启动ack 机制，所以这里不需要进行ack 的异常抛出判断
        }
        long costTime = System.currentTimeMillis() - startTime;
        if(costTime > 99) {
            logger.info("Ack应答数据处理时间大于100毫秒===>{}", costTime);
        }
        return isAck;
    }




}
