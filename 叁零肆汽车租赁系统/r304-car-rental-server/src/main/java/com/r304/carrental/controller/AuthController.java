package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.config.UserAuthInterceptor;
import com.r304.carrental.domain.dto.LoginUserView;
import com.r304.carrental.domain.dto.AdminLoginRequest;
import com.r304.carrental.domain.dto.PhoneExistsRequest;
import com.r304.carrental.domain.dto.RealNameSubmitRequest;
import com.r304.carrental.domain.dto.SmsSendRequest;
import com.r304.carrental.domain.dto.StaffLoginRequest;
import com.r304.carrental.domain.dto.TenantLoginRequest;
import com.r304.carrental.domain.dto.TenantPasswordResetRequest;
import com.r304.carrental.domain.dto.TenantRegisterRequest;
import com.r304.carrental.domain.dto.StaffLoginView;
import com.r304.carrental.domain.dto.UserSession;
import com.r304.carrental.service.AuthService;
import com.r304.carrental.service.RateLimitService;
import com.r304.carrental.service.SmsResponseHelper;
import com.r304.carrental.service.StaffAuthService;
import com.r304.carrental.service.UserAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final StaffAuthService staffAuthService;
    private final UserAuthService userAuthService;
    private final RateLimitService rateLimitService;
    private final SmsResponseHelper smsResponseHelper;

    public AuthController(AuthService authService,
                          StaffAuthService staffAuthService,
                          UserAuthService userAuthService,
                          RateLimitService rateLimitService,
                          SmsResponseHelper smsResponseHelper) {
        this.authService = authService;
        this.staffAuthService = staffAuthService;
        this.userAuthService = userAuthService;
        this.rateLimitService = rateLimitService;
        this.smsResponseHelper = smsResponseHelper;
    }

    @PostMapping("/sms/send")
    public ApiResponse<Map<String, String>> sendSms(@Valid @RequestBody SmsSendRequest request,
                                                    HttpServletRequest httpRequest) {
        rateLimitService.checkAuthSms(httpRequest, request.phone());
        String code = authService.sendSmsCode(request.phone());
        return smsResponseHelper.buildSendResponse(code, false);
    }

    @PostMapping("/sms/send-for-reset")
    public ApiResponse<Map<String, String>> sendSmsForReset(@Valid @RequestBody SmsSendRequest request,
                                                            HttpServletRequest httpRequest) {
        rateLimitService.checkAuthSms(httpRequest, request.phone());
        rateLimitService.checkAuthReset(httpRequest);
        String code = authService.sendSmsCodeForReset(request.phone());
        return smsResponseHelper.buildSendResponse(code, true);
    }

    @PostMapping("/password-reset")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody TenantPasswordResetRequest request,
                                         HttpServletRequest httpRequest) {
        rateLimitService.checkAuthReset(httpRequest);
        rateLimitService.checkAuthSms(httpRequest, request.phone());
        authService.resetPassword(request.phone(), request.code(), request.newPassword());
        return ApiResponse.ok("密码已重置，请使用新密码登录", null);
    }

    @PostMapping("/phone-exists")
    public ApiResponse<Map<String, Boolean>> phoneExists(@Valid @RequestBody PhoneExistsRequest request,
                                                         HttpServletRequest httpRequest) {
        rateLimitService.checkAuthPhoneExists(httpRequest);
        boolean exists = authService.phoneExists(request.phone());
        return ApiResponse.ok(Map.of("exists", exists));
    }

    @PostMapping("/phone-login")
    public ApiResponse<LoginUserView> phoneLogin(@Valid @RequestBody TenantLoginRequest request,
                                                 HttpServletRequest httpRequest) {
        rateLimitService.checkAuthLogin(httpRequest, request.phone());
        LoginUserView loginUserView = authService.loginWithPhone(request.phone(), request.password());
        return ApiResponse.ok("登录成功", loginUserView);
    }

    @PostMapping("/admin-login")
    public ApiResponse<LoginUserView> adminLogin(@Valid @RequestBody AdminLoginRequest request,
                                               HttpServletRequest httpRequest) {
        rateLimitService.checkAuthLogin(httpRequest, request.username());
        LoginUserView loginUserView = authService.loginAdmin(request.username(), request.password());
        return ApiResponse.ok("登录成功", loginUserView);
    }

    @PostMapping("/phone-register")
    public ApiResponse<LoginUserView> phoneRegister(@Valid @RequestBody TenantRegisterRequest request,
                                                    HttpServletRequest httpRequest) {
        rateLimitService.checkAuthRegister(httpRequest);
        LoginUserView loginUserView = authService.registerWithPhone(
                request.phone(), request.code(), request.password());
        return ApiResponse.ok("注册成功", loginUserView);
    }

    @PostMapping("/real-name")
    public ApiResponse<LoginUserView> submitRealName(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session,
            @Valid @RequestBody RealNameSubmitRequest request) {
        LoginUserView loginUserView = authService.submitRealName(session.id(), request.realName(), request.idCard());
        return ApiResponse.ok("实名认证成功", loginUserView);
    }

    @PostMapping("/tenant-logout")
    public ApiResponse<Void> tenantLogout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractBearer(authorization);
        if (token != null) {
            userAuthService.logout(token);
        }
        return ApiResponse.ok("已退出登录", null);
    }

    @PostMapping("/admin-logout")
    public ApiResponse<Void> adminLogout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractBearer(authorization);
        if (token != null) {
            userAuthService.logout(token);
        }
        return ApiResponse.ok("已退出登录", null);
    }

    @PostMapping("/staff-login")
    public ApiResponse<StaffLoginView> staffLogin(@Valid @RequestBody StaffLoginRequest request,
                                                HttpServletRequest httpRequest) {
        rateLimitService.checkAuthLogin(httpRequest, request.username());
        StaffLoginView view = staffAuthService.login(request.username(), request.password());
        return ApiResponse.ok("登录成功", view);
    }

    @PostMapping("/staff-logout")
    public ApiResponse<Void> staffLogout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractBearer(authorization);
        if (token != null) {
            staffAuthService.logout(token);
        }
        return ApiResponse.ok("已退出登录", null);
    }

    private static String extractBearer(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            return null;
        }
        String h = authorization.trim();
        if (h.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return h.substring(7).trim();
        }
        return h;
    }
}
