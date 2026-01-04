package com.gizwits.lease.meituan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.RefundMeituanStatus;
import com.gizwits.lease.constant.RefundStatus;
import com.gizwits.lease.enums.SmsPlatform;
import com.gizwits.lease.meituan.dao.MeituanRefundChargeOrderDao;
import com.gizwits.lease.meituan.dao.MeituanRefundChargeOrderLogDao;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultFindDto;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrderLog;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.util.*;
import org.apache.commons.collections.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
@Service
public class MeituanRefundChargeOrderServiceImpl implements MeituanRefundChargeOrderService {

    private static Logger logger = LoggerFactory.getLogger(MeituanRefundChargeOrderServiceImpl.class);

    @Autowired
    private RedisService redisService;

    @Autowired
    private MeituanRefundChargeOrderDao meituanRefundChargeOrderDao;

    @Autowired
    private MeituanRefundChargeOrderLogDao meituanRefundChargeOrderLogDao;


    @Autowired
    private MeituanPushLogUtil meituanPushLogUtil;

    @Autowired
    private TradeWeixinService tradeWeixinService;


    @Autowired
    private MeituanRefundChargeOrderDao refundChargeOrderDao;

    /**
     * 插入线下退款日志
     *
     * @param log
     * @return
     */
    @Override
    public boolean insertOfflineRefundDatalog(MeituanRefundChargeOrderLog log) {
        return meituanRefundChargeOrderLogDao.insert(log) > 0;
    }

