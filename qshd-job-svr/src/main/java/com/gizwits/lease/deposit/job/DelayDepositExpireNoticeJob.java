package com.gizwits.lease.deposit.job;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.message.entity.SysMessageUserPrivate;
import com.gizwits.lease.message.service.SysMessageUserPrivateService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.wallet.dao.UserDelayDepositRecordDao;
import com.gizwits.lease.wallet.dto.UserDelayDepositRecordDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 延押 到期 提醒 任务
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/06/28 11:37
 */
@Component
@RestController
public class DelayDepositExpireNoticeJob {
    Logger log = LoggerFactory.getLogger(DelayDepositExpireNoticeJob.class);

    @Autowired
    private UserDelayDepositRecordDao userDelayDepositRecordDao;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private SysMessageUserPrivateService sysMessageUserPrivateService;

    @Value("${spring.profiles.active}")
    private String profiles;

    @Autowired
    private CompanyUserService companyUserService;

    /**
     * 延押 到期 提醒
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/28 11:40
     * @return void
     **/
//    @Scheduled( fixedRate = 1000*60*60*99999999999L)//测试
    @Scheduled(cron = "0 0 8 * * *")
    public void delayDepositExpire(){
        String logPrefix = "###delayDepositExpire  延押到期提醒";
        log.info("{}    开始任务", logPrefix);
        long startTime = System.currentTimeMillis();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Calendar date = Calendar.getInstance();
        //开始时间为当天的0点
        String startTimeStr = dateFormat.format(date.getTime()) + " 00:00:00";

        //结束时间为3天后的零点
        date.add(Calendar.DATE, 2);//统计两天以内要到期的用户
        String endTimeStr = dateFormat.format(date.getTime()) + " 00:00:00";

        List<UserDelayDepositRecordDTO> recordList = userDelayDepositRecordDao.queryDelayDepositExpireList(startTimeStr, endTimeStr);
        log.info("{}    列表大小={}", logPrefix, (recordList==null?0:recordList.size()));
        if(CollectionUtils.isNotEmpty(recordList)){
            try {
                SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date date1 = dateFormat2.parse(startTimeStr);
                recordList.forEach(record -> {
                    //当天的0点与该延押记录的结束日期相差多少天
                    int day = DateUtil.dayDiff(date1, record.getEndTime());

                    //发送短信消息
                    this.sendSmsMsg(record.getUserId(), record.getMobile(), day);

                    //push消息
                    String pushMsg = "骑士您好，您的押金延期期限{$var}，请打开骑士换电App缴纳押金继续使用，谢谢您的支持！";
                    if(day <= 0){
                        pushMsg = pushMsg.replace("{$var}", "已过期");
                    }else{
                        pushMsg = pushMsg.replace("{$var}", "将于"+day+"天后过期");
                    }
                    SysMessageUserPrivate sysMessageUserPrivate=new SysMessageUserPrivate();
                    sysMessageUserPrivate.setUserId(record.getUserId());
                    sysMessageUserPrivate.setCtime(new Date());
                    sysMessageUserPrivate.setTitle("押金延期到期通知");
                    sysMessageUserPrivate.setContent(pushMsg);
                    sysMessageUserPrivate.setIsRead(0);
                    //这里写死了 boliwei 账户ID
                    sysMessageUserPrivate.setFormId(201145);
                    sysMessageUserPrivate.setFromName("系统消息");
                    sysMessageUserPrivateService.createPrivateMsg(sysMessageUserPrivate);

                    if (day <= 0) {
                        //已到期的【延押状态（0=有效， 1=过期）】
                        userDelayDepositRecordDao.updateStatus(record.getId(), 1);

                        //是否企业用户？
                        CompanyUser companyUser = companyUserService.getCompanyUser(record.getUserId());
                        if(companyUser!=null && companyUser.getDepositType() == 2){
                            //修改押金类型为延押
                            companyUser.setDepositType(0);
                            companyUser.updateById();
                        }
                    }
                });
            } catch (Exception e) {
                log.error(logPrefix+"  发生异常  ", e);
            }
        }
        log.info("{}  完成任务  耗时 {}/毫秒", logPrefix, (System.currentTimeMillis() - startTime));
    }


    /**
     * 发送短信通知
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/28 16:41
     * @param mobile
     * @param day
     * @return java.lang.String
     **/
    private void sendSmsMsg(Integer userId, String mobile, int day){
        String msgResult = mobile+"";
        if(StringUtils.isNotEmpty(mobile)){

            if("dev".equals(profiles)){
                //测试代码
                mobile = "15118050802";
            }

            //发送的手机号
            List<String> listMobile = new ArrayList<>();
            listMobile.add(mobile);

            //骑士您好，您的押金延期期限将于2天后过期，请打开骑士换电App缴纳押金继续使用，谢谢您的支持！
            //骑士您好，您的押金延期期限已过期，请打开骑士换电App缴纳押金继续使用，谢谢您的支持！

            //骑士您好，您的押金延期期限{$var}，请打开骑士换电App缴纳押金继续使用，谢谢您的支持！
            List<String> params = new ArrayList<>();
            if(day <= 0){
                params.add("已过期");
            }else{
                params.add("将于"+day+"天后过期");
            }

            //短信发送参数
            JSONObject sendMsgParamDTO = new JSONObject();
            sendMsgParamDTO.put("type", "8");//8=延押到期
            sendMsgParamDTO.put("mobileList", listMobile);
            sendMsgParamDTO.put("params", params);
            sendMsgParamDTO.put("source", "job_svr");
            //获取消息服务-短信发送接口地址
            String msgUrl = SysConfigUtils.get(CommonSystemConfig.class).getMessageServerHost();
            msgUrl += "/message-server/sendSmsMsg";
            log.info("###sendSmsMsg  发送短信消息至消息服务   入参 = "+JSONObject.toJSONString(sendMsgParamDTO));
            ResponseEntity<ResponseObject> sendResult= restTemplate.postForEntity(msgUrl, sendMsgParamDTO, ResponseObject.class);
            log.info("###sendSmsMsg  发送短信消息至消息服务   出参 = "+JSONObject.toJSONString(sendResult));
            if(sendResult!=null && sendResult.getBody() != null && "0".equals(sendResult.getBody().getCode())){
                //发送成功
                msgResult += "发送成功 ";
            }else{
                if(sendResult!=null && sendResult.getBody() != null){
                    msgResult += sendResult.getBody().getMessage();
                }else{
                    msgResult += "发送失败 ";
                }
            }
        }else{
            msgResult += "手机号码不存在、发送短信失败";
        }
        log.info("###sendSmsMsg  延押到期提醒  {}短信发送结果 = {}" ,userId, msgResult);
    }




    public static void main(String[] args) throws Exception{
//        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//
//        Date date1 = dateFormat.parse("2020-06-28 00:00:00");
//
//        Date date2 = dateFormat.parse("2020-06-29 00:00:00");
//
//        System.out.println(DateUtil.dayDiff(date1, date2));
    }

}
