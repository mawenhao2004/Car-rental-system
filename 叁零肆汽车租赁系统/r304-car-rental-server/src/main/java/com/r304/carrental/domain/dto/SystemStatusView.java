package com.r304.carrental.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SystemStatusView {
    private boolean maintenance;
    private String statusText;
    private String version;
    private String introText;
    /** 浏览器标签页 favicon 地址 */
    private String faviconUrl;
    /** 租客端页头 Logo 图片地址 */
    private String brandLogoUrl;
}