    /**
     * 定时任务 自动审核并提交退款
     */
    @Override
    public void automaticAuditRefundOrder() {
        SimpleDateFormat formatUtime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss
        logger.info("====自动审核处理退款开始===="+formatUtime.format(new Date()));
        //查询待审核，且可退款订单
        QueryWrapper<MeituanRefundChargeOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("apply_status", RefundStatus.APPLY.getCode())
                .eq("refundable",1)
                .isNotNull("refund_charge_order_no")
                .last("limit 5");
        List<MeituanRefundChargeOrder> list = meituanRefundChargeOrderDao.selectList(wrapper);
        if(!CommonUtil.isNullOrEmpty(list)) {
            for (MeituanRefundChargeOrder chargeOrder : list) {
                String lockId = redisService.generateLockId(MeituanRefundChargeOrder.class, chargeOrder.getId());
                boolean islock = redisService.lock(lockId, true);
                if (!islock) {
                    logger.error("自动审核申请退款，检测【Redis】 获取锁失败：{},跳出循环", lockId);
                    continue;
                } else {
                    if (RefundStatus.REFUNDED.getCode().equals(chargeOrder.getApplyStatus())
                            || RefundStatus.NO_PASS.getCode().equals(chargeOrder.getApplyStatus())) {
                        logger.error("自动审核申请退款,状态不匹配={},跳出循环", RefundStatus.get(chargeOrder.getApplyStatus()),lockId);
                        continue;
                    }

                    logger.info("订单=" + chargeOrder.getChargeOrderNo()
                            + "|用户ID=" + chargeOrder.getUserId()
                            + "|是否美团用户=" + (Objects.isNull(chargeOrder.getMtDriverId()) ? true : false)
                            + "|户名=" + chargeOrder.getCardName()
                            + "|银行编号=" + chargeOrder.getBankCode()
                            + "|银行名称=" + chargeOrder.getCardBank()
                    );
                    MeituanRefundChargeOrder resultchargeOrder=null;
                    if(Objects.nonNull(chargeOrder.getBankCode())){
                        chargeOrder.setApplyStatus(RefundStatus.PASS.getCode());
                        chargeOrder.setApplyStatusDesc(RefundStatus.PASS.getMsg());
                        int mtRefundstatus = RefundStatus.getMtrefundStatus(RefundStatus.PASS.getCode());
                        String mtRefundstatusDesc = RefundMeituanStatus.get(mtRefundstatus).getMsg();
                        chargeOrder.setRefundStatus(mtRefundstatus);
                        chargeOrder.setRefundStatusDesc(mtRefundstatusDesc);
                        chargeOrder.setSysUserName("系统审核提交");
                        chargeOrder.setApplyTime(new Date());
                        chargeOrder.updateById();
                        if (chargeOrder.getApplyStatus().equals(RefundStatus.PASS.getCode())) {
                            resultchargeOrder =  tradeWeixinService.offlineRefundmmpaysptrans(chargeOrder);
                        }
                        if(Objects.nonNull(resultchargeOrder)) {
                            if (Objects.nonNull(resultchargeOrder.getMtDriverId()) && Objects.nonNull(resultchargeOrder.getMtRefundNo())) {
                                //发送请求到美团推送
                                RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                                findDto.setMtDriverId(resultchargeOrder.getMtDriverId());
                                findDto.setRefundNo(resultchargeOrder.getMtRefundNo());
                                findDto.setTradeNo(resultchargeOrder.getTradeNo());
                                meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);

                            }
                        }
                    }else{
                        logger.info("未填写银行编号="+chargeOrder.getChargeOrderNo());
                        chargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                        chargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                        chargeOrder.setReason("未填写银行编号");
                        chargeOrder.setSysUserName("系统审核提交");
                        chargeOrder.setApplyTime(new Date());
                        chargeOrder.updateById();
                    }

                    //发送短信
                    //缓存判断，存储格式 标识+退款订单号  存储时间24小时
                    if(Objects.nonNull(resultchargeOrder)) {
                        if(Objects.nonNull(resultchargeOrder.getRefundChargeOrderNo())) {
                            String result = redisService.getRefundeResult(resultchargeOrder.getRefundChargeOrderNo());
                            if (Objects.isNull(result)) {
                                //如果为空，则短信已发送过期了，重新发送
                                try {
                                    String sendTxt = "";
                                    if (resultchargeOrder.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())) {
                                        //已退款
                                        sendTxt = "尊敬的" + resultchargeOrder.getCardName() + "用户：用户：您的退款申请已成功，感谢您对骑士换电的支持。";
                                    } else if (resultchargeOrder.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())) {
                                        //退款失败
                                        sendTxt = "尊敬的" + resultchargeOrder.getCardName() + "用户：您的退款申请失败，请您打开骑士换电App或小程序查询详细信息，查询方法：骑士换电-钱包-退款记录，感谢您对骑士换电的支持。";
                                    }
                                    if (sendTxt.length() > 3) {
                                        sendRefundResultToUser(resultchargeOrder.getUserMobile(), sendTxt);
                                    }
                                } catch (Exception e) {
                                    logger.info("短信发送失败|"
                                            + resultchargeOrder.getUserMobile()
                                            + "|" + resultchargeOrder.getCardName()
                                            + "|" + resultchargeOrder.getRefundChargeOrderNo()
                                    );

                                }
                            }
                        }
                    }
                }
            }
        }
        logger.info("====自动审核处理退款结束===="+formatUtime.format(new Date()));
    }

    /**
     * 定时任务 订单退款处理结果，查询昨日提交订单退款结果，并更正订单状态
     */
    @Override
    public void automaticQueryRefundOrderResult() {
        //查询待审核，且可退款订单
        SimpleDateFormat formatUtime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss

        logger.info("====自动查询退款结果开始===="+formatUtime.format(new Date()));
        Calendar fromDate = Calendar.getInstance();
        Calendar utimeDate = Calendar.getInstance();
        fromDate.add(Calendar.DATE, -1);//取24点
        utimeDate.add(Calendar.HOUR_OF_DAY, -1);//取24点


        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat sdfend = new SimpleDateFormat("yyyy-MM-dd 23:59:59");
        String startTime = sdf.format(fromDate.getTime());
        String endTime = sdfend.format(fromDate.getTime());
        String utime = formatUtime.format(utimeDate.getTime());
        logger.info("自动查询退款 startTime="+startTime+"|endTime="+endTime+"|utime="+utime);
        List<MeituanRefundChargeOrder> list = refundChargeOrderDao.findlistTo5(startTime,endTime,utime);

        if(!CommonUtil.isNullOrEmpty(list)) {
            for (MeituanRefundChargeOrder chargeOrder : list) {
                String lockId = redisService.generateLockId(MeituanRefundChargeOrder.class, chargeOrder.getId());
                boolean islock = redisService.lock(lockId, true);
                if (!islock) {
                    logger.error("定时查询退款结果，检测【Redis】 获取锁失败：{},跳出循环", lockId);
                    continue;
                } else {
                    if (RefundStatus.REFUNDED.getCode().equals(chargeOrder.getApplyStatus())
                            || RefundStatus.NO_PASS.getCode().equals(chargeOrder.getApplyStatus())) {
                        logger.error("定时查询退款结果，状态不匹配={},跳出循环", RefundStatus.get(chargeOrder.getApplyStatus()),lockId);
                        continue;
                    }

                    logger.info("订单=" + chargeOrder.getChargeOrderNo()
                            + "|用户ID=" + chargeOrder.getUserId()
                            + "|是否美团用户=" + (Objects.isNull(chargeOrder.getMtDriverId()) ? true : false)
                            + "|户名=" + chargeOrder.getCardName()
                            + "|银行编号=" + chargeOrder.getBankCode()
                            + "|银行名称=" + chargeOrder.getCardBank()
                    );
                    MeituanRefundChargeOrder refundChargeOrderResult = tradeWeixinService.queryOfflineRefundOrderResult(chargeOrder);
                    if(Objects.nonNull(refundChargeOrderResult)) {
                        if (Objects.nonNull(refundChargeOrderResult.getMtDriverId())&& Objects.nonNull(refundChargeOrderResult.getMtDriverId())) {
                            if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())) {
                                //发送请求到美团推送
                                RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                                findDto.setMtDriverId(chargeOrder.getMtDriverId());
                                findDto.setRefundNo(chargeOrder.getMtRefundNo());
                                findDto.setTradeNo(chargeOrder.getTradeNo());
                                meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
                            }
                        }
                    }

                    //发送短信
                    //缓存判断，存储格式 标识+退款订单号  存储时间24小时
                    if(Objects.nonNull(refundChargeOrderResult.getRefundChargeOrderNo())) {
                        String result = redisService.getRefundeResult(refundChargeOrderResult.getRefundChargeOrderNo());
                        if (Objects.isNull(result)) {
                            //如果为空，则短信已发送过期了，重新发送
                            try {
                                String sendTxt = "";
                                if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())){
                                    //已退款
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName()  +"用户：用户：您的退款申请已成功，感谢您对骑士换电的支持。";
                                }else if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())){
                                    //退款失败
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName() +"用户：您的退款申请失败，请您打开骑士换电App或小程序查询详细信息，查询方法：骑士换电-钱包-退款记录，感谢您对骑士换电的支持。";
                                }
                                if(sendTxt.length()>3) {
                                    sendRefundResultToUser(refundChargeOrderResult.getUserMobile(), sendTxt);
                                }
                            } catch (Exception e) {
                                logger.info("短信发送失败|"
                                        + refundChargeOrderResult.getUserMobile()
                                        + "|" + refundChargeOrderResult.getCardName()
                                        + "|" + refundChargeOrderResult.getRefundChargeOrderNo()
                                );

                            }
                        }
                    }
                }
            }
        }
        logger.info("====自动查询退款结果结束===="+formatUtime.format(new Date()));
    }

    /**
     * 线下退款-退款结果发送短信
     * @param mobileNum  发送的手机号
     * @param thawText   发送的内容
     */
    private void sendRefundResultToUser(String mobileNum,String thawText) {
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
        logger.info("线下退款短信发送：{}",thawText);
        //String thawText = "尊敬的"+ userName +"用户：您的退款申请有结果了，"+resaon+"，感谢您对骑士换电的支持。";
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

    /**
     * 定时任务 历史订单退款处理结果，查询 历史提交订单退款结果，并更正订单状态
     */
    @Override
    public void automaticQueryRefundOrderToCtimeResult() {
        SimpleDateFormat formatUtime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss
        logger.info("====自动查询历史订单退款结果开始===="+formatUtime.format(new Date()));
        Calendar utimeDate = Calendar.getInstance();
        utimeDate.add(Calendar.HOUR_OF_DAY, -1);//取24点
        //查询待审核，且可退款订单

        String utime = formatUtime.format(utimeDate.getTime());
        logger.info("自动查询历史订单退款 utime="+utime);
        List<MeituanRefundChargeOrder> list = refundChargeOrderDao.findlistCtimeTo5(utime);

        if(!CommonUtil.isNullOrEmpty(list)) {
            for (MeituanRefundChargeOrder chargeOrder : list) {
                String lockId = redisService.generateLockId(MeituanRefundChargeOrder.class, chargeOrder.getId());
                boolean islock = redisService.lock(lockId, true);
                if (!islock) {
                    logger.error("定时查询历史提交退款结果，检测【Redis】 获取锁失败：{},跳出循环", lockId);
                    continue;
                } else {
                    if (RefundStatus.REFUNDED.getCode().equals(chargeOrder.getApplyStatus())
                            || RefundStatus.NO_PASS.getCode().equals(chargeOrder.getApplyStatus())) {
                        logger.error("定时查询历史提交退款结果，状态不匹配={},跳出循环", RefundStatus.get(chargeOrder.getApplyStatus()),lockId);
                        continue;
                    }

                    logger.info("历史提交订单=" + chargeOrder.getChargeOrderNo()
                            + "|用户ID=" + chargeOrder.getUserId()
                            + "|是否美团用户=" + (Objects.isNull(chargeOrder.getMtDriverId()) ? true : false)
                            + "|户名=" + chargeOrder.getCardName()
                            + "|银行编号=" + chargeOrder.getBankCode()
                            + "|银行名称=" + chargeOrder.getCardBank()
                    );
                    MeituanRefundChargeOrder refundChargeOrderResult = tradeWeixinService.queryOfflineRefundOrderResult(chargeOrder);
                    if(Objects.nonNull(refundChargeOrderResult)) {
                        if (Objects.nonNull(refundChargeOrderResult.getMtDriverId())&& Objects.nonNull(refundChargeOrderResult.getMtDriverId())) {
                            if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())) {
                                //发送请求到美团推送
                                RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                                findDto.setMtDriverId(chargeOrder.getMtDriverId());
                                findDto.setRefundNo(chargeOrder.getMtRefundNo());
                                findDto.setTradeNo(chargeOrder.getTradeNo());
                                meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
                            }
                        }
                    }
                    //发送短信
                    //缓存判断，存储格式 标识+退款订单号  存储时间24小时
                    if(Objects.nonNull(refundChargeOrderResult.getRefundChargeOrderNo())) {
                        String result = redisService.getRefundeResult(refundChargeOrderResult.getRefundChargeOrderNo());
                        if (Objects.isNull(result)) {
                            //如果为空，则短信已发送过期了，重新发送
                            try {
                                String sendTxt = "";
                                if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())){
                                    //已退款
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName()  +"用户：用户：您的退款申请已成功，感谢您对骑士换电的支持。";
                                }else if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())){
                                    //退款失败
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName() +"用户：您的退款申请失败，请您打开骑士换电App或小程序查询详细信息，查询方法：骑士换电-钱包-退款记录，感谢您对骑士换电的支持。";
                                }
                                if(sendTxt.length()>3) {
                                    sendRefundResultToUser(refundChargeOrderResult.getUserMobile(), sendTxt);
                                }
                            } catch (Exception e) {
                                logger.info("短信发送失败|"
                                        + refundChargeOrderResult.getUserMobile()
                                        + "|" + refundChargeOrderResult.getCardName()
                                        + "|" + refundChargeOrderResult.getRefundChargeOrderNo()
                                );

                            }
                        }
                    }
                }
            }
        }
        logger.info("====自动查询历史订单退款结果结束===="+formatUtime.format(new Date()));
    }
}
