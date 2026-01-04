package com.gizwits.lease.deposit.job.week;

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
public class DepositWeekTest {

    @Autowired
    private DepositWeek depositWeek;

    @Test
    public void timingDepositWeekSta() {
        depositWeek.timingDepositWeekSta();
    }
}