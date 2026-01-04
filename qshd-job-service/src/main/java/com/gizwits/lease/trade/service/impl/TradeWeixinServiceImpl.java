package com.gizwits.lease.trade.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SignUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.RefundMeituanStatus;
import com.gizwits.lease.constant.RefundStatus;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.meituan.dao.MeituanRefundChargeOrderDao;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrderLog;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.IntegralUtil;
import com.gizwits.lease.util.WxUtil;
import com.gizwits.lease.utils.rsa.RsaECBEncrypUtuls;
import com.gizwits.lease.wallet.dao.UserWalletChargeOrderDao;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Created by zhl on 2017/6/30.
 */
@Service
public class TradeWeixinServiceImpl implements TradeWeixinService {

    private static Logger logger = LoggerFactory.getLogger("WEIXIN_LOGGER");

    @Autowired
    private UserWalletChargeOrderDao userWalletChargeOrderDao;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private TimePackageOrderDao timePackageOrderDao;

    @Autowired
    private MeituanRefundChargeOrderService meituanRefundChargeOrderService;

    @Autowired
    private MeituanRefundChargeOrderDao meituanRefundChargeOrderDao;

    /**
     * 线下退款 企业付款到银行卡
     *
     * @param meituanRefundChargeOrder
     * @return
     */
    @Override
    public MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder) {
        return this.offlineRefundmmpaysptrans(meituanRefundChargeOrder,null);
    }

    /**
     * 查询企业付款到银行卡到账结果
     *
     * @param meituanRefundChargeOrder
     */
    @Override
    public MeituanRefundChargeOrder queryOfflineRefundOrderResult(MeituanRefundChargeOrder meituanRefundChargeOrder) {
        SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
        meituanRefundChargeOrder = meituanRefundChargeOrderDao.selectById(meituanRefundChargeOrder.getId());
        if (Objects.isNull(meituanRefundChargeOrder)) {
            logger.error("查询企业付款到银行卡到账结果,请填写正确的退款订单号");
            return null;
        }
        if(CommonUtil.isNullOrEmpty(meituanRefundChargeOrder.getRefundChargeOrderNo())){
            logger.error("查询企业付款到银行卡到账结果,退款订单号不能为空={}",meituanRefundChargeOrder.getChargeOrderNo());
            return null;
        }
        if(meituanRefundChargeOrder.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())){
            logger.error("查询企业付款到银行卡到账结果,审批状态为={},无需处理"+meituanRefundChargeOrder.getChargeOrderNo());
            return null;
        }
        if(meituanRefundChargeOrder.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())){
            logger.error("查询企业付款到银行卡到账结果,审批状态为={}，无需处理",meituanRefundChargeOrder.getApplyStatusDesc());
            return null;
        }
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderDao.selectById(meituanRefundChargeOrder.getChargeOrderNo());
        if (Objects.isNull(userWalletChargeOrder)) {
            logger.error("查询企业付款到银行卡到账结果,未查到该笔订单支付信息={}"+meituanRefundChargeOrder.getChargeOrderNo());
            return null;
        }
        TimePackageOrder timePackageOrder = null;
        if (userWalletChargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {
            //月租，继续更新月卡信息
            timePackageOrder = timePackageOrderService.getTimePackageOrder(userWalletChargeOrder.getChargeOrderNo());
            if (Objects.isNull(timePackageOrder)) {
                logger.error("查询企业付款到银行卡到账结果,月卡不存在="+userWalletChargeOrder.getChargeOrderNo());
                return null;
            }
        }

        //线下退款，只使用深圳易电进行退款
        String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
        String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
        String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
        sysUserExt.setWxParenterId(mchId);
        sysUserExt.setWxPartnerSecret(partnerSecret);
        sysUserExt.setWxCertPath(wxCertPath);

        Map<String, String> resultMap = new HashMap<String, String>();
        Date refundTime = new Date();
        try {
            String result = executeQueryOfflineRefundResult(meituanRefundChargeOrder.getRefundChargeOrderNo(), sysUserExt);
            logger.info("====>>> 用户:{}，订单号：{}，查询企业付款结果:{}", meituanRefundChargeOrder.getUserId(), meituanRefundChargeOrder.getChargeOrderNo(), result);
            resultMap = WxUtil.parseXmlToMap(result);

            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) { //查询成功
                String wxreason = resultMap.get("reason");
                //再判断status状态
                /*代付订单状态：
                PROCESSING（处理中，如有明确失败，则返回额外失败原因；否则没有错误原因）
                SUCCESS（付款成功）
                FAILED（付款失败,需要替换付款单号重新发起付款）
                BANK_FAIL（银行退票，订单状态由付款成功流转至退票,退票时付款金额和手续费会自动退还）*/
                if("SUCCESS".equalsIgnoreCase(resultMap.get("status"))){
                    String reasons = Objects.nonNull(meituanRefundChargeOrder.getReason())? meituanRefundChargeOrder.getReason()+ "|":""
                            + resultMap.get("pay_succ_time")
                            + "线下付款成功"
                            + (wxreason.length() > 1 ? "|" + wxreason : "");
                    if(reasons.length()>64){
                        reasons = reasons.substring(0,64);
                    }

                    //更新退款订单信息
                    meituanRefundChargeOrder.setUtime(refundTime);
                    meituanRefundChargeOrder.setReason(reasons);
                    meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.SUCCESS.getCode());
                    meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.SUCCESS.getMsg());
                    meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                    meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                    meituanRefundChargeOrder.setApplyTime(refundTime);
                    meituanRefundChargeOrder.setApplyStatus(RefundStatus.REFUNDED.getCode());
                    meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.REFUNDED.getMsg());
                    meituanRefundChargeOrderDao.updateById(meituanRefundChargeOrder);
                    //更新基础订单信息
                    userWalletChargeOrder.setResultCode(resultMap.get("status"));
                    userWalletChargeOrder.setRemake(reasons);
                    userWalletChargeOrderDao.updateById(userWalletChargeOrder);
                    if (Objects.nonNull(timePackageOrder)) {
                        timePackageOrder.setRefundTime(refundTime);
                        timePackageOrder.setPreOrderNo(reasons);
                        timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                        timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                        timePackageOrderDao.updateById(timePackageOrder);
                    }
                }else if("PROCESSING".equalsIgnoreCase(resultMap.get("status"))){
                    //订单处理中，不做任何处理
                    logger.error("线下退款返回处理中，系统不做处理");
                    meituanRefundChargeOrder.setUtime(refundTime);
                    meituanRefundChargeOrder.setReason("银行退款处理中,请稍后查看");
                    meituanRefundChargeOrderDao.updateById(meituanRefundChargeOrder);
                }else{
                    String reasons =  "付款失败";
                    if ("FAILED".equalsIgnoreCase(resultMap.get("status"))) {
                        reasons += ",请核查银行卡信息后重新发起付款";
                    } else if ("BANK_FAIL".equalsIgnoreCase(resultMap.get("status"))) {
                        reasons += ",银行退票,请核查银行卡信息后重新发起付款";
                    }
                    if(wxreason.length() > 1) {
                        reasons += "|"+wxreason;
                    }

                    if(reasons.length()>64){
                        reasons = reasons.substring(0,64);
                    }
                    //更新退款订单信息
                    meituanRefundChargeOrder.setUtime(refundTime);
                    meituanRefundChargeOrder.setReason(reasons);
                    meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.FAILED_RETRY.getCode());
                    meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.FAILED_RETRY.getMsg());
                    meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                    meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                    meituanRefundChargeOrder.setApplyTime(refundTime);
                    meituanRefundChargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                    meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                    meituanRefundChargeOrderDao.updateById(meituanRefundChargeOrder);
                    //更新基础订单信息
                    userWalletChargeOrder.setResultCode(resultMap.get("status"));
                    userWalletChargeOrder.setRemake(reasons);
                    userWalletChargeOrderDao.updateById(userWalletChargeOrder);
                    if (Objects.nonNull(timePackageOrder)) {
                        timePackageOrder.setRefundTime(refundTime);
                        timePackageOrder.setPreOrderNo(reasons);
                        timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                        timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                        timePackageOrderDao.updateById(timePackageOrder);
                    }
                }

            } else {
                //请求失败，更新退款失败原因
                meituanRefundChargeOrder.setReason(resultMap.get("err_code_des"));
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.FAILED_RETRY.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.FAILED_RETRY.getMsg());
                meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                meituanRefundChargeOrder.setApplyTime(refundTime);
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                meituanRefundChargeOrderDao.updateById(meituanRefundChargeOrder);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return meituanRefundChargeOrder;
    }

    /**
     * 线下退款 企业付款到银行卡
     *
     * @param meituanRefundChargeOrder
     * @param refundFee
     * @return
     */
    public MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder, BigDecimal refundFee) {
        SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
        meituanRefundChargeOrder = meituanRefundChargeOrderDao.selectById(meituanRefundChargeOrder.getId());
        if(Objects.isNull(meituanRefundChargeOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_NOT_EXIT_ERROR);
        }
        UserWalletChargeOrder userWalletChargeOrder= userWalletChargeOrderDao.selectById(meituanRefundChargeOrder.getChargeOrderNo());
        if(Objects.isNull(userWalletChargeOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_TRADENO_NOT_EXIT_ERROR);
        }
        TimePackageOrder timePackageOrder = null;
        if (userWalletChargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {
            //月租，继续更新月卡信息
            timePackageOrder = timePackageOrderService.getTimePackageOrder(userWalletChargeOrder.getChargeOrderNo());
            if(Objects.isNull(timePackageOrder)){
                LeaseException.throwSystemException(LeaseExceEnums.DONT_TIME_PACKAGE_ORDER);
            }
        }
        //生成的公钥路径
        String rsaPemPath = SysConfigUtils.get(CommonSystemConfig.class).getOfflineRefundPublicPem();
        //线下退款，只使用深圳易电进行退款
        String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
        String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
        String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
        sysUserExt.setWxParenterId(mchId);
        sysUserExt.setWxPartnerSecret(partnerSecret);
        sysUserExt.setWxCertPath(wxCertPath);
        Map<String, String> resultMap = new HashMap<String, String>();
        Date refundTime = new Date();
        try {
            String result = executeOfflineRefund(meituanRefundChargeOrder, refundFee, sysUserExt);
            logger.info("====>>> 用户:{}，订单号：{}，执行企业付款结果:{}", meituanRefundChargeOrder.getUserId(), meituanRefundChargeOrder.getChargeOrderNo(), result);
            resultMap = WxUtil.parseXmlToMap(result);
            userWalletChargeOrder.setResultCode(resultMap.get("result_code"));
            userWalletChargeOrder.setRefundTime(refundTime);
            String reason = resultMap.get("err_code_des");
            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) { //成功
                BigDecimal amount = new BigDecimal(resultMap.get("amount")).divide(BigDecimal.valueOf(100));//付款金额
                String paymentNo = resultMap.get("payment_no");//微信企业付款单号
                BigDecimal cmmsAmt =  new BigDecimal(resultMap.get("cmms_amt")).divide(BigDecimal.valueOf(100));//手续费
                String returnMsg = "金额："+amount+"|手续费："+cmmsAmt+"|"+reason;
                //记录日志
                MeituanRefundChargeOrderLog refundChargeOrderLog = new MeituanRefundChargeOrderLog();
                refundChargeOrderLog.setCtime(refundTime);
                refundChargeOrderLog.setChargeOrderNo(meituanRefundChargeOrder.getChargeOrderNo());
                refundChargeOrderLog.setRefundChargeOrderNo(meituanRefundChargeOrder.getRefundChargeOrderNo());
                refundChargeOrderLog.setResultCode(resultMap.get("result_code"));
                refundChargeOrderLog.setRefundValue(amount);
                refundChargeOrderLog.setErrCodeDes(reason);
                refundChargeOrderLog.setCmmsAmt(cmmsAmt);
                refundChargeOrderLog.setPaymentNo(paymentNo);
                refundChargeOrderLog.setInfo(JSONObject.toJSONString(resultMap));
                //先插入日志
                meituanRefundChargeOrderService.insertOfflineRefundDatalog(refundChargeOrderLog);
                //更新退款订单信息
                meituanRefundChargeOrder.setReason(returnMsg);
                meituanRefundChargeOrder.setPaymentNo(paymentNo);
                meituanRefundChargeOrder.setCmmsAmt(cmmsAmt);
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.INITIATED.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.INITIATED.getMsg());
                meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                meituanRefundChargeOrder.setApplyTime(refundTime);
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.PASS.getMsg());
                meituanRefundChargeOrder.setRefundValue(amount);
                meituanRefundChargeOrderDao.updateById(meituanRefundChargeOrder);
                //更新基础订单信息
                userWalletChargeOrder.setRefundFee(amount.doubleValue());
                userWalletChargeOrder.setResultCode(resultMap.get("result_code"));
                userWalletChargeOrder.setReason(reason);
                userWalletChargeOrder.setRemake(returnMsg);
                userWalletChargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
                userWalletChargeOrderDao.updateById(userWalletChargeOrder);
                if(Objects.nonNull(timePackageOrder)){
                    if(Objects.isNull(refundFee)){
                        timePackageOrder.setRefundFee(meituanRefundChargeOrder.getRefundValue());
                    }else{
                        timePackageOrder.setRefundFee(refundFee);
                    }
                    timePackageOrder.setRefundTime(refundTime);
                    timePackageOrder.setPreOrderNo(returnMsg);
                    timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    timePackageOrderDao.updateById(timePackageOrder);
                    try {
                        //添加押金流水记录
                        DateForFeeUtil.createFlow(2, 2, 2, 1,
                                new BigDecimal(0), amount, meituanRefundChargeOrder.getUserId(),
                                CapitalFlowType.MONTHLY_RENT_REFUND.getCode(), false, 1);

                        //添加押金扣除积分
                        IntegralUtil.createIntegralRecords(StrategyKey.RENT_WITHDRAWAL.getCode(), meituanRefundChargeOrder.getUserId(), -amount.intValue());
                    }catch (Exception ex){
                        logger.error("线下退款押金流水或积分记录失败");
                        logger.error("{}",ex);
                    }
                }else{
                    try {
                    //添加租金流水记录
                    DateForFeeUtil.createFlow(2,2,2,1,
                            new BigDecimal(0),amount,meituanRefundChargeOrder.getUserId(),
                            CapitalFlowType.DEPOSIT_REFUND.getCode(),false,1);

                    //添加扣除积分
                    IntegralUtil.createIntegralRecords(StrategyKey.RETIREMENT.getCode(),meituanRefundChargeOrder.getUserId(),-amount.intValue());
                    }catch (Exception ex){
                        logger.error("线下退款租金流水或积分记录失败");
                        logger.error("{}",ex);
                    }
                }

            }else{
                BigDecimal amount = new BigDecimal(resultMap.get("amount")).divide(BigDecimal.valueOf(100));//付款金额
                String paymentNo = resultMap.get("payment_no");//微信企业付款单号
                //记录日志
                MeituanRefundChargeOrderLog refundChargeOrderLog = new MeituanRefundChargeOrderLog();
                refundChargeOrderLog.setCtime(refundTime);
                refundChargeOrderLog.setChargeOrderNo(meituanRefundChargeOrder.getChargeOrderNo());
                refundChargeOrderLog.setRefundChargeOrderNo(meituanRefundChargeOrder.getRefundChargeOrderNo());
                refundChargeOrderLog.setResultCode(resultMap.get("result_code"));
                refundChargeOrderLog.setRefundValue(amount);
                refundChargeOrderLog.setErrCodeDes(reason);
                refundChargeOrderLog.setPaymentNo(paymentNo);
                refundChargeOrderLog.setInfo(JSONObject.toJSONString(resultMap));
                //先插入日志
                meituanRefundChargeOrderService.insertOfflineRefundDatalog(refundChargeOrderLog);
                //请求失败，更新退款失败原因
                meituanRefundChargeOrder.setReason(reason);
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.FAILED_RETRY.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.FAILED_RETRY.getMsg());
                meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                meituanRefundChargeOrder.setApplyTime(refundTime);
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                meituanRefundChargeOrderDao.updateById(meituanRefundChargeOrder);
                //更新基础订单信息
                if(Objects.isNull(refundFee)){
                    userWalletChargeOrder.setRefundFee(meituanRefundChargeOrder.getRefundValue().doubleValue());
                }else{
                    userWalletChargeOrder.setRefundFee(refundFee.doubleValue());
                }
                userWalletChargeOrder.setResultCode(resultMap.get("result_code"));
                userWalletChargeOrder.setReason(reason);
                userWalletChargeOrder.setRemake(reason);
                userWalletChargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
                userWalletChargeOrderDao.updateById(userWalletChargeOrder);
                if(Objects.nonNull(timePackageOrder)){
                    if(Objects.isNull(refundFee)){
                        timePackageOrder.setRefundFee(meituanRefundChargeOrder.getRefundValue());
                    }else{
                        timePackageOrder.setRefundFee(refundFee);
                    }
                    timePackageOrder.setRefundTime(refundTime);
                    timePackageOrder.setPreOrderNo(reason);
                    timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    timePackageOrderDao.updateById(timePackageOrder);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return meituanRefundChargeOrder;
    }

    /**
     * 企业付款到银行卡API
     * @param meituanRefundChargeOrder
     * @param refundFee
     * @param sysUserExt
     * @return
     * @throws Exception
     */
    private String executeOfflineRefund(MeituanRefundChargeOrder meituanRefundChargeOrder, BigDecimal refundFee, SysUserExt sysUserExt) throws Exception {
        Integer totalFee = (int) Math.round((meituanRefundChargeOrder.getRefundValue().doubleValue() * 100));
        //如果有传退款金额，这取退款金额，反之取总额
        if(Objects.nonNull(refundFee)){
            totalFee = (int) Math.round((refundFee.doubleValue() * 100));
        }
        //生成的公钥路径
        String rsaPemPath = SysConfigUtils.get(CommonSystemConfig.class).getOfflineRefundPublicPem();
        //商户企业付款单号
        String mch_id = sysUserExt.getWxParenterId().trim();
        String partner_trade_no = meituanRefundChargeOrder.getRefundChargeOrderNo().trim();
        String nonce_str = System.currentTimeMillis() + "";
        String bank_code = meituanRefundChargeOrder.getBankCode().trim();
        String enc_bank_no = meituanRefundChargeOrder.getCardNum().trim();
        String enc_true_name = meituanRefundChargeOrder.getCardName().trim();
        String desc = meituanRefundChargeOrder.getRefundDesc().trim();

        try {
            logger.warn("线下退款,退款单号={},银行卡={},姓名={},银行编号={}", partner_trade_no,enc_bank_no, enc_true_name,bank_code);
            // 对银行账号进行加密
            enc_bank_no = RsaECBEncrypUtuls.getRSA(enc_bank_no, rsaPemPath);// 并转为base64格式

            enc_true_name = RsaECBEncrypUtuls.getRSA(enc_true_name, rsaPemPath); // 对银行账户名加密并转为base64

        } catch (Exception e1) {
            e1.printStackTrace();
        }

        SortedMap<String, String> packageParams = new TreeMap<>();
        packageParams.put("mch_id", mch_id);
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("partner_trade_no", partner_trade_no);
        packageParams.put("enc_bank_no",enc_bank_no);//收款方银行卡号
        packageParams.put("enc_true_name",enc_true_name);//收款方用户名
        packageParams.put("bank_code",bank_code);//收款方开户行
        packageParams.put("amount", totalFee.toString());//付款金额
        packageParams.put("desc", desc);//付款说明 企业付款到银行卡付款说明,即订单备注
        //System.out.println("签名内容=\r\n"+packageParams.toString());
        String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<mch_id>" + mch_id + "</mch_id>" +
                "<amount>" + totalFee + "</amount>" +
                "<bank_code>" + bank_code + "</bank_code>" +
                "<desc>" + desc + "</desc>" +
                "<enc_bank_no>" + enc_bank_no + "</enc_bank_no>" +
                "<enc_true_name>" + enc_true_name + "</enc_true_name>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<partner_trade_no>" + partner_trade_no + "</partner_trade_no>" +
                "<sign>" + sign + "</sign>" +
                "</xml>";
        //System.out.println("xml=>\r\n"+postDataXML);
        String wxCertPath = sysUserExt.getWxCertPath();
        if (StringUtils.isBlank(wxCertPath)) {
            wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getWxCertDirectoryPath().trim();
        }
        //wxCertPath="D:/data/Files/apiclient_cert.p12";
        //String result=httpClientResultGetPublicKey(sysUserExt);
        String result = HttpUtil.executeBySslPost("https://api.mch.weixin.qq.com/mmpaysptrans/pay_bank"
                , postDataXML
                , wxCertPath, mch_id);

        if (ParamUtil.isNullOrEmptyOrZero(result)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        }
        return result;
    }

    private String executeQueryOfflineRefundResult(String refundOrderNo, SysUserExt sysUserExt) throws Exception {

        String mchId = sysUserExt.getWxParenterId().trim();
        //商户企业付款单号
        String partner_trade_no = refundOrderNo.trim();
        String nonce_str = System.currentTimeMillis() + "";
        SortedMap<String, String> packageParams = new TreeMap<>();
        packageParams.put("mch_id", mchId);
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("partner_trade_no", partner_trade_no);
        //System.out.println("签名内容=\r\n"+packageParams.toString());
        String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<mch_id>" + mchId + "</mch_id>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<partner_trade_no>" + partner_trade_no + "</partner_trade_no>" +
                "<sign>" + sign + "</sign>" +
                "</xml>";
        //System.out.println("xml=>\r\n" + postDataXML);

        String wxCertPath = sysUserExt.getWxCertPath();
        if (StringUtils.isBlank(wxCertPath)) {
            wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getWxCertDirectoryPath().trim();
        }
        //wxCertPath = "D:/data/Files/apiclient_cert.p12";
        //String result=httpClientResultGetPublicKey(sysUserExt);
        String result = HttpUtil.executeBySslPost("https://api.mch.weixin.qq.com/mmpaysptrans/query_bank"
                , postDataXML
                , wxCertPath, mchId);

        if (ParamUtil.isNullOrEmptyOrZero(result)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        }
        return result;
    }
}
