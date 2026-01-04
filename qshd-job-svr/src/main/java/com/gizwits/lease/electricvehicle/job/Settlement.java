package com.gizwits.lease.electricvehicle.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.electricvehicle.dao.*;
import com.gizwits.lease.electricvehicle.entity.*;
import com.gizwits.lease.electricvehicle.entity.dto.ElectricVehicleUserDto;
import com.gizwits.lease.electricvehicle.service.ElectricVehicleService;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 每月1号执行 获取上个月的车辆使用信息
 */
@Component
@RestController()
public class Settlement {
    Logger log = LoggerFactory.getLogger(Settlement.class);

    @Autowired
    private EnterpriseDao enterpriseDao;

    @Autowired
    private ElectricVehicleService electricVehicleService;
    @Autowired
    private ElectricVehicleDao electricVehicleDao;

    @Autowired
    private SettlementStatisticsDao settlementStatisticsDao;

    @Autowired
    private ElectricVehicleUserDao electricVehicleUserDao;

    @Autowired
    private TimePackageOrderDao timePackageOrderDao;
    @Autowired
    private UserDao userDao;

    @Autowired
    private RegressionStatisticsDao regressionStatisticsDao;


    @RequestMapping("/workTime")
    public void pushMesToDingding() {
        Statistics();
    }

//    @Scheduled( fixedRate = 1000*60*1000)
    @Scheduled(cron = "0 30 0 * * ? ") //每天凌晨12.30执行
    public void Statistics() {
        String logPrefix = "###statistics 每天执行 获取本月的车辆使用信息";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        List<Enterprise> enterpriseList = enterpriseDao.selectList(new QueryWrapper<Enterprise>());
        String nowDataStr = DateUtil.date2HumanText(new Date(), "yyyy-MM");
        for (Enterprise enterprise : enterpriseList) {
            SettlementStatistics settlementStatistics = settlementStatisticsDao.selectOne(new QueryWrapper<SettlementStatistics>()
                    .eq("enterprise_id", enterprise.getId())
                    .like("month", nowDataStr));
            if (settlementStatistics == null) {
                settlementStatistics = new SettlementStatistics();
            }
            settlementStatistics.setTotalVehicle(electricVehicleDao.selectCount(new QueryWrapper<ElectricVehicle>().eq("enterprise_id", enterprise.getId())));
            settlementStatistics.setMonth(new Date());
            settlementStatistics.setEnterpriseId(enterprise.getId());
            Integer totalUsage = electricVehicleService.lastUseElectricVehicle(enterprise.getId());
            //TODO 上个月使用车辆
            settlementStatistics.setTotalUsage(totalUsage != null ? totalUsage : 0);
            if (settlementStatistics.getId() == null) {
                settlementStatisticsDao.insert(settlementStatistics);
            } else {
                settlementStatisticsDao.updateById(settlementStatistics);
            }
        }

        // TODO 查询上个月的记录
        ElectricVehicleUserDto eu = new ElectricVehicleUserDto();
        eu.setIsTrue("true");
        List<ElectricVehicleUserDto> list = electricVehicleUserDao.list2(eu);
        String lastMonth = DateUtil.date2HumanText(DateUtil.modifyMonth(new Date(), -1), "yyyy-MM");
        for (ElectricVehicleUserDto electricVehicleUser : list) {
            RegressionStatistics regressionStatistics;
            Date ctime = electricVehicleUser.getCtime();
            Integer userId = electricVehicleUser.getUserId();
            log.info("查询用户id-----------" + userId);
            Date now = new Date();
            Date pointTime = electricVehicleUser.getPointTime();
            if (pointTime != null && electricVehicleUser.getPointStatus().equals(PointEnum.REBATE.getCode())) {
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
                    .eq("license_plate_number", electricVehicleUser.getLicensePlateNumber())
                    .like("ctime", DateUtil.date2HumanText(new Date(), "yyyy-MM"))
                    .eq("point_status", PointEnum.REBATE.getCode())
            );
            boolean b = true;
            if (Objects.nonNull(oldRS) && !userId.equals(oldRS.getUserId())) {
                b = false;
            }

            List<TimePackageOrder> tpoList = null;
            List<TimePackageOrder> timePackageOrderList = null;
            Integer oldUserId = null;
            ElectricVehicleUser oldEVU = null;  //上一个人绑定的这辆车
            if (b) {
                //            if (electricVehicleUser.getPointStatus() != PointEnum.REBATE.getCode()) {
                //TODO 查询当前用户有没有在绑定时间内激活过月卡
                QueryWrapper<TimePackageOrder> QueryWrapper = new QueryWrapper<>();
                QueryWrapper
                        .eq("status", OrderStatus.PAYED.getCode())
//                    .eq("user_id", electricVehicleUser.getUserId())
                        .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
//                        .ne("form_type", TimePackOrderFromType.BLOCKED.getCode())
                        .ne("form_type", TimePackOrderFromType.COUPON.getType())
                        .le("active_time", now)
//                        .groupBy("user_id")
                        .orderByAsc("active_time").last("limit 1");

                //如果有老用户id，查询老的
                oldUserId = electricVehicleUser.getOldUserId();
                if (Objects.nonNull(oldUserId)) {
                    QueryWrapper.eq("user_id", oldUserId);
                } else {
                    QueryWrapper.eq("user_id", userId);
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
                        if (getCount(oldEVU.getElectricVehicleId(), oldUserId)) { //说明是第一次绑定,取绑定时间前10天做条件
                            QueryWrapper.ge("active_time", DateUtil.beforeDate(ctime, -15));
                        } else {
                            QueryWrapper.ge("active_time", ctime);
                        }
                    }
                } else {
                    if (getCount(electricVehicleUser.getElectricVehicleId(), userId)) { //说明是第一次绑定,取绑定时间前10天做条件
                        QueryWrapper.ge("active_time", DateUtil.beforeDate(ctime, -15));
                    } else {
                        QueryWrapper.ge("active_time", ctime);
                    }
                }

                timePackageOrderList = timePackageOrderDao.selectList(QueryWrapper);
                SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                // TODO 新增逻辑1  顶替其它车后，如果原车的用户的月卡退款，则查询自己的卡
                if (Objects.nonNull(oldUserId) && ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)) {
                    QueryWrapper<TimePackageOrder> ew = new QueryWrapper<>();
                    ew.eq("status", OrderStatus.PAYED.getCode())
                            .eq("user_id", userId)
                            .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
                            .ne("form_type", TimePackOrderFromType.COUPON.getType())
                            .ge("active_time", DateUtil.beforeDate(ctime, -10))
                            .le("active_time", now)
                            .orderByAsc("active_time").last("limit 1");
                    tpoList = timePackageOrderDao.selectList(ew);

                    //剔除当前车绑定的oldUserId
                    ElectricVehicleUser evu = new ElectricVehicleUser();
                    evu.setOldUserId(null);
                    evu.setId(electricVehicleUser.getId());
                    electricVehicleUserDao.updateById(evu);

                }

                // TODO 新增逻辑2 查询到自己的卡，则查询有没有其他人在使用我原来的车，有的话，剔除oldUserId
                if (!ParamUtil.isNullOrEmptyOrZero(timePackageOrderList) || !ParamUtil.isNullOrEmptyOrZero(tpoList)) {
                    //前一辆车绑定的人、车
                    ElectricVehicleUser oldUser = electricVehicleUserDao.selectOne(new QueryWrapper<ElectricVehicleUser>()
                            .eq("status", IsTrueEnum.FALSE.getCode())
                            .eq("old_user_id", userId));
                    if (Objects.nonNull(oldUser)) {
                        oldUser.setOldUserId(null);
                        electricVehicleUserDao.updateById(oldUser);
                    }
                }
            }


