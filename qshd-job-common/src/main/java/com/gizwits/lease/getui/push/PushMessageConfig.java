package com.gizwits.lease.getui.push;

import com.gexin.rp.sdk.http.IGtPush;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : PushMessageConfig
 * @date :     2020/6/3 16:43
 * @description : 消息推送配置
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class PushMessageConfig {
    protected final static String push_appId = "uuNBVLNDKO96YJKCDCZvj3";
    protected final static String push_appKey = "bE4X0aG6cf8EGxImmJTSSA";
    protected final static String push_masterSecret = "zWxJaIwZ5u8RJ63PrPT0y8";
    protected final static String push_host = "http://sdk.open.api.igexin.com/apiex.htm";
    //protected final static String push_host = "http://api.getui.com/apiex.htm";
    public final static int push_lenght = 1000;
    public static IGtPush push = new IGtPush(push_appKey, push_masterSecret);
}
