package com.hjl.manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 主应用程序类，Spring Boot应用的入口点
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.hjl.manager")
public class JavaManagerApplication {

    public static void main(String[] args) {
        // 设置系统属性，确保UTF-8编码
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("sun.jnu.encoding", "UTF-8");
        
        // 启动Spring Boot应用
        SpringApplication.run(JavaManagerApplication.class, args);
    }
}