            //TODO 如果有激活过

            regressionStatistics = regressionStatisticsDao.selectOne(new QueryWrapper<RegressionStatistics>()
                    .eq("license_plate_number", electricVehicleUser.getLicensePlateNumber())
                    .like("ctime", DateUtil.date2HumanText(new Date(), "yyyy-MM"))
            );

            //如果已返点,保留该记录
            if (regressionStatistics == null || (Objects.nonNull(regressionStatistics) && PointEnum.REBATE.getCode().equals(regressionStatistics.getPointStatus()))) {
                regressionStatistics = new RegressionStatistics();
            }
            if (!ParamUtil.isNullOrEmptyOrZero(timePackageOrderList) || !ParamUtil.isNullOrEmptyOrZero(tpoList)) {

                if (!ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)) {
                    for (TimePackageOrder timePackageOrder : timePackageOrderList) {
                        int sum = DateUtil.dayDiff(timePackageOrder.getActiveTime(), now);
                        log.info("月卡用户id2-----------" + timePackageOrder.getUserId() + "卡号---" + timePackageOrder.getOrderNo() + ",月卡使用天数" + sum);
                        //TODO 超过了退款时间 给当前用户添加一条优惠券的key
                        long activeTime = timePackageOrder.getActiveTime().getTime();
                        long electricVehicleUserCime;
                        if (Objects.nonNull(oldUserId)) {
                            electricVehicleUserCime = oldEVU.getCtime().getTime();
                        } else {
                            electricVehicleUserCime = electricVehicleUser.getCtime().getTime();
                        }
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
                                //判断在绑定之前购买，已经记录返惠条件，但不达标的，是的话，改成已达标
                                if (PointEnum.PAYMENTUNDETERMINED.getCode().equals(regressionStatistics.getPointStatus())) {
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
                } else if (!ParamUtil.isNullOrEmptyOrZero(tpoList)) {
                    for (TimePackageOrder timePackageOrder : tpoList) {
                        int sum = DateUtil.dayDiff(timePackageOrder.getActiveTime(), now);
                        log.info("月卡用户id2-----------" + timePackageOrder.getUserId() + "卡号---" + timePackageOrder.getOrderNo() + ",月卡使用天数" + sum);
                        //TODO 超过了退款时间 给当前用户添加一条优惠券的key
                        long activeTime = timePackageOrder.getActiveTime().getTime();
                        long electricVehicleUserCime;
                        if (Objects.nonNull(oldUserId)) {
                            electricVehicleUserCime = oldEVU.getCtime().getTime();
                        } else {
                            electricVehicleUserCime = electricVehicleUser.getCtime().getTime();
                        }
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
                                //判断在绑定之前购买，已经记录返惠条件，但不达标的，是的话，改成已达标
                                if (PointEnum.PAYMENTUNDETERMINED.getCode().equals(regressionStatistics.getPointStatus())) {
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
                }
            } else {
                regressionStatistics.setPointStatus(PointEnum.UNPAID.getCode());
            }
            //TODO 添加记录
            User user = userDao.selectById(userId);
            regressionStatistics.setFrameNumber(electricVehicleUser.getFrameNumber());
            regressionStatistics.setLicensePlateNumber(electricVehicleUser.getLicensePlateNumber());
            regressionStatistics.setMobile(user.getMobile());
            regressionStatistics.setUserId(user.getId());
            regressionStatistics.setUserName(user.getNickname());
            regressionStatistics.setAffiliatedEnterprises(electricVehicleUser.getAffiliatedEnterprises());
            regressionStatistics.setEnterpriseId(electricVehicleUser.getEnterpriseId());
            regressionStatistics.setCtime(new Date());
            regressionStatistics.setStatus(IsTrueEnum.FALSE.getCode());
            if (regressionStatistics.getId() == null) {
                regressionStatisticsDao.insert(regressionStatistics);
            } else {
                regressionStatisticsDao.updateById(regressionStatistics);
            }
        }
//        }

        //循环判断如果一个用户当月有多个记录，则标识其它记录失效
        for (ElectricVehicleUserDto electricVehicleUser : list) {
            updateRegressionStatistics(electricVehicleUser.getUserId(), electricVehicleUser.getLicensePlateNumber());
        }

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

    /**
     * 取历史返惠数据,判断是否是第一次绑定该车，历史返惠数据大于1，则说明不是第一次绑定该车
     *
     * @param vehicleId 车id
     * @param userId    用户id
     */
    public boolean getCount(Integer vehicleId, Integer userId) {
        ElectricVehicle electricVehicle = electricVehicleDao.selectById(vehicleId);
        if (Objects.nonNull(electricVehicle)) {
            List<RegressionStatistics> regressionStatistics = regressionStatisticsDao.selectList(new QueryWrapper<RegressionStatistics>()
                    .eq("frame_number", electricVehicle.getFrameNumber())
                    .eq("user_id", userId));
            int size = regressionStatistics.size();
            if (size == 0) {
                return true;
            }
            if (size == 1) {
                RegressionStatistics rs = regressionStatistics.get(0);
                String rsMonth = DateUtil.date2HumanText(rs.getCtime(), "yyyy-MM");
                String nowMonth = DateUtil.date2HumanText(new Date(), "yyyy-MM");
                if (nowMonth.equals(rsMonth)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 如果当前月一个用户有两个返点记录，则标识一个为已失效
     *
     * @param userId
     * @param licensePlateNumber
     */
    public void updateRegressionStatistics(Integer userId, String licensePlateNumber) {
        List<RegressionStatistics> list = regressionStatisticsDao.selectList(new QueryWrapper<RegressionStatistics>()
                .eq("user_id", userId)
                .like("ctime", DateUtil.date2HumanText(new Date(), "yyyy-MM")));
        if (Objects.nonNull(list) && list.size() >= 2) {
            for (RegressionStatistics rs : list) {
                String lpn = rs.getLicensePlateNumber();
                if (lpn.equals(licensePlateNumber)) {
                    continue;
                }
                if (PointEnum.REBATE.getCode().equals(rs.getPointStatus())) {
                    continue;
                }
                rs.setStatus(IsTrueEnum.TRUE.getCode());
                regressionStatisticsDao.updateById(rs);
            }
        }

    }

}
