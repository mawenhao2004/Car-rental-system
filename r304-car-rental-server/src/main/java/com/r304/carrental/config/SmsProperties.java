package com.r304.carrental.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 短信网关配置。
 * <p>
 * provider=demo：仅服务端生成验证码（开发/答辩演示），可通过 expose-demo-code 在接口中返回验证码。<br>
 * provider=aliyun：调用阿里云短信，验证码不会出现在接口响应中。
 */
@ConfigurationProperties(prefix = "r304.sms")
public class SmsProperties {

    /** demo | aliyun */
    private String provider = "demo";

    /** 仅 provider=demo 时建议为 true；生产环境务必 false */
    private boolean exposeDemoCode = true;

    private Aliyun aliyun = new Aliyun();

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public boolean isExposeDemoCode() {
        return exposeDemoCode;
    }

    public void setExposeDemoCode(boolean exposeDemoCode) {
        this.exposeDemoCode = exposeDemoCode;
    }

    public boolean isDemoProvider() {
        return provider == null || provider.isBlank() || "demo".equalsIgnoreCase(provider.trim());
    }

    public boolean isAliyunProvider() {
        return "aliyun".equalsIgnoreCase(provider == null ? "" : provider.trim());
    }

    public Aliyun getAliyun() {
        return aliyun;
    }

    public void setAliyun(Aliyun aliyun) {
        this.aliyun = aliyun;
    }

    public static class Aliyun {
        /** 阿里云 AccessKey ID（建议使用 RAM 子账号，仅授予短信权限） */
        private String accessKeyId = "";
        /** 阿里云 AccessKey Secret */
        private String accessKeySecret = "";
        /** 短信签名，需在控制台审核通过，如「叁零肆租车」 */
        private String signName = "";
        /**
         * 验证码模板 CODE，模板内容示例：您的验证码为${code}，5分钟内有效。
         * 注册与找回密码可共用同一模板。
         */
        private String templateCode = "";

        public String getAccessKeyId() {
            return accessKeyId;
        }

        public void setAccessKeyId(String accessKeyId) {
            this.accessKeyId = accessKeyId;
        }

        public String getAccessKeySecret() {
            return accessKeySecret;
        }

        public void setAccessKeySecret(String accessKeySecret) {
            this.accessKeySecret = accessKeySecret;
        }

        public String getSignName() {
            return signName;
        }

        public void setSignName(String signName) {
            this.signName = signName;
        }

        public String getTemplateCode() {
            return templateCode;
        }

        public void setTemplateCode(String templateCode) {
            this.templateCode = templateCode;
        }
    }
}
