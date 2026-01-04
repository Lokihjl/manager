package com.hjl.manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.MultipartConfigElement;

@Configuration
public class FileUploadConfig {

    /**
     * 配置文件上传解析器
     * @return 文件上传解析器
     */
    @Bean
    public CommonsMultipartResolver multipartResolver() {
        CommonsMultipartResolver resolver = new CommonsMultipartResolver();
        // 设置最大上传文件大小为10MB
        resolver.setMaxUploadSize(10 * 1024 * 1024);
        // 设置最大上传单个文件大小为10MB
        resolver.setMaxUploadSizePerFile(10 * 1024 * 1024);
        // 设置默认编码
        resolver.setDefaultEncoding("UTF-8");
        return resolver;
    }
}


