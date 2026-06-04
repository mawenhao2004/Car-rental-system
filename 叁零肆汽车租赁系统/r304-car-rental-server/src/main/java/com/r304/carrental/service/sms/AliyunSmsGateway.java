package com.r304.carrental.service.sms;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.profile.DefaultProfile;
import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.config.SmsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AliyunSmsGateway implements SmsGateway {

    private static final Logger log = LoggerFactory.getLogger(AliyunSmsGateway.class);
    private static final String REGION = "cn-hangzhou";

    private final SmsProperties smsProperties;

    public AliyunSmsGateway(SmsProperties smsProperties) {
        this.smsProperties = smsProperties;
    }

    @Override
    public void sendVerificationCode(String phone, String code, SmsScene scene) {
        SmsProperties.Aliyun cfg = smsProperties.getAliyun();
        validateConfig(cfg);
        try {
            DefaultProfile profile = DefaultProfile.getProfile(
                    REGION,
                    cfg.getAccessKeyId(),
                    cfg.getAccessKeySecret()
            );
            IAcsClient client = new DefaultAcsClient(profile);
            SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(phone);
            request.setSignName(cfg.getSignName());
            request.setTemplateCode(cfg.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
            SendSmsResponse response = client.getAcsResponse(request);
            String bizCode = response.getCode();
            if (!"OK".equalsIgnoreCase(bizCode)) {
                log.warn("Aliyun SMS failed scene={} phone={} code={} message={}",
                        scene, phone, bizCode, response.getMessage());
                throw new BusinessException("短信发送失败：" + response.getMessage());
            }
            log.info("Aliyun SMS sent scene={} phone={}", scene, phone);
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Aliyun SMS error scene={} phone={}", scene, phone, ex);
            throw new BusinessException("短信发送失败，请稍后重试");
        }
    }

    private static void validateConfig(SmsProperties.Aliyun cfg) {
        if (cfg.getAccessKeyId() == null || cfg.getAccessKeyId().isBlank()) {
            throw new BusinessException("短信服务未配置：r304.sms.aliyun.access-key-id");
        }
        if (cfg.getAccessKeySecret() == null || cfg.getAccessKeySecret().isBlank()) {
            throw new BusinessException("短信服务未配置：r304.sms.aliyun.access-key-secret");
        }
        if (cfg.getSignName() == null || cfg.getSignName().isBlank()) {
            throw new BusinessException("短信服务未配置：r304.sms.aliyun.sign-name");
        }
        if (cfg.getTemplateCode() == null || cfg.getTemplateCode().isBlank()) {
            throw new BusinessException("短信服务未配置：r304.sms.aliyun.template-code");
        }
    }
}
