package com.r304.carrental.service.impl;

import com.r304.carrental.common.util.SiteAssetUrlNormalizer;
import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.domain.dto.NoticeItemView;
import com.r304.carrental.domain.dto.NoticeSaveRequest;
import com.r304.carrental.domain.dto.SystemStatusView;
import com.r304.carrental.repository.AeDictRepository;
import com.r304.carrental.repository.AeNoticeRepository;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.NoticeService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl implements NoticeService {
    private static final String NOTICE_STATUS_TYPE = "notice_status";
    private static final String PORTAL_NOTICE_LIMIT_TYPE = "portal_notice_limit";
    private static final String SYSTEM_MAINTENANCE_STATUS_TYPE = "system_maintenance_status";
    private static final String TENANT_HOME_VIDEO_URL_TYPE = "tenant_home_video_url";
    private static final String SITE_FAVICON_URL_TYPE = "site_favicon_url";
    private static final String SITE_BRAND_LOGO_URL_TYPE = "site_brand_logo_url";
    private static final String SYSTEM_INTRO_TEXT_TYPE = "system_intro_text";
    private static final int NOTICE_LIMIT_MIN = 5;
    private static final int NOTICE_LIMIT_MAX = 7;
    private static final int SYSTEM_INTRO_MAX_LENGTH = 10_000;
    private static final String LEGACY_SYSTEM_INTRO =
            "叁零肆租车系统覆盖租客下单、门店调度、派车与维保审批、异地还车协同、财务结算与运营看板，通过租客端、店员端、管理员端三端联动，形成实时可控的全流程租赁闭环。";
    private static final String DEFAULT_SYSTEM_INTRO =
            "叁零肆租车系统以“租客端、店员端、管理员端”三端协同为核心，覆盖在线选车下单、门店库存调度、"
                    + "异地还车分配、派车审批、维保上报与审核、财务结算、公告运营等关键业务环节。"
                    + "系统支持多角色权限隔离与实时数据同步，确保车辆状态、订单进度、审批结果、成本台账与运营看板保持一致，"
                    + "帮助团队在同一平台完成从获客转化到履约服务、从日常运营到管理决策的完整闭环。"
                    + "在用户体验层面，系统提供主题化界面、快速筛选、智能提示与流程引导，降低操作门槛；"
                    + "在管理层面，系统提供可配置的公告、系统简介、背景视频与关键参数，方便按阶段快速调整运营策略。";

    private final AeNoticeRepository aeNoticeRepository;
    private final AeDictRepository aeDictRepository;
    private final DictService dictService;
    private final String systemVersion;

    public NoticeServiceImpl(AeNoticeRepository aeNoticeRepository,
                             AeDictRepository aeDictRepository,
                             DictService dictService,
                             @Value("${r304.system.version:v0.0.1}") String systemVersion) {
        this.aeNoticeRepository = aeNoticeRepository;
        this.aeDictRepository = aeDictRepository;
        this.dictService = dictService;
        this.systemVersion = systemVersion;
    }

    @Override
    public List<NoticeItemView> listLatestActive() {
        int safeLimit = getPortalNoticeDisplayLimit();
        return aeNoticeRepository.findLatestActive(safeLimit);
    }

    @Override
    public List<NoticeItemView> listForAdmin() {
        return aeNoticeRepository.findAllForAdmin();
    }

    @Override
    public void saveNotice(NoticeSaveRequest request) {
        dictService.ensureDictValueExists(NOTICE_STATUS_TYPE, request.status());
        if (request.id() == null) {
            aeNoticeRepository.insertNotice(request);
            return;
        }
        aeNoticeRepository.updateNotice(request);
    }

    @Override
    public void updateNoticeStatus(Long noticeId, String status) {
        dictService.ensureDictValueExists(NOTICE_STATUS_TYPE, status);
        aeNoticeRepository.updateNoticeStatus(noticeId, status);
    }

    @Override
    public Integer getPortalNoticeDisplayLimit() {
        return aeDictRepository.findFirstByType(PORTAL_NOTICE_LIMIT_TYPE)
                .map(item -> item.getValue())
                .map(value -> {
                    try {
                        return Integer.parseInt(value);
                    } catch (NumberFormatException exception) {
                        return NOTICE_LIMIT_MIN;
                    }
                })
                .map(this::normalizeNoticeLimit)
                .orElse(NOTICE_LIMIT_MIN);
    }

    @Override
    public void updatePortalNoticeDisplayLimit(Integer limit) {
        int safeLimit = normalizeNoticeLimit(limit == null ? NOTICE_LIMIT_MIN : limit);
        int updatedCount = aeDictRepository.updateFirstValueByType(PORTAL_NOTICE_LIMIT_TYPE, String.valueOf(safeLimit));
        if (updatedCount == 0) {
            aeDictRepository.insertTypeValue(
                    PORTAL_NOTICE_LIMIT_TYPE,
                    "首页公告显示条数",
                    String.valueOf(safeLimit),
                    1,
                    "首页公告读取条数配置（范围 5-7）"
            );
        }
    }

    private int normalizeNoticeLimit(int value) {
        return Math.max(NOTICE_LIMIT_MIN, Math.min(value, NOTICE_LIMIT_MAX));
    }

    @Override
    public String getTenantHomeVideoUrl() {
        return aeDictRepository.findFirstByType(TENANT_HOME_VIDEO_URL_TYPE)
                .map(item -> item.getValue())
                .map(String::trim)
                .orElse("");
    }

    @Override
    public void updateTenantHomeVideoUrl(String videoUrl) {
        String safeValue = videoUrl == null ? "" : videoUrl.trim();
        if (safeValue.length() > 500) {
            throw new BusinessException("视频地址长度不能超过 500");
        }
        if (!safeValue.isEmpty()
                && !safeValue.startsWith("/")
                && !safeValue.startsWith("http://")
                && !safeValue.startsWith("https://")) {
            throw new BusinessException("视频地址仅支持 /、http://、https:// 开头");
        }
        int updatedCount = aeDictRepository.updateFirstValueByType(TENANT_HOME_VIDEO_URL_TYPE, safeValue);
        if (updatedCount == 0) {
            aeDictRepository.insertTypeValue(
                    TENANT_HOME_VIDEO_URL_TYPE,
                    "租户首页背景视频",
                    safeValue,
                    1,
                    "租户端首页背景视频 URL 配置"
            );
        }
    }

    @Override
    public String getSiteFaviconUrl() {
        return SiteAssetUrlNormalizer.normalize(
                aeDictRepository.findFirstByType(SITE_FAVICON_URL_TYPE)
                        .map(item -> item.getValue())
                        .orElse("")
        );
    }

    @Override
    public void updateSiteFaviconUrl(String faviconUrl) {
        String safeValue = SiteAssetUrlNormalizer.normalize(faviconUrl == null ? "" : faviconUrl);
        if (safeValue.length() > 500) {
            throw new BusinessException("网站图标地址长度不能超过 500");
        }
        if (!safeValue.isEmpty()
                && !safeValue.startsWith("/")
                && !safeValue.startsWith("http://")
                && !safeValue.startsWith("https://")) {
            throw new BusinessException("图标地址仅支持 /、http://、https:// 开头");
        }
        int updatedCount = aeDictRepository.updateFirstValueByType(SITE_FAVICON_URL_TYPE, safeValue);
        if (updatedCount == 0) {
            aeDictRepository.insertTypeValue(
                    SITE_FAVICON_URL_TYPE,
                    "网站标签页图标",
                    safeValue,
                    1,
                    "浏览器标签页左侧 favicon URL"
            );
        }
    }

    @Override
    public String getSiteBrandLogoUrl() {
        return SiteAssetUrlNormalizer.normalize(
                aeDictRepository.findFirstByType(SITE_BRAND_LOGO_URL_TYPE)
                        .map(item -> item.getValue())
                        .orElse("")
        );
    }

    @Override
    public void updateSiteBrandLogoUrl(String logoUrl) {
        String safeValue = SiteAssetUrlNormalizer.normalize(logoUrl == null ? "" : logoUrl);
        if (safeValue.length() > 500) {
            throw new BusinessException("页头 Logo 地址长度不能超过 500");
        }
        if (!safeValue.isEmpty()
                && !safeValue.startsWith("/")
                && !safeValue.startsWith("http://")
                && !safeValue.startsWith("https://")) {
            throw new BusinessException("Logo 地址仅支持 /、http://、https:// 开头");
        }
        int updatedCount = aeDictRepository.updateFirstValueByType(SITE_BRAND_LOGO_URL_TYPE, safeValue);
        if (updatedCount == 0) {
            aeDictRepository.insertTypeValue(
                    SITE_BRAND_LOGO_URL_TYPE,
                    "网站页头 Logo",
                    safeValue,
                    1,
                    "租客端页面左上角 Logo URL"
            );
        }
    }

    @Override
    public String getSystemIntroText() {
        String configured = aeDictRepository.findFirstByType(SYSTEM_INTRO_TEXT_TYPE)
                .map(item -> item.getValue())
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElse(DEFAULT_SYSTEM_INTRO);
        if (LEGACY_SYSTEM_INTRO.equals(configured)) {
            return DEFAULT_SYSTEM_INTRO;
        }
        return configured;
    }

    @Override
    public void updateSystemIntroText(String introText) {
        String safeValue = introText == null ? "" : introText.trim();
        if (safeValue.isEmpty()) {
            throw new BusinessException("系统简介不能为空");
        }
        if (safeValue.length() > SYSTEM_INTRO_MAX_LENGTH) {
            throw new BusinessException("系统简介长度不能超过 " + SYSTEM_INTRO_MAX_LENGTH);
        }
        int updatedCount = aeDictRepository.updateFirstValueByType(SYSTEM_INTRO_TEXT_TYPE, safeValue);
        if (updatedCount == 0) {
            aeDictRepository.insertTypeValue(
                    SYSTEM_INTRO_TEXT_TYPE,
                    "系统简介",
                    safeValue,
                    1,
                    "门户页系统简介文案"
            );
        }
    }

    @Override
    public SystemStatusView getSystemStatus() {
        String configuredValue = aeDictRepository.findFirstByType(SYSTEM_MAINTENANCE_STATUS_TYPE)
                .map(item -> item.getValue())
                .orElse("0");
        boolean maintenance = "1".equals(configuredValue);
        return new SystemStatusView(
                maintenance,
                maintenance ? "维护中" : "运行中",
                systemVersion,
                getSystemIntroText(),
                getSiteFaviconUrl(),
                getSiteBrandLogoUrl()
        );
    }

    @Override
    public void updateSystemMaintenanceStatus(String status) {
        if (!"0".equals(status) && !"1".equals(status)) {
            throw new BusinessException("系统维护状态仅支持 0 或 1");
        }
        int updatedCount = aeDictRepository.updateFirstValueByType(SYSTEM_MAINTENANCE_STATUS_TYPE, status);
        if (updatedCount == 0) {
            aeDictRepository.insertTypeValue(
                    SYSTEM_MAINTENANCE_STATUS_TYPE,
                    "系统维护状态",
                    status,
                    1,
                    "0-运行中,1-维护中"
            );
        }
    }
}
