package com.gizwits.lease.station.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.station.dto.ActivityDetailDto;
import com.gizwits.lease.station.dto.StationUserQueryDto;
import com.gizwits.lease.station.entity.StationmasterActivity;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
public interface StationmasterActivityDao extends MyBaseMapper<StationmasterActivity> {

    List<ActivityDetailDto> detailList(Pageable<StationUserQueryDto> pageable, StationUserQueryDto dto);

}