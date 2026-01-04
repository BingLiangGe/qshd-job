package com.gizwits.lease.user.service.impl;

import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 服务实现类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-28
 */
@Service
public class UserServiceImpl implements UserService{

    protected final static Logger logger = LoggerFactory.getLogger("USER_LOGGER");

    @Autowired
    private UserDao userDao;

    @Override
    public List<User> getBrokengroupUserList() {
        return userDao.getBrokengroupUserList();
    }

}
