package com.gizwits.lease.leasecar.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.leasecar.dao.LeaseCarContractDao;
import com.gizwits.lease.leasecar.dao.LeaseCarContractOverdueRecordDao;
import com.gizwits.lease.leasecar.dao.LeaseCarModelDao;
import com.gizwits.lease.leasecar.entity.LeaseCarContract;
import com.gizwits.lease.leasecar.entity.LeaseCarContractOverdueRecord;
import com.gizwits.lease.leasecar.entity.LeaseCarModel;
import com.gizwits.lease.message.entity.SysMessageUserPrivate;
import com.gizwits.lease.message.service.SysMessageUserPrivateService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.DateUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 车电逾期通知
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/08/13 15:32
 */
@Component
@RestController
public class LeaseCarOverdueNotice {

    Logger log = LoggerFactory.getLogger(LeaseCarOverdueNotice.class);

    @Autowired
    private LeaseCarContractDao leaseCarContractDao;

    @Autowired
    private LeaseCarModelDao leaseCarModelDao;

    @Autowired
    private LeaseCarContractOverdueRecordDao leaseCarContractOverdueRecordDao;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private UserDao userDao;

    @Autowired
    private SysMessageUserPrivateService sysMessageUserPrivateService;


    @RequestMapping("/overdueNoticeTest")
    public void overdueNoticeTest(String pwd)throws Exception {
        log.info("###overdueNoticeTest 手动触发  pwd = "+pwd);
        if("qshd@2020".equals(pwd)){
            overdueNotice();
        }else{
            log.info("###overdueNoticeTest 手动触发失败、密码不对");
        }
    }

    /**
     * 车电租赁逾期统计
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/07/09 14:58
     * @return void
     **/
    @Scheduled(cron = "0 5 0 * * ?")
    public void overdueNotice() throws Exception{
        String logPrefix = "###overdueNotice 车电租赁逾期统计  ";
        log.info("{} 开始", logPrefix);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar date = Calendar.getInstance();
        String curDateStr = dateFormat.format(date.getTime());
        Date curDate = dateFormat.parse(curDateStr);

        //查询租赁开始日期距今已有28天的租赁合同
        date.add(Calendar.DATE, -28);
        String startDateStr = dateFormat.format(date.getTime());

        //获取 服务中 的车电合同
        QueryWrapper<LeaseCarContract> queryLeaseCarContract = new QueryWrapper<>();
        //状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）
        queryLeaseCarContract.eq("status", 1);
        queryLeaseCarContract.lt("start_date", startDateStr);
        List<LeaseCarContract> contractList = leaseCarContractDao.selectList(queryLeaseCarContract);
        log.info("{} 服务中 的车电合同数据大小 = {}", logPrefix, (contractList==null?0:contractList.size()));
        if(CollectionUtils.isNotEmpty(contractList)){
            contractList.forEach( contract -> {
                try {
                    Date endDate = dateFormat.parse(contract.getEndDate());

                    boolean ifOoverdue = Boolean.FALSE;
                    if( curDate.after(endDate) ){
                        //已逾期的
                        ifOoverdue = Boolean.TRUE;
                    }

                    //当前时间与 结束时间相差几天
                    int day = DateUtil.dayDiff(curDate, endDate);

                    //发送短信消息
                    this.sendSmsMsg(contract.getUserId(), day, ifOoverdue);

                    //发送push消息
                    String pushMsg = "骑士您好，您的车电租赁合同{$var}，请打开骑士换电App缴纳租金继续使用，谢谢您的支持！";
                    if(ifOoverdue){
                        //已逾期
                        pushMsg = pushMsg.replace("{$var}", "已逾期"+day+"天");

                    }else{
                        if(day == 0){
                            pushMsg = pushMsg.replace("{$var}", "将于今天后到期、到期后将会产生逾期费用");
                        }else{
                            pushMsg = pushMsg.replace("{$var}", "将于"+day+"天后到期、到期后将会产生逾期费用");
                        }
                    }
                    SysMessageUserPrivate sysMessageUserPrivate=new SysMessageUserPrivate();
                    sysMessageUserPrivate.setUserId(contract.getUserId());
                    sysMessageUserPrivate.setCtime(new Date());
                    sysMessageUserPrivate.setTitle("车电租赁逾期通知");
                    sysMessageUserPrivate.setContent(pushMsg);
                    sysMessageUserPrivate.setIsRead(0);
                    //这里写死了 boliwei 账户ID
                    sysMessageUserPrivate.setFormId(201145);
                    sysMessageUserPrivate.setFromName("系统消息");
                    sysMessageUserPrivateService.createPrivateMsg(sysMessageUserPrivate);

                    if( ifOoverdue ){
                        //已逾期、增加逾期记录

                        //检查当天是否已有记录
                        String queryStartTime = sdf.format(new Date())+" 00:00:00";
                        String queryEndTime = sdf.format(new Date())+" 23:59:59";
                        QueryWrapper<LeaseCarContractOverdueRecord> overdueRecordQueryWrapper = new QueryWrapper<>();
                        overdueRecordQueryWrapper.eq("contract_no", contract.getContractNo());
                        overdueRecordQueryWrapper.ge("ctime", queryStartTime);
                        overdueRecordQueryWrapper.le("ctime", queryEndTime);
                        Integer count = leaseCarContractOverdueRecordDao.selectCount(overdueRecordQueryWrapper);
                        if( count == 0){
                            LeaseCarModel car = leaseCarModelDao.selectById(contract.getCarId());

                            //修改逾期记录
                            contract.setOverdueDays(contract.getOverdueDays() + 1);
                            contract.setOverdueAmount(contract.getOverdueAmount().add(car.getOverdueAmount()));
                            contract.setUtime(new Date());
                            leaseCarContractDao.updateById(contract);

                            //记录逾期记录
                            LeaseCarContractOverdueRecord record = new LeaseCarContractOverdueRecord();
                            record.setContractNo(contract.getContractNo());
                            record.setUserId(contract.getUserId());
                            record.setOverdueAmount(car.getOverdueAmount());
                            record.setCtime(new Date());
                            record.setIsDeleted(0);
                            leaseCarContractOverdueRecordDao.insert(record);
                        }else{
                            log.error("{} 已存在逾期记录、跳过 合同信息 = {}", logPrefix, JSONObject.toJSONString(contract));
                        }
                    }

                } catch (Exception e) {
                    log.error("{} 处理即将逾期记录  异常 合同信息 = {}", logPrefix, JSONObject.toJSONString(contract));
                }
            });
        }
    }




