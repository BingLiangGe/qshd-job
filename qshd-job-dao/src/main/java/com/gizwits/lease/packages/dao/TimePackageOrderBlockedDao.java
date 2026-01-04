package com.gizwits.lease.packages.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.packages.dto.SysConfPackageDetailDto;
import com.gizwits.lease.packages.dto.SysConfPackageDetailQueryDto;
import com.gizwits.lease.packages.entity.TimePackageBlocked;

import java.util.List;

/**
 * <p>
  * 包时套餐冻结 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2018-12-28
 */
public interface TimePackageOrderBlockedDao extends MyBaseMapper<TimePackageBlocked> {

    /**
     * 活动详情分页
     * @param sysConfPackageDetailQueryDto
     * @return
     */
    List<SysConfPackageDetailDto> detailPageList(Pageable<SysConfPackageDetailQueryDto> pageable,SysConfPackageDetailQueryDto sysConfPackageDetailQueryDto);


}