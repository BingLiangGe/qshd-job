package com.gizwits.lease.message.service;

import com.gizwits.lease.message.entity.SysMessagePublic;
import com.gizwits.lease.message.entity.dto.PushRangeDto;

/**
 * <p>
 * 2020-05-13 系统公告推送消息 服务类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-13
 */
public interface SysMessagePublicService {

    /**
     * @Author fuzball
     * @Description 添加push消息推送
     * @Date 2020/5/14 11:00
     * @Param sysMessagePublic
     * @return
     **/
    SysMessagePublic addPush(SysMessagePublic sysMessagePublic);

    /**
     * 获取推送范围用户总数
     * @param pushRangeDto
     * @return
     */
    int getPushRangeUserToal(PushRangeDto pushRangeDto);
}
