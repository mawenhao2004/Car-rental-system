package com.r304.carrental.service;

import com.r304.carrental.domain.dto.NoticeItemView;
import com.r304.carrental.domain.dto.NoticeSaveRequest;
import com.r304.carrental.domain.dto.SystemStatusView;
import java.util.List;

public interface NoticeService {
    List<NoticeItemView> listLatestActive();

    List<NoticeItemView> listForAdmin();

    void saveNotice(NoticeSaveRequest request);

    void updateNoticeStatus(Long noticeId, String status);

    Integer getPortalNoticeDisplayLimit();

    void updatePortalNoticeDisplayLimit(Integer limit);

    String getTenantHomeVideoUrl();

    void updateTenantHomeVideoUrl(String videoUrl);

    String getSiteFaviconUrl();

    void updateSiteFaviconUrl(String faviconUrl);

    String getSiteBrandLogoUrl();

    void updateSiteBrandLogoUrl(String logoUrl);

    String getSystemIntroText();

    void updateSystemIntroText(String introText);

    SystemStatusView getSystemStatus();

    void updateSystemMaintenanceStatus(String status);
}
