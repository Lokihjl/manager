package com.hjl.manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码配置类，提供密码编码�? */
@Configuration
public class PasswordConfig {

    /**
     * 配置密码编码器
     * @return BCryptPasswordEncoder实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // 使用BCryptPasswordEncoder加密密码，匹配数据库中的密码格式
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }
}


