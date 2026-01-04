package com.gizwits.lease.getui.push;

import com.alibaba.fastjson.JSONObject;
import com.gexin.rp.sdk.base.IPushResult;
import com.gexin.rp.sdk.base.impl.ListMessage;
import com.gexin.rp.sdk.base.impl.Target;
import com.gexin.rp.sdk.base.payload.APNPayload;
import com.gexin.rp.sdk.base.payload.MultiMedia;
import com.gexin.rp.sdk.base.payload.VoIPPayload;
import com.gexin.rp.sdk.exceptions.RequestException;
import com.gexin.rp.sdk.template.NotificationTemplate;
import com.gexin.rp.sdk.template.style.Style0;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.gizwits.lease.getui.push.PushMessageConfig.*;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : PushMessageToList
 * @date :     2020/6/3 11:02
 * @description : 获取taskid，对批量用户推送消息相关
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class PushMessageToList {
    private static APNPayload getAPNPayload(String title,String text,String logoUrl) {
        APNPayload payload = new APNPayload();
        //在已有数字基础上加1显示，设置为-1时，在已有数字上减1显示，设置为数字时，显示指定数字
        payload.setAutoBadge("+1");
        payload.setContentAvailable(0);//推送直接带有透传数据
        //ios 12.0 以上可以使用 Dictionary 类型的 sound
        payload.setSound("default");

        //payload.setCategory("$由客户端定义");//在客户端通知栏触发特定的action和button显示
        //payload.addCustomMsg("由客户自定义消息key", "由客户自定义消息value");//增加自定义的数据,Key-Value形式

        //简单模式APNPayload.SimpleMsg
        //payload.setAlertMsg(new APNPayload.SimpleAlertMsg(title));
        payload.setAlertMsg(getDictionaryAlertMsg(title,text,logoUrl));  //字典模式使用APNPayload.DictionaryAlertMsg

        //设置语音播报类型，int类型，0.不可用 1.播放body 2.播放自定义文本
        payload.setVoicePlayType(1);
        //设置语音播报内容，String类型，非必须参数，用户自定义播放内容，仅在voicePlayMessage=2时生效
        //注：当"定义类型"=2, "定义内容"为空时则忽略不播放
        payload.setVoicePlayMessage(text);
        if(Objects.nonNull(logoUrl)) {
            // 添加多媒体资源
            payload.addMultiMedia(new MultiMedia().setResType(MultiMedia.MediaType.pic)
                    .setResUrl(logoUrl)
                    .setOnlyWifi(false));
        }
        return payload;
    }

    private static APNPayload.DictionaryAlertMsg getDictionaryAlertMsg(String title,String text,String logoUrl) {
        APNPayload.DictionaryAlertMsg alertMsg = new APNPayload.DictionaryAlertMsg();
        alertMsg.setBody(text);
        alertMsg.setActionLocKey("显示关闭和查看两个按钮的消息");
        /*alertMsg.setLocKey("loc-key1");
        alertMsg.addLocArg("loc-ary1");*/
        alertMsg.setLaunchImage(logoUrl);
        // iOS8.2以上版本支持
        alertMsg.setTitle(title);
        alertMsg.setTitleLocKey(title);
        alertMsg.addTitleLocArg(title);
        return alertMsg;
    }

    /**
     * 暂未使用
     * 需要使用iOS语音传输，请使用VoIPPayload代替APNPayload
     * @return
     */
    @Deprecated
    private static VoIPPayload getVoIPPayload() {
        VoIPPayload payload = new VoIPPayload();
        JSONObject jo = new JSONObject();
        jo.put("key1", "value1");
        payload.setVoIPPayload(jo.toString());
        return payload;
    }

    private static NotificationTemplate getNotificationTemplate(String title,String text,String content,String logoUrl) {
        NotificationTemplate template = new NotificationTemplate();
        // 设置APPID与APPKEY
        template.setAppId(push_appId);
        template.setAppkey(push_appKey);

        Style0 style = new Style0();
        // 设置通知栏标题与内容
        style.setTitle(title);
        style.setText(text);
        // 配置通知栏图标
        style.setLogo("icon.png");
        // 配置通知栏网络图标
        if(Objects.nonNull(logoUrl)){
            style.setLogoUrl(logoUrl);
        }

        // 设置通知是否响铃，震动，或者可清除
        style.setRing(true);
        style.setVibrate(true);
        style.setClearable(true);
        //style.setChannel("通知渠道id");
        //style.setChannelName("通知渠道名称");
        style.setChannelLevel(3); //设置通知渠道重要性
        template.setStyle(style);

        template.setTransmissionType(1);  // 透传消息接受方式设置，1：立即启动APP，2：客户端收到消息后需要自行处理
        if(Objects.nonNull(content)){
            template.setTransmissionContent(content);
        }

        //iOS通知样式设置 详见【推送模板说明】iOS通知样式设置
        APNPayload apnPayload =getAPNPayload(title,text,logoUrl);
        template.setAPNInfo(apnPayload);
        return template;
    }

    /**
     * 用于在推送时去查找对应的message
     * @return
     */
    private static String getContentId(String title,String text,String content,String logoUrl) {
        return push.getContentId(getListMessage( title, text, content, logoUrl));
    }
    private static ListMessage getListMessage(String title,String text,String content,String logoUrl) {
        NotificationTemplate template = getNotificationTemplate( title, text, content, logoUrl);
        ListMessage message = new ListMessage();
        message.setData(template);
        // 设置消息离线，并设置离线时间
        message.setOffline(true);
        // 离线有效时间，单位为毫秒，可选
        message.setOfflineExpireTime(24 * 1000 * 3600);
        message.setPushNetWorkType(0);//判断客户端是否wifi环境下推送。1为仅在wifi环境下推送，0为不限制网络环境，默认不限
        // APNs下发策略；1: 个推通道优先，在线经个推通道下发，离线经APNs下发(默认);2: 在离线只经APNs下发;3: 在离线只经个推通道下发;4: 优先经APNs下发，失败后经个推通道下发;
        message.setStrategyJson("{\"default\":4,\"ios\":4,\"st\":4}");
        return message;
    }
    /**
     * 按指定大小，分隔集合，将集合按规定个数分为n个部分
     *
     * @param list
     * @param len
     * @return
     */
    private static <T> List<List<T>> splitList(List<T> list, int len) {
        if (list == null || list.size() == 0 || len < 1) {
            return null;
        }
        //返回结果
        List<List<T>> result = new ArrayList<List<T>>();
        //传入集合长度
        int size = list.size();
        //分隔后的集合个数
        int count = (size + len - 1) / len;
        for (int i = 0; i < count; i++) {
            List<T> subList = list.subList(i * len, ((i + 1) * len > size ? size : len * (i + 1)));
            result.add(subList);
        }
        return result;
    }

    private static List<List<Target>> splitTargets(List<String> clientIds,boolean isAlias){
        List<List<Target>> list =new ArrayList<>();
        if(clientIds.size()>push_lenght){
            List<List<String>> ids= splitList(clientIds,push_lenght);
            for (List<String> clients : ids){
                List<Target> targets = getTargets(clients,isAlias);
                if(Objects.nonNull(targets)) {
                    list.add(targets);
                }
            }
        }
        return list;
    }
    /**
     *
     * @param clientIds
     * @return
     */
    private static List<Target> getTargets(List<String> clientIds,boolean isAlias){
        if(clientIds.size()>push_lenght){
            return null;
        }
        List<Target> targets = new ArrayList();
        for (String cid :clientIds){
            Target target = new Target();
            target.setAppId(push_appId);
            if(isAlias){
                target.setAlias(cid);
            }else{
                target.setClientId(cid);
            }
            targets.add(target);
        }
        return targets;
    }
    /**
     * 批量推，群推模式，
     * @param clientIds  配置推送目标 群推用户的clienttid 单次群推 单次推送数量限制1000以内
     *                   如果是别名，则集合里面为user_id，如果非别名，则是设备ID
     * @param title    推送标题
     * @param text     推送文本内容
     * @param content  透传文本内容
     * @param logoUrl  推送通知右侧logo图
     * @param isAlias  是否别名方式推送， true则使用别名，false 则使用设备ID推送
     * @return   返回推送结果
     */
    public static IPushResult pushMessageToList(List<String> clientIds,String title,String text,String content,String logoUrl,boolean isAlias){
        // 配置返回每个用户返回用户状态，可选
        System.setProperty("gexin_pushList_needDetails", "true");
        // 配置返回每个别名及其对应cid的用户状态，可选
        // System.setProperty("gexin_pushList_needAliasDetails", "true");
        if(Objects.isNull(title)||Objects.isNull(text)){
            LeaseException.throwSystemException(LeaseExceEnums.MESSAGE_NOT_TATLE_OR_TEXT_ERROR);
        }

        NotificationTemplate template = getNotificationTemplate(title,text,content,logoUrl);

        ListMessage  message = new ListMessage ();
        message.setOffline(true);
        // 离线有效时间，单位为毫秒
        message.setOfflineExpireTime(24 * 3600 * 1000);
        message.setData(template);
        // 可选，1为wifi，0为不限制网络环境。根据手机处于的网络情况，决定是否下发
        message.setPushNetWorkType(0);
        // 厂商通道下发策略
        message.setStrategyJson("{\"default\":4,\"ios\":4,\"st\":4}");

        // taskId用于在推送时去查找对应的message
        String taskId = push.getContentId(message);
        IPushResult ret = null;
        try {
            if(clientIds.size()>push_lenght){
                List<List<Target>> targetlist = splitTargets(clientIds,isAlias);
                for (List<Target> targets:targetlist) {
                    ret = push.pushMessageToList(taskId, targets);
                }
            }else{
                List<Target> targets = getTargets(clientIds,isAlias);
                ret = push.pushMessageToList(taskId, targets);
            }

        } catch (RequestException e) {
            e.printStackTrace();
        }
        if (ret != null) {
            System.out.println(ret.getResponse().toString());
        } else {
            System.out.println("服务器响应异常");
        }
        return ret;
    }


    public static void main(String[] args) throws Exception {
        // 设置后，根据别名推送，会返回每个cid的推送结果
        List<String> cid =new ArrayList<>();
        //cid.add("1a3c7b8e5516f5278041e559e1ebfcb6");
        //cid.add("8176539619307e4cf73e8f52af19111b");//测试机 ios
        cid.add("8a27400c1aa83b3bc222f2511ae3e6c4");//测试机 ios  测试60418
        /*cid.add("40d8604d3c326d6245d13b11e50fb472");//Android
        cid.add("4328b030405ff79e18356e312e07bf40");//Android
        cid.add("8a27400c1aa83b3bc222f2511ae3e6c4");//ios*/
        String title = "测试调试";
        String text = "我是通知栏内容"+System.currentTimeMillis();
        String content = "我是透传内容"+System.currentTimeMillis();
        String logoUrl = "http://backend.qishiyidian.com/adimg/d8b60a6d07b446f3aed4a69dc5c4783e.png";
        pushMessageToList(cid,title,text,content,logoUrl,false);
    }
}
