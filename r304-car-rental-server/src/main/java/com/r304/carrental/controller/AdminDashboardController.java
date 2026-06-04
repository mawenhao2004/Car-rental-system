package com.r304.carrental.controller;

import com.r304.carrental.common.web.ApiResponse;
import com.r304.carrental.common.web.PageResult;
import com.r304.carrental.domain.dto.AdminDashboardView;
import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.dto.AdminBrandLogoOptionView;
import com.r304.carrental.domain.dto.AdminBrandLogoReplaceRequest;
import com.r304.carrental.domain.dto.AdminDispatchRequestCreateRequest;
import com.r304.carrental.domain.dto.AdminDispatchRequestItemView;
import com.r304.carrental.domain.dto.AdminDispatchRequestReviewRequest;
import com.r304.carrental.domain.dto.AdminMaintenanceRequestCreateRequest;
import com.r304.carrental.domain.dto.AdminMaintenanceRequestItemView;
import com.r304.carrental.domain.dto.AdminMaintenanceRequestReviewRequest;
import com.r304.carrental.domain.dto.AdminFinanceItemView;
import com.r304.carrental.domain.dto.AdminFinanceQuery;
import com.r304.carrental.domain.dto.AdminOrderItemView;
import com.r304.carrental.domain.dto.AdminOrderQuery;
import com.r304.carrental.domain.dto.AdminStoreSaveRequest;
import com.r304.carrental.domain.dto.AdminStoreCustomerItemView;
import com.r304.carrental.domain.dto.AdminStoreDetailView;
import com.r304.carrental.domain.dto.AdminStoreItemView;
import com.r304.carrental.domain.dto.AdminStoreBusinessLogItemView;
import com.r304.carrental.domain.dto.AdminStoreRevenueSummaryView;
import com.r304.carrental.domain.dto.AdminUserSaveRequest;
import com.r304.carrental.domain.dto.AdminUserItemView;
import com.r304.carrental.domain.dto.AdminRevenueTrendPointView;
import com.r304.carrental.domain.dto.AdminVehicleSaveRequest;
import com.r304.carrental.domain.dto.AdminVehicleItemView;
import com.r304.carrental.domain.dto.NoticeItemView;
import com.r304.carrental.domain.dto.NoticeSaveRequest;
import com.r304.carrental.domain.dto.VehicleCostItemView;
import com.r304.carrental.domain.dto.VehicleCostSaveRequest;
import com.r304.carrental.service.AdminDashboardService;
import com.r304.carrental.service.AdminDataScopeService;
import com.r304.carrental.domain.dto.FinanceImportResult;
import com.r304.carrental.service.FinanceExportService;
import com.r304.carrental.service.FinanceImportService;
import com.r304.carrental.service.NoticeService;
import com.r304.carrental.service.SiteFaviconStorageService;
import com.r304.carrental.service.TenantVideoStorageService;
import com.r304.carrental.service.StoreCloseService;
import com.r304.carrental.service.VehicleImageStorageService;
import com.r304.carrental.domain.dto.AdminStoreClosePreviewView;
import com.r304.carrental.domain.dto.AdminStoreCloseRequest;
import com.r304.carrental.common.exception.BusinessException;
import jakarta.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.r304.carrental.config.UserAuthInterceptor;
import com.r304.carrental.domain.dto.UserSession;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;
    private final AdminDataScopeService adminDataScopeService;
    private final FinanceExportService financeExportService;
    private final FinanceImportService financeImportService;
    private final NoticeService noticeService;
    private final VehicleImageStorageService vehicleImageStorageService;
    private final TenantVideoStorageService tenantVideoStorageService;
    private final SiteFaviconStorageService siteFaviconStorageService;
    private final StoreCloseService storeCloseService;

    public AdminDashboardController(AdminDashboardService adminDashboardService,
                                    AdminDataScopeService adminDataScopeService,
                                    FinanceExportService financeExportService,
                                    FinanceImportService financeImportService,
                                    NoticeService noticeService,
                                    VehicleImageStorageService vehicleImageStorageService,
                                    TenantVideoStorageService tenantVideoStorageService,
                                    SiteFaviconStorageService siteFaviconStorageService,
                                    StoreCloseService storeCloseService) {
        this.adminDashboardService = adminDashboardService;
        this.adminDataScopeService = adminDataScopeService;
        this.financeExportService = financeExportService;
        this.financeImportService = financeImportService;
        this.noticeService = noticeService;
        this.vehicleImageStorageService = vehicleImageStorageService;
        this.tenantVideoStorageService = tenantVideoStorageService;
        this.siteFaviconStorageService = siteFaviconStorageService;
        this.storeCloseService = storeCloseService;
    }

    private AdminDataScope resolveScope(UserSession session) {
        return adminDataScopeService.resolveScope(session.id());
    }

    @GetMapping
    public ApiResponse<AdminDashboardView> getDashboard(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.getDashboard(resolveScope(session)));
    }

    @GetMapping("/orders")
    public ApiResponse<PageResult<AdminOrderItemView>> listOrders(@RequestParam(required = false) String orderNo,
                                                                  @RequestParam(required = false) String customerPhone,
                                                                  @RequestParam(required = false) String orderStatus,
                                                                  @RequestParam(defaultValue = "1") int page,
                                                                  @RequestParam(defaultValue = "20") int pageSize,
                                                                  @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listOrders(
                new AdminOrderQuery(orderNo, customerPhone, orderStatus, null),
                resolveScope(session),
                page,
                pageSize
        ));
    }

    @GetMapping("/finances")
    public ApiResponse<PageResult<AdminFinanceItemView>> listFinances(@RequestParam(required = false) String orderNo,
                                                                     @RequestParam(required = false) String customerPhone,
                                                                     @RequestParam(required = false) String paymentMethod,
                                                                     @RequestParam(required = false) String depositStatus,
                                                                     @RequestParam(required = false) Long storeId,
                                                                     @RequestParam(defaultValue = "1") int page,
                                                                     @RequestParam(defaultValue = "20") int pageSize,
                                                                     @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listFinances(
                new AdminFinanceQuery(orderNo, customerPhone, paymentMethod, depositStatus, storeId),
                resolveScope(session),
                page,
                pageSize
        ));
    }

    @GetMapping("/finances/export")
    public ResponseEntity<byte[]> exportFinances(@RequestParam(required = false) List<Long> storeIds,
                                                 @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        AdminDataScope scope = resolveScope(session);
        List<Long> allowedStoreIds = normalizeExportStoreIds(storeIds, scope);
        ByteArrayOutputStream outputStream = financeExportService.exportFinanceWorkbook(allowedStoreIds);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=finance-export.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(outputStream.toByteArray());
    }

    private List<Long> normalizeExportStoreIds(List<Long> storeIds, AdminDataScope scope) {
        if (!scope.systemAdmin()) {
            return List.of(scope.storeId());
        }
        if (storeIds == null || storeIds.isEmpty()) {
            return List.of();
        }
        List<Long> cleaned = new ArrayList<>();
        for (Long id : storeIds) {
            if (id == null || id <= 0) {
                continue;
            }
            if (!cleaned.contains(id)) {
                cleaned.add(id);
            }
        }
        if (cleaned.isEmpty() && !storeIds.isEmpty()) {
            throw new BusinessException("导出门店参数无效");
        }
        return cleaned;
    }

    @PostMapping(value = "/finances/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<FinanceImportResult> importFinances(@RequestParam("file") MultipartFile file,
                                                           @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        if (file == null || file.isEmpty()) {
            return ApiResponse.failTyped("请上传 Excel 文件");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".xlsx")) {
            return ApiResponse.failTyped("仅支持 .xlsx 格式（请使用后台导出的文件）");
        }
        AdminDataScope scope = resolveScope(session);
        try {
            FinanceImportResult result = financeImportService.importFinanceWorkbook(file.getInputStream(), scope);
            return ApiResponse.ok(result);
        } catch (java.io.IOException e) {
            return ApiResponse.failTyped("读取上传文件失败");
        }
    }

    @GetMapping("/store-revenue")
    public ApiResponse<List<AdminStoreRevenueSummaryView>> listStoreRevenue(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listStoreRevenueSummary(resolveScope(session)));
    }

    @GetMapping("/stores/{storeId}/detail")
    public ApiResponse<AdminStoreDetailView> getStoreDetail(@PathVariable Long storeId,
                                                            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.getStoreDetail(storeId, resolveScope(session)));
    }

    @GetMapping("/trends/revenue")
    public ApiResponse<List<AdminRevenueTrendPointView>> listRevenueTrend(@RequestParam(defaultValue = "day") String granularity,
                                                                          @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listRevenueTrend(granularity, resolveScope(session)));
    }

    @GetMapping("/costs")
    public ApiResponse<List<VehicleCostItemView>> listVehicleCosts(@RequestParam(required = false) Long storeId,
                                                                    @RequestParam(required = false) String costType,
                                                                    @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listVehicleCosts(storeId, costType, resolveScope(session)));
    }

    @PostMapping("/costs")
    public ApiResponse<Void> saveVehicleCost(@Valid @RequestBody VehicleCostSaveRequest request,
                                             @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.saveVehicleCost(request, resolveScope(session));
        return ApiResponse.ok("成本记录保存成功");
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserItemView>> listUsers(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listUsers(resolveScope(session)));
    }

    @GetMapping("/store-users")
    public ApiResponse<List<AdminStoreCustomerItemView>> listStoreUsers(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listStoreCustomers(resolveScope(session)));
    }

    @GetMapping("/stores")
    public ApiResponse<List<AdminStoreItemView>> listStores(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listStores(resolveScope(session)));
    }

    @GetMapping("/stores/{storeId}/business-logs")
    public ApiResponse<List<AdminStoreBusinessLogItemView>> listStoreBusinessLogs(@PathVariable Long storeId,
                                                                                   @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listStoreBusinessLogs(storeId, resolveScope(session)));
    }

    @GetMapping("/vehicles")
    public ApiResponse<List<AdminVehicleItemView>> listVehicles(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listVehicles(resolveScope(session)));
    }

    @GetMapping("/dispatch-requests")
    public ApiResponse<List<AdminDispatchRequestItemView>> listDispatchRequests(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listDispatchRequests(resolveScope(session)));
    }

    @PostMapping("/dispatch-requests")
    public ApiResponse<Void> createDispatchRequest(@Valid @RequestBody AdminDispatchRequestCreateRequest request,
                                                   @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.createDispatchRequest(request, resolveScope(session));
        return ApiResponse.ok("派车申请已提交");
    }

    @PostMapping("/dispatch-requests/{requestId}/review")
    public ApiResponse<Void> reviewDispatchRequest(@PathVariable Long requestId,
                                                   @Valid @RequestBody AdminDispatchRequestReviewRequest request,
                                                   @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.reviewDispatchRequest(requestId, request, resolveScope(session));
        return ApiResponse.ok("派车申请已处理");
    }

    @GetMapping("/maintenance-requests")
    public ApiResponse<List<AdminMaintenanceRequestItemView>> listMaintenanceRequests(
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listMaintenanceRequests(resolveScope(session)));
    }

    @PostMapping("/maintenance-requests")
    public ApiResponse<Void> createMaintenanceRequest(@Valid @RequestBody AdminMaintenanceRequestCreateRequest request,
                                                      @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.createMaintenanceRequest(request, resolveScope(session));
        return ApiResponse.ok("维保申请已提交");
    }

    @PostMapping("/maintenance-requests/{requestId}/review")
    public ApiResponse<Void> reviewMaintenanceRequest(@PathVariable Long requestId,
                                                      @Valid @RequestBody AdminMaintenanceRequestReviewRequest request,
                                                      @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.reviewMaintenanceRequest(requestId, request, resolveScope(session));
        return ApiResponse.ok("维保申请已处理");
    }

    @GetMapping("/vehicles/brand-logos")
    public ApiResponse<List<AdminBrandLogoOptionView>> listVehicleBrandLogos(@RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(adminDashboardService.listBrandLogoOptions(resolveScope(session)));
    }

    @GetMapping("/notices")
    public ApiResponse<List<NoticeItemView>> listNotices() {
        return ApiResponse.ok(noticeService.listForAdmin());
    }

    @GetMapping("/notices/display-limit")
    public ApiResponse<Integer> getNoticeDisplayLimit() {
        return ApiResponse.ok(noticeService.getPortalNoticeDisplayLimit());
    }

    @GetMapping("/tenant-home-video")
    public ApiResponse<String> getTenantHomeVideo() {
        return ApiResponse.ok("ok", noticeService.getTenantHomeVideoUrl());
    }

    @GetMapping("/site-favicon")
    public ApiResponse<String> getSiteFavicon() {
        return ApiResponse.ok("ok", noticeService.getSiteFaviconUrl());
    }

    @GetMapping("/site-brand-logo")
    public ApiResponse<String> getSiteBrandLogo() {
        return ApiResponse.ok("ok", noticeService.getSiteBrandLogoUrl());
    }

    @PostMapping("/users")
    public ApiResponse<Void> saveUser(@Valid @RequestBody AdminUserSaveRequest request,
                                      @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.saveUser(request, resolveScope(session));
        return ApiResponse.ok("用户保存成功");
    }

    @PostMapping("/users/{userId}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long userId, @RequestParam Integer status,
                                              @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.updateUserStatus(userId, status, resolveScope(session));
        return ApiResponse.ok("用户状态更新成功");
    }

    @PostMapping("/stores")
    public ApiResponse<Void> saveStore(@Valid @RequestBody AdminStoreSaveRequest request,
                                       @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.saveStore(request, resolveScope(session));
        return ApiResponse.ok("门店保存成功");
    }

    @GetMapping("/stores/{storeId}/close-preview")
    public ApiResponse<AdminStoreClosePreviewView> previewStoreClose(
            @PathVariable Long storeId,
            @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        return ApiResponse.ok(storeCloseService.previewClose(storeId, resolveScope(session)));
    }

    @PostMapping("/stores/{storeId}/close")
    public ApiResponse<Void> closeStore(@PathVariable Long storeId,
                                        @Valid @RequestBody AdminStoreCloseRequest request,
                                        @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        storeCloseService.closeStore(storeId, request, resolveScope(session));
        return ApiResponse.ok("门店已永久关闭");
    }

    @PostMapping("/stores/{storeId}/reopen")
    public ApiResponse<Void> reopenStore(@PathVariable Long storeId,
                                         @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        storeCloseService.reopenStore(storeId, resolveScope(session));
        return ApiResponse.ok("门店已重新开业");
    }

    @PostMapping("/vehicles")
    public ApiResponse<Void> saveVehicle(@Valid @RequestBody AdminVehicleSaveRequest request,
                                         @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        adminDashboardService.saveVehicle(request, resolveScope(session));
        return ApiResponse.ok("车辆保存成功");
    }

    @PostMapping("/vehicles/brand-logo/replace")
    public ApiResponse<Void> replaceVehicleBrandLogo(@Valid @RequestBody AdminBrandLogoReplaceRequest request,
                                                     @RequestAttribute(UserAuthInterceptor.ATTR_USER_SESSION) UserSession session) {
        int updated = adminDashboardService.replaceVehicleBrandLogo(request, resolveScope(session));
        return ApiResponse.ok("品牌 logo 已批量更新，共更新 " + updated + " 辆");
    }

    @PostMapping(value = "/vehicles/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadVehicleImage(@RequestParam("file") MultipartFile file) {
        try {
            String url = vehicleImageStorageService.store(file);
            return ApiResponse.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            return new ApiResponse<>(false, e.getMessage(), null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "上传失败：" + e.getMessage(), null);
        }
    }

    @PostMapping(value = "/tenant-home-video/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadTenantHomeVideo(@RequestParam("file") MultipartFile file) {
        try {
            String url = tenantVideoStorageService.store(file);
            return ApiResponse.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            return new ApiResponse<>(false, e.getMessage(), null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "上传失败：" + e.getMessage(), null);
        }
    }

    @PostMapping("/notices")
    public ApiResponse<Void> saveNotice(@Valid @RequestBody NoticeSaveRequest request) {
        noticeService.saveNotice(request);
        return ApiResponse.ok("公告保存成功");
    }

    @PostMapping("/notices/{noticeId}/status")
    public ApiResponse<Void> updateNoticeStatus(@PathVariable Long noticeId, @RequestParam String status) {
        noticeService.updateNoticeStatus(noticeId, status);
        return ApiResponse.ok("公告状态更新成功");
    }

    @PostMapping("/notices/display-limit")
    public ApiResponse<Void> updateNoticeDisplayLimit(@RequestParam Integer limit) {
        noticeService.updatePortalNoticeDisplayLimit(limit);
        return ApiResponse.ok("首页公告显示条数更新成功");
    }

    @PostMapping("/tenant-home-video")
    public ApiResponse<Void> updateTenantHomeVideo(@RequestParam String videoUrl) {
        noticeService.updateTenantHomeVideoUrl(videoUrl);
        return ApiResponse.ok("客户端背景视频地址更新成功");
    }

    @PostMapping(value = "/site-favicon/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadSiteFavicon(@RequestParam("file") MultipartFile file) {
        try {
            String url = siteFaviconStorageService.store(file);
            return ApiResponse.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            return new ApiResponse<>(false, e.getMessage(), null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "上传失败：" + e.getMessage(), null);
        }
    }

    @PostMapping("/site-favicon")
    public ApiResponse<Void> updateSiteFavicon(@RequestParam String faviconUrl) {
        noticeService.updateSiteFaviconUrl(faviconUrl);
        return ApiResponse.ok("网站标签页图标已更新");
    }

    @PostMapping(value = "/site-brand-logo/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadSiteBrandLogo(@RequestParam("file") MultipartFile file) {
        try {
            String url = siteFaviconStorageService.storeBrandLogo(file);
            return ApiResponse.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            return new ApiResponse<>(false, e.getMessage(), null);
        } catch (Exception e) {
            return new ApiResponse<>(false, "上传失败：" + e.getMessage(), null);
        }
    }

    @PostMapping("/site-brand-logo")
    public ApiResponse<Void> updateSiteBrandLogo(@RequestParam String logoUrl) {
        noticeService.updateSiteBrandLogoUrl(logoUrl);
        return ApiResponse.ok("网站页头 Logo 已更新");
    }

    @GetMapping("/system-intro")
    public ApiResponse<String> getSystemIntro() {
        return ApiResponse.ok("ok", noticeService.getSystemIntroText());
    }

    @PostMapping("/system-intro")
    public ApiResponse<Void> updateSystemIntro(@RequestParam String introText) {
        noticeService.updateSystemIntroText(introText);
        return ApiResponse.ok("系统简介更新成功");
    }

    @PostMapping("/system/maintenance")
    public ApiResponse<Void> updateSystemMaintenanceStatus(@RequestParam String status) {
        noticeService.updateSystemMaintenanceStatus(status);
        return ApiResponse.ok("系统运行状态更新成功");
    }
}
