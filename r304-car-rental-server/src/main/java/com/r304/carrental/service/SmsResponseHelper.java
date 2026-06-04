package com.r304.carrental.service;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.SmsProperties;
import java.util.Collections;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SmsResponseHelper {

    private final SmsProperties smsProperties;

    public SmsResponseHelper(SmsProperties smsProperties) {
        this.smsProperties = smsProperties;
    }

    public ApiResponse<Map<String, String>> buildSendResponse(String code, boolean resetFlow) {
        if (smsProperties.isDemoProvider() && smsProperties.isExposeDemoCode()) {
            String message = resetFlow
                    ? "演示模式：重置验证码已生成（真实环境由短信网关下发）"
                    : "演示模式：验证码已生成（真实环境由短信网关下发，不在接口返回）";
            return ApiResponse.ok(message, Map.of("demoCode", code));
        }
        String message = resetFlow ? "验证码已发送，请查收短信" : "验证码已发送，请查收短信";
        return ApiResponse.ok(message, Collections.emptyMap());
    }
}
