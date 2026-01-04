package com.gizwits.lease.station.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.WebUtils;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.coupon.dao.InviterInfoDao;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.station.dao.StationUserDao;
import com.gizwits.lease.station.dao.StationmasterActivityDao;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterActivityService;
import com.gizwits.lease.utils.TimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 站长 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
@Service
public class StationUserServiceImpl implements StationUserService {

    private static Logger logger = LoggerFactory.getLogger(StationUserServiceImpl.class);


    /** 多次返利活动，第二次或者以上返利，两次月卡的最大时间间隔 */
    public static final Integer MANY_TIME_DAY_FALA = 4;
    /** 多次或者单次返利，第一次返利，邀请时间到购买月卡的最大间隔 */
    public static final Integer INVITER_DAY_FLAG = 10;
    /** 别邀请人使用月卡10天后返卷 */
    public static final Integer ORDER_USE_DAY_FLAG = 10;

    @Autowired
    private RedisService redisService;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    private InviterInfoDao inviterInfoDao;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private TimePackageOrderDao timePackageOrderDao;


    @Autowired
    private StationmasterActivityService sAService;

    @Autowired
    private StationmasterActivityDao stationmasterActivityDao;


    @Autowired
    private StationUserDao stationUserDao;


    @Override
    public StationUser getUserById(Integer id) {
        QueryWrapper<StationUser> wrapper = new QueryWrapper<>();
        wrapper.eq("id",id);
        wrapper.eq("status",UserActivateStatus.ADOPT.getCode());
        return stationUserDao.selectOne(wrapper);
    }

    public StationUser getCurrentUser() {
        StationUser user = redisService.getStationAppUser(WebUtils.getHeader(Constants.TOKEN_HEADER_NAME));
        if (user == null)
            LeaseException.throwSystemException(LeaseExceEnums.LOGIN_INVALID);
        return stationUserDao.selectById(user);
    }

    @Override
    public void rebate(StationUser user) {
        /**
         * 1、查找活动（加一个返利状态：待开始、进行中、已结束），循环活动,调用活动返利状态同步方法，同步活动返利状态
         * 2、如果type是单次返利，走原来路线，如果是多次返利的
         * 3、如果type是多次返利：1、查询活动对应的邀请信息（创建时间倒叙、根据邀请人去重），循环
         *                        2、如果状态是已返利，则查询月卡是否已经过期，如果过期，判断用户是否小于返利次数，如果小于返利次数，新增邀请记录，判断返券状态，反之跳过；
         *                        如果未返利则，按之前处理；如果失效，跳过；
         */
        Integer userId = user.getId();
        String city = user.getCity();
        List<StationmasterActivity> canRebateActivity = sAService.getCanRebateActivity(city);
        if(ParamUtil.isNullOrEmptyOrZero(canRebateActivity)){
            return;
        }
        for(StationmasterActivity stationmasterActivity : canRebateActivity){
            Integer rebateType = stationmasterActivity.getRebateType();
            Integer activityId = stationmasterActivity.getId();
            updateActivityRebateStatus(stationmasterActivity);
            if(rebateType == 1){ //单次返利活动
                int couponSta = 0;
                List<InviterInfo> inviterInfoList = inviterInfoService.getInviterInfoByInviterIdAndActivityId(userId, activityId);
                if( !ParamUtil.isNullOrEmptyOrZero(inviterInfoList)){
                    //查询已返卷的数量
                    int orderUseDayFlag = 10; //别邀请人使用月卡10天后返卷
                    Date nowDate = new Date();
                    for(InviterInfo inviterInfo : inviterInfoList){
                        SingleRebate(inviterInfo,stationmasterActivity,user);
                    }
                }

            } else { //多次返利
                //倒叙查询邀请（返利）信息，如果未返利，则判断返利
                //如果已返利，则判断是否是最后一次返利，是则跳过；不是则，查询月卡是否过期，过期则创建新的邀请信息
                //如果是失效，者插入一条失效记录
                List<InviterInfo> inviterInfoList = inviterInfoService.getInviterInfoORderByInvitationTime(userId, activityId);
                if( !ParamUtil.isNullOrEmptyOrZero(inviterInfoList)){
                    for(InviterInfo inviterInfo : inviterInfoList){
                        manyTimesRebate(inviterInfo,stationmasterActivity,user);
                    }
                }
            }
        }
    }

