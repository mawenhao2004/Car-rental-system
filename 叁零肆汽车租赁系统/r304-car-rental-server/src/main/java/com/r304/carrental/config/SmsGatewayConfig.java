package com.r304.carrental.config;

import com.r304.carrental.service.sms.AliyunSmsGateway;
import com.r304.carrental.service.sms.DemoSmsGateway;
import com.r304.carrental.service.sms.SmsGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SmsGatewayConfig {

    @Bean
    @ConditionalOnProperty(prefix = "r304.sms", name = "provider", havingValue = "aliyun")
    public SmsGateway aliyunSmsGateway(SmsProperties smsProperties) {
        return new AliyunSmsGateway(smsProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "r304.sms", name = "provider", havingValue = "demo", matchIfMissing = true)
    public SmsGateway demoSmsGateway() {
        return new DemoSmsGateway();
    }
}
