package com.lottery.bootstrap;

import com.lottery.domain.lottery.service.ActivityPoolManager;
import com.lottery.infrastructure.config.ActivityPoolConfigLoader;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.lottery.api",
        "com.lottery.application",
        "com.lottery.infrastructure",
        "com.lottery.domain"
})
@MapperScan("com.lottery.infrastructure.persistence.mapper")
@EnableScheduling
public class LotteryApplication {

    private static final Logger log = LoggerFactory.getLogger(LotteryApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(LotteryApplication.class, args);
    }

    @Bean
    public ActivityPoolManager activityPoolManager() {
        return new ActivityPoolManager();
    }

    /**
     * 启动时加载所有进行中的活动到内存池
     */
    @Bean
    public CommandLineRunner loadActivityPools(ActivityPoolConfigLoader configLoader,
                                               ActivityPoolManager poolManager) {
        return args -> {
            log.info("Loading active activity pools...");
            configLoader.loadAllActivePools(poolManager);
            log.info("Activity pools loaded: {}", poolManager.poolCount());
        };
    }
}