    /**
     * 发送短信通知
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/13 17:02
     * @param userId
     * @param day
     * @param ifOoverdue true 已逾期， false 即将即将逾期
     * @return void
     **/
    private void sendSmsMsg(Integer userId, int day, boolean ifOoverdue){
        User user = userDao.selectById(userId);
        if(user==null){
            log.info("###sendSmsMsg  车电租赁逾期提醒  userId = {}, 用户不存在", userId);
            return;
        }
        String mobile = user.getMobile();

        String msgResult = mobile+"";
        if(StringUtils.isNotEmpty(mobile)){

            //发送的手机号
            List<String> listMobile = new ArrayList<>();
            listMobile.add(mobile);

            //13 = 已逾期
            //骑士您好，您的车电租赁合同{$var}，请打开骑士换电App缴纳租金继续使用，谢谢您的支持

            //12 = 即将到期
            //骑士您好，您的车电租赁合同{$var}、到期后将会产生逾期费用，请打开骑士换电App缴纳租金继续使用，谢谢您的支持

            //短信类型
            int smsType = 0;

            //设置短信变量
            List<String> params = new ArrayList<>();
            if(ifOoverdue){
                params.add("已逾期"+day+"天");
                smsType = 13;

            }else{
                if( day == 0 ){
                    params.add("将于今天后到期");
                }else{
                    params.add("将于"+day+"天后到期");
                }
                smsType = 12;
            }

            //短信发送参数
            JSONObject sendMsgParamDTO = new JSONObject();
            sendMsgParamDTO.put("type", smsType);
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
        log.info("###sendSmsMsg  车电租赁逾期提醒  userId = {}  短信发送结果 = {}" ,userId, msgResult);
    }

    public static void main(String[] args) throws  Exception{
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");

        String aa = "20200701";
        Date date1 = dateFormat.parse(aa);

        Calendar date = Calendar.getInstance();
        date.setTime(date1);

        //查询租赁开始日期距今已有28天的租赁合同
        date.add(Calendar.DATE, 31);

        String startDateStr = dateFormat.format(date.getTime());

        System.out.println(startDateStr);
    }
}
