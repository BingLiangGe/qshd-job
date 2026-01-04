package com.gizwits.lease.user.service;

import com.gizwits.lease.user.entity.User;

import java.util.List;


/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 服务类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-28
 */
public interface UserService{

    /**
     * 的到所有断组用户并且积分大于零
     * @return
     */
    List<User> getBrokengroupUserList();

}
