package com.gizwits.lease.fee.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.fee.dto.FeeStandardQueryDto;
import com.gizwits.lease.fee.entity.FeeStandard;

import java.util.List;

/**
 * <p>
  * 收费模式 Mapper 接口
 * </p>
 *
 * @author Joke
 * @since 2018-07-04
 */
public interface FeeStandardDao extends MyBaseMapper<FeeStandard> {

	List<FeeStandardDto> list(Pageable pageable, FeeStandardQueryDto dto);

	List<String> gitCity();

}