    /**
     * 活动返利状态变更
     * @param activity
     */
    public void updateActivityRebateStatus(StationmasterActivity activity){
        /**
         * 变更活动状态，刷新最新的活动状态;
         * 通过返利次数、活动结束时间，计算最后的返利时间，当前时间如果超过该时间，则标识已结束;如果活动状态为已拒绝，标识为已结束
         * 如果活动状态为待上线、待审核，标识返利状态为待上线
         * 如果活动状态为已上线，标识为已上线
         *
         */
        //刷新活动状态
        sAService.updatActivtyStatus(activity);
        Integer status = activity.getStatus();
        Date nowDate = new Date();
        if(StationActivateStatus.UNAUDITED.getCode().equals(status) || StationActivateStatus.WAIT_ONLINE.getCode().equals(status)){
            activity.setRebateStatus(StationActivateStatus.WAIT_ONLINE.getCode());
            activity.setUtime(nowDate);
        }
        if(StationActivateStatus.ONLINEiNG.getCode().equals(status)){
            activity.setRebateStatus(StationActivateStatus.ONLINEiNG.getCode());
            activity.setUtime(nowDate);
        }
        if(StationActivateStatus.REFUSE.getCode().equals(status)){
            activity.setRebateStatus(StationActivateStatus.END.getCode());
            activity.setUtime(nowDate);
        }
        if(StationActivateStatus.END.getCode().equals(status)){
            Integer rebateNumber = activity.getRebateNumber();
            if(Objects.isNull(rebateNumber)){
                rebateNumber = 1;
            }
            int timeDifference = (31 + MANY_TIME_DAY_FALA + ORDER_USE_DAY_FLAG) * rebateNumber;  //计算多次返利活动的最大时间间隔
            Date endDate = TimeUtils.addDay(activity.getEndTime(), timeDifference);
            if(endDate.before(nowDate)){
                activity.setRebateStatus(StationActivateStatus.END.getCode());
                activity.setUtime(nowDate);
            }
        }
        stationmasterActivityDao.updateById(activity);
    }

