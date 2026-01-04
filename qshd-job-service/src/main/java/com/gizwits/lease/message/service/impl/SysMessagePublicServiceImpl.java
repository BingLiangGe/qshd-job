package com.gizwits.lease.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.message.dao.SysMessagePublicDao;
import com.gizwits.lease.message.entity.SysMessagePublic;
import com.gizwits.lease.message.entity.dto.PushRangeDto;
import com.gizwits.lease.message.service.SysMessagePublicService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 2020-05-13 系统公告推送消息 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-05-13
 */
@Service
public class SysMessagePublicServiceImpl implements SysMessagePublicService {
    protected Logger logger = LoggerFactory.getLogger(SysMessagePublicService.class);

    @Autowired
    private SysMessagePublicDao sysMessagePublicDao;

    @Autowired
    private UserDao userDao;
    private SysUserService sysUserService;


    /**
     * @param sysMessagePublic
     * @return
     * @Author fuzball
     * @Description 添加push消息推送
     * @Date 2020/5/14 11:00
     */
    @Override
    public SysMessagePublic addPush(SysMessagePublic sysMessagePublic) {
        logger.info("开始添加一条消息推送");
        SysMessagePublic newSysMessage = new SysMessagePublic();
        BeanUtils.copyProperties(sysMessagePublic,newSysMessage);
        SysUser sysUser = sysUserService.getCurrentUser();
        newSysMessage.setFormId(sysUser.getId());
        newSysMessage.setFromName(sysUser.getUsername());
        sysMessagePublicDao.insert(newSysMessage);
        return null;
    }

    @Override
    public int getPushRangeUserToal(PushRangeDto pushRangeDto) {
        if(pushRangeDto.isSendAll()==true){
            //查询用户绑定推送数据
            QueryWrapper<User> wrapper =new QueryWrapper<User>();
            wrapper.eq("is_deleted",0).isNotNull("getui_clientid");
            int userTotal = userDao.selectCount(wrapper);
        }

        return 0;
    }
}
