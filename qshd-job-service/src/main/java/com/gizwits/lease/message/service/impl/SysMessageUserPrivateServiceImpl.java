package com.gizwits.lease.message.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.getui.push.PushMessageToSingle;
import com.gizwits.lease.message.dao.SysMessageUserPrivateDao;
import com.gizwits.lease.message.entity.SysMessageUserPrivate;
import com.gizwits.lease.message.service.SysMessageUserPrivateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 2020-05-13 系统推送消息，用户消息信箱 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-13
 */
@Service
public class SysMessageUserPrivateServiceImpl implements SysMessageUserPrivateService {
    static Logger log = LoggerFactory.getLogger(SysMessageUserPrivateServiceImpl.class);

    @Autowired
    private SysMessageUserPrivateDao sysMessageUserPrivateDao;

    /**
     * 创建一条私人消息并推送
     *
     * @param sysMessageUserPrivate
     */
    @Override
    public void createPrivateMsg(SysMessageUserPrivate sysMessageUserPrivate) {
        log.info("###createPrivateMsg 系统推送消息  创建一条私人消息并推送  入参 = {}", JSONObject.toJSONString(sysMessageUserPrivate));
        try {
            sysMessageUserPrivateDao.insert(sysMessageUserPrivate);
            //使用别名方式推送
            PushMessageToSingle.pushMessageToSingle(
                    sysMessageUserPrivate.getUserId()+"",
                    sysMessageUserPrivate.getTitle(),
                    sysMessageUserPrivate.getContent(),
                    sysMessageUserPrivate.getContent(),
                    null,
                    true);
        }catch (Exception ex){
            log.error("###createPrivateMsg 系统推送消息  创建私人消息推送异常",ex);
        }
    }
}
