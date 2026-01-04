package com.gizwits.lease.company.service.impl;


import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * <p>
 * 内测用户 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */

@Service
public class CompanyUserServiceImpl implements CompanyUserService {
    protected Logger logger = LoggerFactory.getLogger("COMPANY_USER_LOGGER");


    @Autowired
    private CompanyUserDao companyUserDao;

    /**
     * 获取企业免押用户信息
     *
     * @param userId
     * @return
     */
    @Override
    public CompanyUser getCompanyUser(Integer userId) {
        if (userId < 1) {
            return null;
        }

        CompanyUser companyUser = companyUserDao.getCompanyUserByID(userId);
        if (companyUser != null) return companyUser;
        return null;
    }

}
