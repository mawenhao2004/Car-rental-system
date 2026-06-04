package com.r304.carrental.domain.dto;

import lombok.Data;

@Data
public class AdminUserItemView {
    /** 租户用户 ae_user.id，或店员 ae_staff.id（与 accountKind 组合唯一） */
    private Long id;
    private String role;
    private String phone;
    private String nickname;
    private String realName;
    private String idCard;
    private String adminType;
    private Integer realNameStatus;
    private Integer status;
    /** user：租户账号；staff：店员（维护入口在门店管理） */
    private String accountKind;
    /** 店员所属门店，租户为 null */
    private Long storeId;
    private String storeName;
}
