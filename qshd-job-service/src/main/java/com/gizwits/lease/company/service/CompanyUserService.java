package com.gizwits.lease.company.service;

import com.gizwits.lease.company.entity.CompanyUser;

/**
 * <p>
 * 内测用户 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyUserService{

    /**
     * 获取企业免押用户信息
     * @param userId
     * @return
     */
    CompanyUser getCompanyUser(Integer userId);

}
