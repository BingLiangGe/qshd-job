package com.gizwits.lease.Stationmaster.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.Stationmaster.entity.StationmasterCardBag;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.coupon.dao.InviterInfoDao;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.ExtractType;
import com.gizwits.lease.enums.ReturnCouponType;
import com.gizwits.lease.station.dao.StationExtractDao;
import com.gizwits.lease.station.dao.StationmasterActivityDao;
import com.gizwits.lease.station.dao.StationmasterCardBagDao;
import com.gizwits.lease.station.entity.StationExtract;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 站长返利 定时任务
 */
@Component
@RestController()
public class StationmasterExtractScheduler {

    private static final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM");// HH:mm:ss

    @Autowired
    private StationUserService stationUserService;
    @Autowired
    private StationmasterActivityDao stationmasterActivityDao;
    @Autowired
    private InviterInfoService inviterInfoService;
    @Autowired
    private InviterInfoDao inviterInfoDao;
    @Autowired
    private StationmasterCardBagDao stationmasterCardBagDao;
    @Autowired
    private StationExtractDao stationExtractDao;

    protected static Logger log = LoggerFactory.getLogger(StationmasterExtractScheduler.class);

    /**
     * 每天跑一次站长邀请状态变更定时任务
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @RequestMapping("/inviter/execute")
    @Scheduled(cron = "01 55 23 * * ?")
    public void inviterStatusChangeScheduler() {
        String logPrefix = "###inviterStatusChangeScheduler 站长邀请状态变更 ===> 站长返利定时任务";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        Set<Integer> userIdSet = getStationUserIds();
        if (userIdSet != null && userIdSet.size() > 0) {
            for (Integer stationUserId : userIdSet) {
                StationUser user = stationUserService.getUserById(stationUserId);
                if (Objects.isNull(user)) {
                    log.warn("站长邀请状态变更 ===> 站长不存在，id:{}", stationUserId);
                    continue;
                }
                // 照搬统计返利接口
                stationUserService.rebate(user);
                log.info("站长邀请状态变更 ===> 已执行站长id: {},地区：{} 每天定时变更邀请状态", stationUserId, user.getCity());
            }
        } else {
            log.warn("站长邀请状态变更 ===> 站长返利配置id为null，无可变更邀请状态站长");
        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

    private Set<Integer> getStationUserIds() {
        String rebateCity = SysConfigUtils.get(CommonSystemConfig.class).getRebateCity();  // 定时任务跑的返利地区
        String stationUserIdsStr = SysConfigUtils.get(CommonSystemConfig.class).getStationUserIds(); // 定时任务跑的站长id
        Set<Integer> userIdSet = null;
        if (Objects.nonNull(rebateCity)) {
            String[] cityArr = rebateCity.split("\\|");
            if (cityArr != null && cityArr.length > 0) {
                List<String> cityList = Arrays.asList(cityArr);
                userIdSet = stationUserService.getStationUserByCity(cityList);
            }
        } else {
            log.warn("配置定时返利地区为null");
        }
        if (Objects.nonNull(stationUserIdsStr) && stationUserIdsStr != "") {
            String[] stationUserIds = stationUserIdsStr.split("\\|");
            if (stationUserIds != null && stationUserIds.length > 0) {
                for (String idStr : stationUserIds) {
                    userIdSet.add(Integer.parseInt(idStr));
                }
            }
        } else {
            log.warn("配置定时返利站长id为null");
        }
        return userIdSet;

    }


    /**
     * 每月跑一次站长提现（这个估计有点艰难，如果超过两次的话，第三次提现会跨月）
     */
//    @Scheduled( fixedRate = 1000*60*1000)
    @RequestMapping("/rebate/execute")
    @Scheduled(cron = "01 59 23 11 * ?")
    public void extractScheduler() {
        String logPrefix = "###extractScheduler 每月跑一次站长提现（这个估计有点艰难，如果超过两次的话，第三次提现会跨月）";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        /**
         * 查询每个站长未返利的活动
         * 区活动，区分单次、多次，有记录不返利，无记录生成返利数据
         */
        Set<Integer> stationUserIds = getStationUserIds();
        // 活动
        if (stationUserIds == null || stationUserIds.size() <= 0) {
            log.warn("生成站长提现记录 ===> 查询所配置站长id为null");
        }

        Date nowDate = new Date();
        for (Integer stationUserId : stationUserIds) {
            StationUser stationUser = stationUserService.getUserById(stationUserId);
            if (Objects.isNull(stationUser)) {
                log.warn("生成站长提现记录 ===> 站长不存在，id:{}", stationUserId);
                continue;
            }

            //当前月活动当前月
            List<StationmasterActivity> activityList = stationmasterActivityDao.selectList(new QueryWrapper<StationmasterActivity>()
                    .like("start_time", format.format(nowDate)));
            ArrayList<Integer> activityIdlist = new ArrayList<>();
            if (!ParamUtil.isNullOrEmptyOrZero(activityList)) {
                for (StationmasterActivity activity : activityList) {
                    activityIdlist.add(activity.getId());
                }
            }
            //查询出所有活动的不同批次满足返利条件，未返利的 邀请记录，每个只取一条记录，主要目的是取到 活动id，返利次数，
            QueryWrapper<InviterInfo> wrapper = new QueryWrapper<>();
            wrapper.eq("inviter_id", stationUserId)
                    .eq("is_coupon", ReturnCouponType.REWIND.getCode())
                    .eq("extract_status", 0).groupBy("activity_id").groupBy("rebate_number");

            // 排除当月活动（当月活动不提现）
            if (!ParamUtil.isNullOrEmptyOrZero(activityIdlist)) {
                wrapper.notIn("activity_id", activityIdlist);
            }
            List<InviterInfo> inviterInfos = inviterInfoDao.selectList(wrapper);

            if (ParamUtil.isNullOrEmptyOrZero(inviterInfos)) {
                log.warn("生成站长提现记录 ===> 站长id：{}查无可提现邀请记录", stationUserId);
                continue;
            }

            for (InviterInfo inviterInfo : inviterInfos) {
                Integer activityId = inviterInfo.getActivityId();

                Integer rebateNumber = inviterInfo.getRebateNumber();
                //查询提现金额
                BigDecimal rebateMoney = inviterInfoService.getInviterRebateMoney(activityId, stationUserId, rebateNumber);
                if (Objects.nonNull(rebateMoney) && rebateMoney.doubleValue() > 0) {
                    StationExtract stationExtract = new StationExtract();
                    stationExtract.setStatus(ExtractType.NO_HANDLE.getCode());
                    stationExtract.setActivityId(activityId);
                    stationExtract.setPreTaxMoney(rebateMoney);
                    BigDecimal afterTaxExtractMoney = null;
                    double doub = rebateMoney.doubleValue();
                    if (doub > 800) {
                        BigDecimal bigD800 = new BigDecimal(800);
                        afterTaxExtractMoney = bigD800.add((rebateMoney.subtract(bigD800)).multiply(new BigDecimal(1 - 0.20)))
                                .setScale(2, BigDecimal.ROUND_HALF_UP);
                    } else {
                        afterTaxExtractMoney = rebateMoney;
                    }
                    stationExtract.setAfterTaxMoney(afterTaxExtractMoney);
                    stationExtract.setUtime(nowDate);
                    stationExtract.setCtime(nowDate);
                    stationExtract.setApplyTime(nowDate);
                    StationmasterCardBag stationmasterCardBag = stationmasterCardBagDao.selectOne(new QueryWrapper<StationmasterCardBag>().eq("station_id", stationUserId).
                            eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                            .orderByDesc("ctime"));
                    if (Objects.nonNull(stationmasterCardBag)) {
                        stationExtract.setOpeningBank(stationmasterCardBag.getOpeningBank());
                        stationExtract.setBankCardNumber(stationmasterCardBag.getBankCardNumber());
                    } else {  //如果站长 卡包 没录入信息（和定时任务一起上），则取提现记录的卡号、开户行
                        StationExtract oldSE = stationExtractDao.selectOne(new QueryWrapper<StationExtract>()
                                .eq("station_id", stationUserId)
                                .orderByDesc("ctime"));
                        if (Objects.nonNull(oldSE)) {
                            stationExtract.setOpeningBank(oldSE.getOpeningBank());
                            stationExtract.setBankCardNumber(oldSE.getBankCardNumber());
                        } else {
                            log.warn("生成站长提现记录 ===> 站长id:{}无银行卡信息，生成提现记录失败", stationUserId);
                            continue;
                        }
                    }

                    stationExtract.setName(stationUser.getName());
                    stationExtract.setStationId(stationUserId);
                    stationExtract.setRebateNumber(rebateNumber);
                    stationExtractDao.insert(stationExtract);
                    Integer id = stationExtract.getId();
                    if (id > 0) {
                        inviterInfoService.updateEtractStatus(activityId, stationUserId, rebateNumber, id);
                        log.warn("生成站长提现记录 ===> 站长id：{}，活动id，{}，返利次数 ：{}，已执行,提现id:{}", stationUserId, activityId, rebateNumber, id);
                    }

                }

            }

        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }

}
