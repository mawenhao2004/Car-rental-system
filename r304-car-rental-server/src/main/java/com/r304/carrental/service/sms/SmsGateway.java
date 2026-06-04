package com.r304.carrental.service.sms;

/** 短信下发网关（演示 / 阿里云等） */
public interface SmsGateway {

    void sendVerificationCode(String phone, String code, SmsScene scene);
}
