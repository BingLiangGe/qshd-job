package com.gizwits.lease.company.dao;

import com.gizwits.lease.base.MyBaseMapper;
import com.gizwits.lease.company.entity.Company;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyDao extends MyBaseMapper<Company> {
    Integer countNum();

    List<Integer> getCompanyIdByName(@Param("companyName")String companyName);
}