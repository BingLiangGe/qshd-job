package com.gizwits.lease.deposit.job.day;

import com.gizwits.lease.JobApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;


@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration(classes = {JobApplication.class})
public class TimepackgeCardDayTest {

    @Autowired
    private TimepackgeCardDay timepackgeCardDay;

    @Test
    public void timingDepositDaySta() {
        timepackgeCardDay.timingDepositDaySta();
    }
}