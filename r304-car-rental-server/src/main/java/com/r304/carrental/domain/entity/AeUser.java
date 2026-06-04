package com.r304.carrental.domain.entity;

import lombok.Data;

@Data
public class AeUser {
    private Long id;
    private String role;
    private String adminType;
    private Long storeId;
    private String phone;
    private String nickname;
    private String realName;
    private Integer realNameStatus;
    private String idCard;
    private String passwordHash;
    private String loginToken;
    private java.time.LocalDateTime loginTokenExpiresAt;
    private java.time.LocalDateTime lastActiveTime;
    private String avatar;
    private Integer status;
}
