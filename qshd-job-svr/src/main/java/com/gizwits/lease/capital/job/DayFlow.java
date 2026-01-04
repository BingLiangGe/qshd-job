package com.gizwits.lease.capital.job;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.user.dao.CapitalFlowDao;
import com.gizwits.lease.user.entity.CapitalFlow;
import com.gizwits.lease.util.DateForFeeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
@RestController()
public class DayFlow {

    Logger log = LoggerFactory.getLogger(DayFlow.class);

    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    @Autowired
    private CapitalFlowDao capitalFlowDao;

    @Autowired
    private CompanyUserDao companyUserDao;


    @RequestMapping("/dayFlow")
    public void dayFlowManual() {
        dayFlow();
    }


    /**
     * 每天扣除自费或者企业用户月卡租金
     * 生成每日流水
     */
    //@Scheduled(fixedRate = 6000000L)
    @Scheduled(cron = "0 30 23 * * ? ") //每天凌晨11.30执行
    public void dayFlow(){
        String logPrefix = "###dayFlow 每天扣除自费或者企业用户月卡租金";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        List<TimePackageOrder> list = timePackageOrderDao.selectList(new QueryWrapper<TimePackageOrder>()
                .eq("status", OrderStatus.PAYED.getCode())
                .eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode())
                .ne("form_type", TimePackOrderFromType.COUPON.getType()));

        for(TimePackageOrder timePackageOrder : list){
            Integer userId = null;
            Integer enterpriseId = null;
            String name = null;
            //到期时间
//            Date validTime = timePackageOrder.getValidTime();
            //当前时间
//            Date nowDate = new Date();

//            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//            String ds1 = sdf.format(validTime);
//            String ds2 = sdf.format(nowDate);

            BigDecimal fee = null;
            //判断月卡是否是最后一天
//            if(ds1.equals(ds2)){
                fee = DateForFeeUtil.dateFee(timePackageOrder.getCity());
//            }
            //判断是否是企业用户
            //得到上一条流水记录
            CompanyUser companyUser = companyUserDao.selectOne(new QueryWrapper<CompanyUser>().eq("user_id",timePackageOrder.getUserId())
                    .eq("is_deleted",false));
            CapitalFlow capitalFlow = new CapitalFlow();
            if(Objects.nonNull(companyUser)){
                capitalFlow = capitalFlowDao.selectOne(new QueryWrapper<CapitalFlow>()
                        .eq("enterprise_id",companyUser.getCompanyId()).orderByDesc("ctime"));
                if(Objects.isNull(capitalFlow)){
                    capitalFlow = DateForFeeUtil.odCompany(companyUser.getCompanyId());
                }
                enterpriseId = capitalFlow.getEnterpriseId();
                name = capitalFlow.getName();
            }else{
                capitalFlow = capitalFlowDao.selectOne(new QueryWrapper<CapitalFlow>()
                        .eq("user_id",timePackageOrder.getUserId()).orderByDesc("ctime"));
                if(Objects.isNull(capitalFlow)){
                    capitalFlow = DateForFeeUtil.odUser(timePackageOrder.getUserId());
                }
                userId = capitalFlow.getUserId();
                name = capitalFlow.getName();
            }
            BigDecimal accountBalance = new BigDecimal(0);
            accountBalance = capitalFlow.getAccountBalance().subtract(fee);
            //添加一条新纪录
            CapitalFlow flow = new CapitalFlow();
            BeanUtils.copyProperties(accountBalance, flow);
            if(Objects.nonNull(enterpriseId)){
                flow.setEnterpriseId(enterpriseId);
            }
            if(Objects.nonNull(userId)){
                flow.setUserId(userId);
            }
            flow.setName(name);
            flow.setId(null);
            flow.setAccountBalance(accountBalance);
            flow.setCurrentAmount(fee);
            flow.setCtime(new Date());
            flow.setOldUsers(false);
            flow.setType(CapitalFlowType.USES_MONTHLY_RENT_DEDUCTION.getCode());
            flow.setStatus(1);
            capitalFlowDao.insert(flow);

        }
        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
    }



}
