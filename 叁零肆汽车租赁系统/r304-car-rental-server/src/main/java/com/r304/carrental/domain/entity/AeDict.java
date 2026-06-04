package com.r304.carrental.domain.entity;

import lombok.Data;

@Data
public class AeDict {
    private Long id;
    private String type;
    private String label;
    private String value;
    private Integer sortNo;
    private String remark;
}
