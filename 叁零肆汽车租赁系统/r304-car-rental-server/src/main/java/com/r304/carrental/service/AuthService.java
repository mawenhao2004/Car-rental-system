package com.r304.carrental.service;

import com.r304.carrental.domain.dto.LoginUserView;

public interface AuthService {

    String sendSmsCode(String phone);

    String sendSmsCodeForReset(String phone);

    void resetPassword(String phone, String code, String newPassword);

    boolean phoneExists(String phone);

    LoginUserView loginWithPhone(String phone, String password);

    LoginUserView loginAdmin(String username, String password);

    LoginUserView registerWithPhone(String phone, String code, String password);

    LoginUserView submitRealName(Long userId, String realName, String idCard);
}
