package com.diarycircle.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoDefaultImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * In-memory Sa-Token DAO for zero-dependency local preview (without Redis).
 */
@Configuration
@Profile("local")
public class LocalSaTokenConfig {

    @Bean
    @Primary
    public SaTokenDao localMemorySaTokenDao() {
        return new SaTokenDaoDefaultImpl();
    }
}
