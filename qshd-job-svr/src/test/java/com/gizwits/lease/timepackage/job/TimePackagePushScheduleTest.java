package com.gizwits.lease.timepackage.job;

import com.gizwits.lease.JobApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import static org.junit.Assert.*;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : TimePackagePushScheduleTest
 * @date :     2020/6/11 11:00
 * @description :
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration(classes = {JobApplication.class})
public class TimePackagePushScheduleTest {

    @Autowired
    TimePackagePushSchedule timePackagePushSchedule;
    @Test
    public void pushTimePackageExpire() {
        timePackagePushSchedule.pushTimePackageExpire();
    }

    @Test
    public void pushTimePackageExpire2() {
    }
}