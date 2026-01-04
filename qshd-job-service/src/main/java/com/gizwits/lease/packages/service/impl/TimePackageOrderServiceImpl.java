package com.gizwits.lease.packages.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.enums.SmsPlatform;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.RuoFengSmsUtils;
import com.gizwits.lease.util.SmsUtils;
import com.gizwits.lease.util.YunXinSmsUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 包时套餐订单 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
@Service
@Slf4j
public class TimePackageOrderServiceImpl implements TimePackageOrderService {


    @Autowired
    private TimePackageOrderDao timePackageOrderDao;
    @Override
    public TimePackageOrder getTimePackageOrder(String orderNo) {
        QueryWrapper<TimePackageOrder> wrapper = new QueryWrapper<TimePackageOrder>();
        wrapper.eq("order_no", orderNo);
        return timePackageOrderDao.selectOne(wrapper);
    }

    @Override
    public void sendThawTimePackage(String mobileNum,String userName,Date blockedValidTime) {
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String thawText = "尊敬的"+ userName +"用户：您的月卡冻结已于"+ sdf2.format(blockedValidTime) +"自动解冻，月卡将继续计时，感谢您对骑士换电的支持。";
        Map<String, String> params = new HashedMap();
        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)){
            thawText = "【骑士换电】" + thawText;
            SmsApi.sendSms(apiKey, thawText,mobileNum,params);
        }else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)){
            SmsUtils.sendSms(apiKey, thawText,mobileNum,params);
        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            YunXinSmsUtils.sendSms(thawText, mobileNum, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.sendSms(thawText, mobileNum, params);
        }
    }

    @Override
    public List<TimePackageOrder> getAllInActivatedTimePackageOrder() {
        QueryWrapper<TimePackageOrder> timePackageOrderQueryWrapper = new QueryWrapper<>();
        timePackageOrderQueryWrapper.eq("status",OrderStatus.PAYED.getCode())
                .eq("active_status",TimePackageOrderActiveStatus.INACTIVATED.getCode())
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode())
                .groupBy("user_id")
                .groupBy("city")
                .orderByAsc("pay_time");
        return timePackageOrderDao.selectList(timePackageOrderQueryWrapper);
    }

    /**
     * 去用户冻结、激活月卡
     * @return
     */
    @Override
    public TimePackageOrder getTimePackageOrder(Integer userId, String province, String city){
        QueryWrapper<TimePackageOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id",userId).in("active_status",new Integer[]{TimePackageOrderActiveStatus.ACTIVATION.getCode(),TimePackageOrderActiveStatus.FREEZE.getCode()});
        AreaUtil.wrapLike(wrapper, province, city);
        return timePackageOrderDao.selectOne(wrapper);
    }

}
