package com.gizwits.lease.device.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackReportDto;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface DeviceBarcodeFeedbackMapper extends MyBaseMapper<DeviceBarcodeFeedbackDto> {
	public DeviceBarcodeFeedbackDto selectDeviceBarcodeFeedbackById(Integer id);

	public int insertDeviceBarcodeFeedback(DeviceBarcodeFeedbackDto deviceBarcodeFeedbackDto);

	public int updateDeviceBarcodeFeedback(DeviceBarcodeFeedbackDto deviceBarcodeFeedbackDto);

	public int deleteDeviceBarcodeFeedbackByIdList(List<Integer> list);

	public List<DeviceBarcodeFeedbackDto> selectDeviceBarcodeFeedbackListByParams(Map<String, Object> params);

	public List<DeviceBarcodeFeedbackReportDto> selectDeviceBarcodeFeedbackReportListByParams(Map<String, Object> params);
	
	
	
}