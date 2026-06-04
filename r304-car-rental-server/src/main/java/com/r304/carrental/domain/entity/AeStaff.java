package com.r304.carrental.domain.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AeStaff {
    private Long id;
    private Long storeId;
    private String username;
    private String passwordHash;
    private String loginToken;
    private LocalDateTime loginTokenExpiresAt;
    private Integer status;
}
