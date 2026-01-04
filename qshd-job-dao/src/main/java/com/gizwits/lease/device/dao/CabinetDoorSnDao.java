package com.gizwits.lease.device.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.device.battery.dto.BatteryDoubltLossQueryDto;
import com.gizwits.lease.device.battery.dto.BatteryDoubtLossListDto;
import com.gizwits.lease.device.entity.BatteryDoubtLoss;
import com.gizwits.lease.device.entity.CabinetDoorSn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 柜子数据采集 Mapper 接口
 * </p>
 *
 * @author zhousy
 * @since 2020-07-28
 */
public interface CabinetDoorSnDao extends MyBaseMapper<CabinetDoorSn> {


}