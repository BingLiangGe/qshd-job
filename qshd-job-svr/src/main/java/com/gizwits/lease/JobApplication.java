package com.gizwits.lease;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;


/**
 * 定时任务启动类
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/20 17:08
 **/
@EnableScheduling
@SpringBootApplication
@ComponentScan("com.gizwits")
@MapperScan(basePackages = {"com.gizwits.lease.*.dao"})
public class JobApplication {

	protected final static Logger logger = LoggerFactory.getLogger(JobApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(JobApplication.class, args);
		logger.info("骑士换电 - 定时任务启动成功...");
	}

}