package com.gizwits.lease.device.service;

import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.vo.DeviceBarcodeFeedbackReportVo;

import java.util.List;
import java.util.Map;

//import com.gizwits.lease.device.dto.page.DeviceBarcodeFeedbackPageDto;

/**
 * 条形码反馈接口
 * 
 * @author chendegui
 *
 */
public interface IDeviceBarcodeFeedbackService {

	List<DeviceBarcodeFeedbackDto> readDeviceBarcodeFeedbackDtoListByParams(Map<String, Object> params) ;

	List<DeviceBarcodeFeedbackReportVo> getFeedbackBatteryList(Map<String, Object> params);
	
	
}