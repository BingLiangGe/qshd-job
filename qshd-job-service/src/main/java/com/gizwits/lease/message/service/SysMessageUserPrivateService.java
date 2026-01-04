package com.gizwits.lease.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gizwits.lease.message.entity.SysMessageUserPrivate;

/**
 * <p>
 * 2020-05-13 系统推送消息，用户消息信箱 服务类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-13
 */
public interface SysMessageUserPrivateService{
    /**
     * 创建一条私人消息并推送
     * @param sysMessageUserPrivate
     */
    void createPrivateMsg(SysMessageUserPrivate sysMessageUserPrivate);
}
