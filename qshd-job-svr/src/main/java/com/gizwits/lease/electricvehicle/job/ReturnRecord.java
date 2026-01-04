package com.gizwits.lease.electricvehicle.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.coupon.dao.CouponDao;
import com.gizwits.lease.coupon.dto.CouponDto;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.electricvehicle.dao.ElectricVehicleDao;
import com.gizwits.lease.electricvehicle.dao.ElectricVehicleUserDao;
import com.gizwits.lease.electricvehicle.dao.RegressionStatisticsDao;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicleUser;
import com.gizwits.lease.electricvehicle.entity.RegressionStatistics;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.enums.PointEnum;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
@RestController()
public class ReturnRecord {

    Logger log = LoggerFactory.getLogger(ReturnRecord.class);

    @Autowired
    private RegressionStatisticsDao regressionStatisticsDao;

    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ElectricVehicleDao electricVehicleDao;

    @Autowired
    private ElectricVehicleUserDao electricVehicleUserDao;

    @Autowired
    private CouponService couponService;
    @Autowired
    private CouponDao couponDao;

    @Autowired
    private Settlement settlement;

    @RequestMapping("/workTime2")
    public void pushMesToDingding() {
        statistics();
    }

//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 40 0 * * ? ")   //每个月10号执行
    public void statistics() {
        String logPrefix = "###statistics 每天执行2 获取本月的车辆使用信息";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        //TODO 获取上个月的反卷车辆统计
//        Date pointTime = getLastMaxMonthDate();
        List<RegressionStatistics> list = regressionStatisticsDao.selectList(new QueryWrapper<RegressionStatistics>()
                .ne("status", IsTrueEnum.TRUE.getCode())
                .like("ctime", DateUtil.date2HumanText(new Date(), "yyyy-MM")));
        for (RegressionStatistics regressionStatistics : list) {
            //得到当前绑定人进行反卷
            //得到车架号 根据车架号获取当前绑定人
            if (!regressionStatistics.getPointStatus().equals(PointEnum.REBATE.getCode())) {
                ElectricVehicle electricVehicle = electricVehicleDao.selectOne(new QueryWrapper<ElectricVehicle>().eq("frame_number", regressionStatistics.getFrameNumber()));
                ElectricVehicleUser electricVehicleUser = electricVehicleUserDao.selectOne(new QueryWrapper<ElectricVehicleUser>()
                        .eq("electric_vehicle_id", electricVehicle.getId())
                        .eq("status", IsTrueEnum.FALSE.getCode()));

                if (Objects.nonNull(electricVehicleUser)) {
                    User user = userDao.selectById(electricVehicleUser.getUserId());
                    Date now = new Date();
                    log.info("查询用户id-----------" + regressionStatistics.getUserId());
                    log.info("返点用户id-----------" + electricVehicleUser.getUserId());
                    //TODO 判断是否在结算后解绑过用户
//                    ElectricVehicleUser oldElectricVehicleUser = electricVehicleUserService.selectOne(new QueryWrapper<ElectricVehicleUser>()
//                            .eq("user_id",regressionStatistics.getUserId())
//                            .eq("electric_vehicle_id",electricVehicleUser.getElectricVehicleId())
//                            .eq("status", IsTrueEnum.TRUE.getCode())
//                            .like("utime",DateUtil.date2HumanText(electricVehicleUser.getCtime(), "yyyy-MM-dd")));
//                    if(oldElectricVehicleUser != null){
//                        electricVehicleUser.setCtime(oldElectricVehicleUser.getCtime());
//                    }
                    Date ctime = electricVehicleUser.getCtime();
                    if (electricVehicleUser.getPointTime() != null && electricVehicleUser.getPointStatus().equals(PointEnum.REBATE.getCode())) {

                        Calendar cal = Calendar.getInstance();
                        int nMonth = cal.get(Calendar.MONTH) + 1;//当前月份
                        int nYear = cal.get(Calendar.YEAR);//当前年
                        cal.setTime(electricVehicleUser.getPointTime());
                        int pointMonth = cal.get(Calendar.MONTH) + 1; //返点月份
                        int pointYear = cal.get(Calendar.YEAR);//返点年
                        if (pointYear == nYear && nMonth == pointMonth && electricVehicleUser.getPointStatus().equals(PointEnum.REBATE.getCode())) {
                            continue;
                        }
                        ctime = electricVehicleUser.getPointTime();
                    }

                    //查询当前车本月是否返点后解绑，如果是，则不查月卡
                    RegressionStatistics oldRS = regressionStatisticsDao.selectOne(new QueryWrapper<RegressionStatistics>()
                            .eq("license_plate_number", electricVehicle.getLicensePlateNumber())
                            .like("ctime", DateUtil.date2HumanText(new Date(), "yyyy-MM"))
                            .eq("point_status", PointEnum.REBATE.getCode())
                    );
                    boolean b = true;
                    if (Objects.nonNull(oldRS) && !electricVehicleUser.getUserId().equals(oldRS.getUserId())) {
                        b = false;
                    }

                    List<TimePackageOrder> timePackageOrderList = null;
                    Integer oldUserId = null;
                    ElectricVehicleUser oldEVU = null;  //上一个人绑定的这辆车
                    if (b) {
                        QueryWrapper<TimePackageOrder> QueryWrapper = new QueryWrapper<>();
                        QueryWrapper
                                .eq("status", OrderStatus.PAYED.getCode())
//                            .eq("user_id", regressionStatistics.getUserId())
                                .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
//                        .ne("form_type",TimePackOrderFromType.BLOCKED.getCode())
                                .ne("form_type", TimePackOrderFromType.COUPON.getType())
//                            .ge("active_time", DateUtil.beforeDate(ctime,-10))
                                .le("active_time", now)
//                        .groupBy("user_id")
                                .orderByAsc("active_time");
                        Date pointTime = electricVehicleUser.getPointTime();
                        //如果有老用户id，查询老的
                        oldUserId = electricVehicleUser.getOldUserId();
                        if (Objects.nonNull(oldUserId)) {
                            QueryWrapper.eq("user_id", oldUserId);
                        } else {
                            QueryWrapper.eq("user_id", electricVehicleUser.getUserId());
                        }

                        if (Objects.nonNull(oldUserId)) {
                            oldEVU = electricVehicleUserDao.selectOne(new QueryWrapper<ElectricVehicleUser>()
                                    .eq("user_id", oldUserId)
                                    .eq("electric_vehicle_id", electricVehicleUser.getElectricVehicleId())
                                    .eq("status", IsTrueEnum.TRUE.getCode())
                                    .orderByDesc("utime"));
                            if (Objects.nonNull(oldEVU)) {
                                pointTime = oldEVU.getPointTime();
                                ctime = oldEVU.getCtime();
                                if (settlement.getCount(oldEVU.getElectricVehicleId(), oldUserId)) { //第一次绑定,取绑定时间前10天做条件
                                    QueryWrapper.ge("active_time", DateUtil.beforeDate(ctime, -15));
                                } else {
                                    QueryWrapper.ge("active_time", ctime);
                                }
                            }
                        } else {
                            if (settlement.getCount(electricVehicleUser.getElectricVehicleId(), electricVehicleUser.getUserId())) { //第一次绑定,取绑定时间前10天做条件
                                QueryWrapper.ge("active_time", DateUtil.beforeDate(ctime, -15));
                            } else {
                                QueryWrapper.ge("active_time", ctime);
                            }
                        }
                        timePackageOrderList = timePackageOrderDao.selectList(QueryWrapper);
                    }


//                        );

                    if (!ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)) {
                        TimePackageOrder tpo = null;
                        int sum = 0;
                        for (TimePackageOrder timePackageOrder : timePackageOrderList) {
                            tpo = timePackageOrder;
                            long activeTime = timePackageOrder.getActiveTime().getTime();
                            long electricVehicleUserCime = electricVehicleUser.getCtime().getTime();
                            if (Objects.nonNull(oldUserId)) {
                                electricVehicleUserCime = oldEVU.getCtime().getTime();
                            } else {
                                electricVehicleUserCime = electricVehicleUser.getCtime().getTime();
                            }
                            sum = DateUtil.dayDiff(timePackageOrder.getActiveTime(), now);
                            if (activeTime >= electricVehicleUserCime) {   // 如果车辆是绑定之后购买，大于10天返券
                                if (sum > 10) {
                                    regressionStatistics.setPointStatus(PointEnum.PAYMENTSHAVEBEENDETERMINED.getCode());
                                    break;
                                } else {
                                    regressionStatistics.setPointStatus(PointEnum.PAYMENTUNDETERMINED.getCode());
                                    break;
                                }
                            } else {  // 绑定之前购买，大于10天，不返券，小于10天计入返券条件
                                if (sum > 10) {
                                    //判断在绑定之前购买，已经记录返惠条件，但不达标的，改成已达标
                                    if (PointEnum.PAYMENTUNDETERMINED.getCode().equals(regressionStatistics.getPointStatus()) || PointEnum.PAYMENTSHAVEBEENDETERMINED.getCode().equals(regressionStatistics.getPointStatus())) {
                                        regressionStatistics.setPointStatus(PointEnum.PAYMENTSHAVEBEENDETERMINED.getCode());
                                        break;
                                    } else {
                                        regressionStatistics.setPointStatus(PointEnum.UNPAID.getCode());
                                    }
                                } else {
                                    regressionStatistics.setPointStatus(PointEnum.PAYMENTUNDETERMINED.getCode());
                                    break;
                                }
                            }
                        }

                        if (regressionStatistics.getPointStatus().equals(PointEnum.PAYMENTSHAVEBEENDETERMINED.getCode())) {
                            putCoupon(tpo, electricVehicleUser);
                            log.info("发卡地区:{}", tpo.getCity());
                            regressionStatistics.setPointStatus(PointEnum.REBATE.getCode());
                        } else if (regressionStatistics.getPointStatus().equals(PointEnum.PAYMENTUNDETERMINED.getCode())) {
//                            int sum = DateUtil.dayDiff(timePackageOrder.getActiveTime(), now);
                            log.info("用户：{},月卡：{},使用时长：{}", tpo.getUserId(), tpo.getOrderNo(), sum);
                            if (sum > 10) {
                                putCoupon(tpo, electricVehicleUser);
                                regressionStatistics.setPointStatus(PointEnum.REBATE.getCode());
                            }
                        }
                        regressionStatistics.setPointTime(new Date());
                        regressionStatistics.setUserName(user.getNickname());
                        regressionStatistics.setMobile(user.getMobile());
                        regressionStatisticsDao.updateById(regressionStatistics);
                        electricVehicleUser.setPointStatus(regressionStatistics.getPointStatus());
                        electricVehicleUser.setPointTime(new Date());
                        electricVehicleUser.setUtime(new Date());
                        //清空oldUserId
                        if (Objects.nonNull(oldUserId) && PointEnum.REBATE.getCode().equals(regressionStatistics.getPointStatus())) {
                            electricVehicleUser.setOldUserId(null);
                        }

                        electricVehicleUserDao.updateById(electricVehicleUser);

                    } else {
                        regressionStatistics.setPointStatus(PointEnum.UNPAID.getCode());
                        regressionStatisticsDao.updateById(regressionStatistics);
                    }
                }
            }
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }


    public void putCoupon(TimePackageOrder timePackageOrder, ElectricVehicleUser electricVehicleUser) {
        Coupon coupon = couponDao.selectOne(new QueryWrapper<Coupon>()
                .eq("type", CouponType.RETURN_POINT)
                .eq("city", timePackageOrder.getCity())
                .eq("province", timePackageOrder.getProvince()));
        CouponDto couponDto = new CouponDto();
        couponDto.setUserId(electricVehicleUser.getUserId());
        couponDto.setCouponId(coupon.getCouponId());
        couponService.generateData(couponDto);
    }
}
