package com.gizwits.lease.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.util.concurrent.Executors;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-02-25 18:04:49
 */
@SpringBootConfiguration
public class QshdJobConfig implements SchedulingConfigurer {

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {

        taskRegistrar.setScheduler(Executors.newScheduledThreadPool(30));
    }
}
