package com.r304.carrental.domain.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class NoticeItemView {
    private Long id;
    private String title;
    private String content;
    private String status;
    private Integer sortNo;
    private LocalDateTime publishTime;
}
