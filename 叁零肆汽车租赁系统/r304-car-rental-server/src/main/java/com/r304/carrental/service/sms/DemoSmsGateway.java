package com.r304.carrental.service.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DemoSmsGateway implements SmsGateway {

    private static final Logger log = LoggerFactory.getLogger(DemoSmsGateway.class);

    @Override
    public void sendVerificationCode(String phone, String code, SmsScene scene) {
        log.info("[演示短信] scene={} phone={} code={} （未调用真实网关）", scene, maskPhone(phone), code);
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "***";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
