package com.gizwits.lease.dms.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.dto.RecordDto;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-16
 */
public interface DmsBatteryLifeRecordMapper extends MyBaseMapper<DmsBatteryLifeRecord> {

    List<RecordDto> pageRecor(RecordDto recordDto);

}
