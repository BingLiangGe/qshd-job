package com.gizwits.lease.base.config;

import com.gizwits.lease.base.MySqlInjector;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @Author 胡剑波（Bruce）
 * @Date  2020/06/15 13:49
 **/
@Configuration
public class MyBaseMapperConfig {

    /**
     *
     * 自定义sql注入配置
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/15 13:54
     * @return com.gizwits.lease.base.MySqlInjector
     **/
    @Bean
    public MySqlInjector sqlInjector() {
        return new MySqlInjector();
    }
}
