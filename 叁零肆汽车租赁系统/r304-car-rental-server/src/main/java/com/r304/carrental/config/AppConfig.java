package com.r304.carrental.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AmapProperties.class, UploadProperties.class, RateLimitProperties.class, SmsProperties.class})
public class AppConfig {
}