    /**
     * 单次返利
     * @param inviterInfo
     */
    public void SingleRebate(InviterInfo inviterInfo,StationmasterActivity activity,StationUser user){
        if(Objects.isNull(user)){
            user = getCurrentUser();
        }
        Date nowDate = new Date();
        Date invitationTime = inviterInfo.getInvitationTime();
        Integer customized = activity.getCustomized();
        boolean guangZhouCustomizedFlag = guangZhouCustomized(inviterInfo, activity);
        //查询用户月卡
        if(Objects.nonNull(inviterInfo.getPayTime())){
            int dayDiff = TimeUtils.dayDiff2(invitationTime, inviterInfo.getPayTime());
            if((customized == 0 && dayDiff > INVITER_DAY_FLAG) || guangZhouCustomizedFlag){
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setUtime(nowDate);
                inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                inviterInfo.updateById();
            } else {
                //2、绑定新用户月卡是否还在使用，且使用大于10天
                ArrayList<Integer> list = new ArrayList<>();
                list.add(TimePackOrderFromType.SELFPAY.getType());
                list.add(TimePackOrderFromType.COMPANYPAY.getType());
                TimePackageOrder timePackageOrder = timePackageOrderDao.selectOne(new QueryWrapper<TimePackageOrder>()
                        .eq("order_no", inviterInfo.getOrderNo())
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
//                        .eq("status", OrderStatus.PAYED.getCode())
                        .in("form_type",list)
                );
                int orderDayDiff = TimeUtils.dayDiff2(inviterInfo.getPayTime(),nowDate);
                /*if(TimePackOrderFromType.COMPANYPAY.getType().equals(timePackageOrder.getFormType())){ //企业代缴
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setInvalidType(InvalidType.COMPANY_PAY.getCode());
                    inviterInfo.updateById();
                } else*/
                if(OrderStatus.REFUNDED.getCode().equals(timePackageOrder.getStatus()) || OrderStatus.LOSE.getCode().equals(timePackageOrder.getStatus())){ //如果月卡已经退款，则标识为已失效
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setInvalidType(InvalidType.NO_REWIND.getCode());
                    inviterInfo.updateById();
                } else if(orderDayDiff > ORDER_USE_DAY_FLAG){  //大于10，返利
                    //根据被邀请人地区，时间，查询活动
//                    StationmasterActivity activity = sAService.getActivityById(inviterInfo.getActivityId());
                    if(Objects.nonNull(activity)){
                        /** 标识返券 */
                        BigDecimal singlePersonRebate = activity.getSinglePersonRebate(); //活动开始返利额
                        //判断活动是否有满返的特殊配置，有，则查询
                        Integer fullNumber = activity.getFullNumber(); //满的人数
                        BigDecimal fullPersonRebate = activity.getFullPersonRebate(); //达到人数要求后的返利额
                        BigDecimal rebate = user.getRebate(); // 本次返利金额
                        if(Objects.nonNull(fullNumber) && Objects.nonNull(fullPersonRebate)){
                            //查询返利用户数，达标后按配置满返计算
                            QueryWrapper<InviterInfo> wrapper = new QueryWrapper<>();
                            wrapper.eq("inviter_id",user.getId());
                            wrapper.eq("is_coupon",ReturnCouponType.REWIND.getCode());
                            wrapper.eq("activity_id",inviterInfo.getActivityId());
                            int invitedNumber = inviterInfoDao.selectCount(wrapper);
                            if(invitedNumber >= fullNumber){
                                //返现到账户
                                inviterInfo.setReturnAmount(fullPersonRebate);
                                //返现到账户
                                rebate = rebate.add(fullPersonRebate);
                            } else {
                                inviterInfo.setReturnAmount(singlePersonRebate);
                                //返现到账户
                                rebate = rebate.add(singlePersonRebate);
                            }
                        } else {
                            inviterInfo.setReturnAmount(singlePersonRebate);
                            //返现到账户
                            rebate = rebate.add(singlePersonRebate);
                        }
                        inviterInfo.setIsCoupon(ReturnCouponType.REWIND.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.updateById();
                        //更新用户信息
                        user.setRebate(rebate);
                        user.setUtime(nowDate);
                        stationUserDao.updateById(user);
                        logger.info("站长id:{}，已标识返点！",user.getId());
                    } else { //如果没有活动，返券状态标识失效
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setInvalidType(InvalidType.NO_ACTIVICTY.getCode());
                        inviterInfo.updateById();
                    }
                }
            }
        } else { // 没有购买月卡情况，当前时间大于与绑定时间间隔大于 INVITER_DAY_FLAG 天，设置失效
            int orderDayDiff = TimeUtils.dayDiff2(invitationTime,nowDate);
            if((customized == 0 && orderDayDiff > INVITER_DAY_FLAG) || guangZhouCustomizedFlag){
                inviterInfo.setUtime(nowDate);
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                inviterInfo.updateById();
            }
        }
    }

    /**
     * 广州定制站长返利 邀请后，活动时间内购买月卡均有效   判断邀请是否实效
     * @param activity
     * @return
     */
    private boolean guangZhouCustomized(InviterInfo inviterInfo,StationmasterActivity activity){
        Date payTime = inviterInfo.getPayTime();
        Date invitationTime = inviterInfo.getInvitationTime();
        Date endTime = activity.getEndTime();
        if(activity.getCustomized() == 1){  //定制活动
            if(Objects.nonNull(payTime)){ //被邀请人已买卡
                if(payTime.after(endTime)){
                    return true;
                }
            } else { //被邀请人未买卡
                if(invitationTime.after(endTime)){
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 多次返利
     * @param inviterInfo
     */
    public void manyTimesRebate(InviterInfo inviterInfo,StationmasterActivity activity, StationUser user){
        if(Objects.isNull(user)){
            user = getCurrentUser();
        }
        Date nowDate = new Date();
        Date invitationTime = inviterInfo.getInvitationTime();
        Integer isCoupon = inviterInfo.getIsCoupon();
        Integer rebateNumber = inviterInfo.getRebateNumber();
        Integer activityId = inviterInfo.getActivityId();
        if(ReturnCouponType.NO_REWIND.getCode().equals(isCoupon)){ //未返利

            int maxFlag;
            if(rebateNumber == 1){  //第一次返利
                maxFlag = INVITER_DAY_FLAG;
            } else { //第二次或者以上返利
                maxFlag = MANY_TIME_DAY_FALA;
            }
            //查询用户月卡
            if(Objects.nonNull(inviterInfo.getPayTime())){
                int dayDiff = TimeUtils.dayDiff2(invitationTime, inviterInfo.getPayTime());
                if(dayDiff > maxFlag){
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                    inviterInfo.updateById();
                } else {
                    //2、绑定新用户月卡是否还在使用，且使用大于10天
                    ArrayList<Integer> list = new ArrayList<>();
                    list.add(TimePackOrderFromType.SELFPAY.getType());
                    list.add(TimePackOrderFromType.COMPANYPAY.getType());
                    TimePackageOrder timePackageOrder = timePackageOrderDao.selectOne(new QueryWrapper<TimePackageOrder>()
                            .eq("order_no", inviterInfo.getOrderNo())
                            .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
//                            .eq("status", OrderStatus.PAYED.getCode())
                            .in("form_type",list)
                    );
                    int orderDayDiff = TimeUtils.dayDiff2(inviterInfo.getPayTime(),nowDate);
                    /*if(TimePackOrderFromType.COMPANYPAY.getType().equals(timePackageOrder.getFormType())){ //企业代缴
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setInvalidType(InvalidType.COMPANY_PAY.getCode());
                        inviterInfo.updateById();
                    } else */if(OrderStatus.REFUNDED.getCode().equals(timePackageOrder.getStatus()) || OrderStatus.LOSE.getCode().equals(timePackageOrder.getStatus())){ //如果月卡已经退款，则标识为已失效
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setInvalidType(InvalidType.NO_REWIND.getCode());
                        inviterInfo.updateById();
                    } else if(orderDayDiff > ORDER_USE_DAY_FLAG){  //大于10，返利
                            /** 标识返利 */
                            String rebateMoneyStr = activity.getRebateMoney(); //活动开始返利额
                            //截取获得返利金额
                            String[] split = rebateMoneyStr.split(",");
                            int rebateMoney = Integer.parseInt(split[rebateNumber-1]);

                            BigDecimal rebate = user.getRebate(); // 本次返利金额
                            inviterInfo.setReturnAmount(new BigDecimal(rebateMoney));
                            //返现到账户
                            rebate = rebate.add(new BigDecimal(rebateMoney));

                            inviterInfo.setIsCoupon(ReturnCouponType.REWIND.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.updateById();
                            //更新用户信息
                            user.setRebate(rebate);
                            user.setUtime(nowDate);
                            stationUserDao.updateById(user);
                            logger.info("站长id:{}，已标识返点！",user.getId());
                       /* } else { //如果没有活动，返券状态标识失效
                            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.setInvalidType(InvalidType.NO_ACTIVICTY.getCode());
                            inviterInfo.updateById();
                        }*/
                    }
                }
            } else { // 没有购买月卡情况，当前时间大于与绑定时间(第二次或者以上返利，就是月卡失效时间)间隔大于maxFlag天，设置失效
                int orderDayDiff = TimeUtils.dayDiff2(invitationTime,nowDate);
                if(orderDayDiff > maxFlag){
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                    inviterInfo.updateById();
                }
            }

        } else if (ReturnCouponType.INVALID.getCode().equals(isCoupon)){ //已失效
            if(rebateNumber < activity.getRebateNumber()){
                int timeDifference = 31; //计算多次返利活动的最大时间间隔
                Date nextTime  = TimeUtils.addDay(invitationTime, timeDifference);
                if(nextTime.before(nowDate)){
                    inviterInfo.setId(null);
                    inviterInfo.setPayTime(null);
                    inviterInfo.setOrderNo(null);
                    inviterInfo.setRebateNumber(++rebateNumber);
                    inviterInfo.setInvitationTime(nextTime);
                    inviterInfo.setUtime(nowDate);
                    inviterInfoDao.insert(inviterInfo);
                }
            }
        } else if (ReturnCouponType.REWIND.getCode().equals(isCoupon)){ //已返利
            //查询月卡，否过期
            TimePackageOrder timePackageOrder = timePackageOrderService.getTimePackageOrder(inviterInfo.getOrderNo());
            Integer activeStatus = timePackageOrder.getActiveStatus();
            if(TimePackageOrderActiveStatus.EXPIRED.getCode().equals(activeStatus) && rebateNumber < activity.getRebateNumber()){
                InviterInfo iInfo = new InviterInfo();
                iInfo.setInviterId(inviterInfo.getInviterId());
                iInfo.setInviteeId(inviterInfo.getInviteeId());
                iInfo.setInvitationTime(timePackageOrder.getValidTime());
                iInfo.setIsCoupon(ReturnCouponType.NO_REWIND.getCode());
                iInfo.setUtime(nowDate);
                iInfo.setStatus(0);
                iInfo.setActivityId(inviterInfo.getActivityId());
                iInfo.setRebateNumber(++rebateNumber);
                inviterInfoDao.insert(iInfo);
            }
        }

    }


    @Override
    public Set<Integer> getStationUserByCity(List<String> city) {
        List<StationUser> stationUsers = stationUserDao.selectList(new QueryWrapper<StationUser>().eq("status", UserActivateStatus.ADOPT.getCode()).in("city", city));
        if(ParamUtil.isNullOrEmptyOrZero(stationUsers)){
            return null;
        }
        HashSet<Integer> integers = new HashSet<>();
        stationUsers.forEach(s->integers.add(s.getId()));
        return integers;
    }
}
