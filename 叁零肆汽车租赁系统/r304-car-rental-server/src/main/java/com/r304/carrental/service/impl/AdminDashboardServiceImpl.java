package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.enums.StoreStatus;
import com.r304.carrental.common.web.PageRequest;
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
import com.r304.carrental.domain.dto.AdminStoreCustomerItemView;
import com.r304.carrental.domain.dto.AdminStoreSaveRequest;
import com.r304.carrental.domain.dto.AdminStoreItemView;
import com.r304.carrental.domain.dto.AdminStoreBusinessLogItemView;
import com.r304.carrental.domain.dto.AdminStoreDetailView;
import com.r304.carrental.domain.dto.AdminStoreRevenueSummaryView;
import com.r304.carrental.domain.dto.AdminUserSaveRequest;
import com.r304.carrental.domain.dto.AdminUserItemView;
import com.r304.carrental.domain.dto.AdminRevenueTrendPointView;
import com.r304.carrental.domain.dto.AdminVehicleSaveRequest;
import com.r304.carrental.domain.dto.AdminVehicleItemView;
import com.r304.carrental.domain.dto.VehicleCostItemView;
import com.r304.carrental.domain.dto.VehicleCostSaveRequest;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.StaffAccountService;
import com.r304.carrental.repository.AeFinanceRepository;
import com.r304.carrental.repository.AeDispatchRequestRepository;
import com.r304.carrental.repository.AeMaintenanceRequestRepository;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeStaffRepository;
import com.r304.carrental.repository.AeUserRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.repository.VehicleCostRepository;
import com.r304.carrental.service.AdminDashboardService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {
    private final AeUserRepository aeUserRepository;
    private final AeStoreRepository aeStoreRepository;
    private final AeVehicleRepository aeVehicleRepository;
    private final AeOrderRepository aeOrderRepository;
    private final AeFinanceRepository aeFinanceRepository;
    private final AeDispatchRequestRepository aeDispatchRequestRepository;
    private final AeMaintenanceRequestRepository aeMaintenanceRequestRepository;
    private final DictService dictService;
    private final StaffAccountService staffAccountService;
    private final AeStaffRepository aeStaffRepository;
    private final VehicleCostRepository vehicleCostRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])([0-2][1-9]|[1-3]0|31)\\d{3}[0-9Xx]$");
    private static final Pattern CN_PLATE_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5][A-Z](?:[A-Z0-9]{5}|(?:[A-Z0-9]{5}[DF]|[DF][A-Z0-9]{5}))$");
    private static final String ADMIN_TYPE_SYSTEM = "SYSTEM";
    private static final String ADMIN_TYPE_STORE = "STORE";
    private static final String VEHICLE_UNISSUED_TAG = "[未发放]";

    public AdminDashboardServiceImpl(AeUserRepository aeUserRepository,
                                     AeStoreRepository aeStoreRepository,
                                     AeVehicleRepository aeVehicleRepository,
                                     AeOrderRepository aeOrderRepository,
                                     AeFinanceRepository aeFinanceRepository,
                                     AeDispatchRequestRepository aeDispatchRequestRepository,
                                     AeMaintenanceRequestRepository aeMaintenanceRequestRepository,
                                     DictService dictService,
                                     StaffAccountService staffAccountService,
                                     AeStaffRepository aeStaffRepository,
                                     VehicleCostRepository vehicleCostRepository,
                                     PasswordEncoder passwordEncoder) {
        this.aeUserRepository = aeUserRepository;
        this.aeStoreRepository = aeStoreRepository;
        this.aeVehicleRepository = aeVehicleRepository;
        this.aeOrderRepository = aeOrderRepository;
        this.aeFinanceRepository = aeFinanceRepository;
        this.aeDispatchRequestRepository = aeDispatchRequestRepository;
        this.aeMaintenanceRequestRepository = aeMaintenanceRequestRepository;
        this.dictService = dictService;
        this.staffAccountService = staffAccountService;
        this.aeStaffRepository = aeStaffRepository;
        this.vehicleCostRepository = vehicleCostRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AdminDashboardView getDashboard(AdminDataScope scope) {
        AdminDashboardView view = new AdminDashboardView();
        if (isSystemScope(scope)) {
            view.setUserCount(aeUserRepository.countAll());
            view.setStoreCount(aeStoreRepository.countAll());
            view.setVehicleCount(aeVehicleRepository.countAll());
            view.setOrderCount(aeOrderRepository.countAll());
            view.setTotalReceivedAmount(aeFinanceRepository.sumReceivedAmount().orElse(BigDecimal.ZERO));
            view.setRecentFinances(aeFinanceRepository.findRecentForDashboard());
            return view;
        }
        Long storeId = requiredStoreId(scope);
        view.setUserCount(aeOrderRepository.countDistinctUsersByReturnStoreId(storeId));
        view.setStoreCount(1);
        view.setVehicleCount(aeVehicleRepository.countByStoreId(storeId));
        view.setOrderCount(aeOrderRepository.countByReturnStoreId(storeId));
        view.setTotalReceivedAmount(aeFinanceRepository.sumReceivedAmountByStoreId(storeId).orElse(BigDecimal.ZERO));
        view.setRecentFinances(aeFinanceRepository.findRecentForDashboardByStoreId(storeId));
        return view;
    }

    @Override
    public PageResult<AdminOrderItemView> listOrders(AdminOrderQuery query, AdminDataScope scope, int page, int pageSize) {
        AdminOrderQuery scoped = new AdminOrderQuery(
                query.orderNo(),
                query.customerPhone(),
                query.orderStatus(),
                isSystemScope(scope) ? query.storeId() : requiredStoreId(scope)
        );
        int normalizedPage = PageRequest.normalizePage(page);
        int normalizedSize = PageRequest.normalizePageSize(pageSize);
        long total = aeOrderRepository.countForAdmin(scoped);
        List<AdminOrderItemView> items = aeOrderRepository.findForAdmin(
                scoped,
                PageRequest.offset(normalizedPage, normalizedSize),
                normalizedSize
        );
        return new PageResult<>(items, total, normalizedPage, normalizedSize);
    }

    @Override
    public PageResult<AdminFinanceItemView> listFinances(AdminFinanceQuery query, AdminDataScope scope, int page, int pageSize) {
        AdminFinanceQuery scoped = new AdminFinanceQuery(
                query.orderNo(),
                query.customerPhone(),
                query.paymentMethod(),
                query.depositStatus(),
                isSystemScope(scope) ? query.storeId() : requiredStoreId(scope)
        );
        int normalizedPage = PageRequest.normalizePage(page);
        int normalizedSize = PageRequest.normalizePageSize(pageSize);
        long total = aeFinanceRepository.countForAdmin(scoped);
        List<AdminFinanceItemView> items = aeFinanceRepository.findForAdmin(
                scoped,
                PageRequest.offset(normalizedPage, normalizedSize),
                normalizedSize
        );
        return new PageResult<>(items, total, normalizedPage, normalizedSize);
    }

    @Override
    public List<AdminUserItemView> listUsers(AdminDataScope scope) {
        List<AdminUserItemView> users = aeUserRepository.findAllForAdmin();
        List<AdminUserItemView> staffRows = aeStaffRepository.findAllForAdminUserListView();
        List<AdminUserItemView> merged = new ArrayList<>(users.size() + staffRows.size());
        merged.addAll(users);
        merged.addAll(staffRows);
        if (!isSystemScope(scope)) {
            Long storeId = requiredStoreId(scope);
            merged.removeIf(item -> item.getStoreId() == null || !storeId.equals(item.getStoreId()));
        }
        return merged;
    }

    @Override
    public List<AdminStoreCustomerItemView> listStoreCustomers(AdminDataScope scope) {
        if (isSystemScope(scope)) {
            return List.of();
        }
        Long storeId = requiredStoreId(scope);
        return aeOrderRepository.findStoreCustomers(storeId);
    }

    @Override
    public List<AdminStoreItemView> listStores(AdminDataScope scope) {
        if (isSystemScope(scope)) {
            return aeStoreRepository.findAllForAdmin();
        }
        return aeStoreRepository.findAllForAdmin(requiredStoreId(scope));
    }

    @Override
    public List<AdminStoreBusinessLogItemView> listStoreBusinessLogs(Long storeId, AdminDataScope scope) {
        enforceStoreScope(scope, storeId);
        return aeStoreRepository.findBusinessLogsByStoreId(storeId);
    }

    @Override
    public List<AdminVehicleItemView> listVehicles(AdminDataScope scope) {
        if (isSystemScope(scope)) {
            return aeVehicleRepository.findAllForAdmin();
        }
        return aeVehicleRepository.findAllForAdmin(requiredStoreId(scope));
    }

    @Override
    public List<AdminBrandLogoOptionView> listBrandLogoOptions(AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            return List.of();
        }
        return aeVehicleRepository.findBrandLogoOptions();
    }

    @Override
    public List<AdminStoreRevenueSummaryView> listStoreRevenueSummary(AdminDataScope scope) {
        if (isSystemScope(scope)) {
            return aeFinanceRepository.listStoreRevenueSummary();
        }
        return aeFinanceRepository.listStoreRevenueSummary(requiredStoreId(scope));
    }

    @Override
    public AdminStoreDetailView getStoreDetail(Long storeId, AdminDataScope scope) {
        enforceStoreScope(scope, storeId);
        return aeVehicleRepository.findStoreDetail(storeId);
    }

    @Override
    public List<AdminRevenueTrendPointView> listRevenueTrend(String granularity, AdminDataScope scope) {
        List<AdminRevenueTrendPointView> rows = isSystemScope(scope)
                ? aeFinanceRepository.listRevenueTrend(granularity)
                : aeFinanceRepository.listRevenueTrend(granularity, requiredStoreId(scope));
        Integer totalVehicles = isSystemScope(scope)
                ? aeVehicleRepository.countAll()
                : aeVehicleRepository.countByStoreId(requiredStoreId(scope));
        BigDecimal base = BigDecimal.valueOf(Math.max(totalVehicles == null ? 0 : totalVehicles, 1));
        rows.forEach(item -> item.setUtilizationRate(
                item.getRevenueAmount() == null
                        ? BigDecimal.ZERO
                        : item.getRevenueAmount().divide(base, 2, java.math.RoundingMode.HALF_UP)
        ));
        return rows;
    }

    @Override
    public List<VehicleCostItemView> listVehicleCosts(Long storeId, String costType, AdminDataScope scope) {
        Long scopedStoreId = isSystemScope(scope) ? storeId : requiredStoreId(scope);
        return vehicleCostRepository.findForAdmin(scopedStoreId, costType);
    }

    @Override
    public void saveVehicleCost(VehicleCostSaveRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope) && (request.storeId() == null || !requiredStoreId(scope).equals(request.storeId()))) {
            throw new BusinessException("仅允许录入当前门店成本数据");
        }
        vehicleCostRepository.save(request);
    }

    @Override
    public void saveUser(AdminUserSaveRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            throw new BusinessException("仅系统管理员可新增或编辑管理员账号");
        }
        String role = String.valueOf(request.role()).trim().toLowerCase();
        String adminType = normalizeAdminType(request.adminType());
        Long bindStoreId = request.storeId();
        String account = String.valueOf(request.phone()).trim();
        if (account.isEmpty()) {
            throw new BusinessException("账号不能为空");
        }
        if (!"admin".equals(role) && !MOBILE_PATTERN.matcher(account).matches()) {
            throw new BusinessException("手机号格式不正确");
        }
        String encodedPassword = null;
        String rawPassword = request.password() == null ? "" : request.password().trim();
        String nickname = request.nickname() == null ? "" : request.nickname().trim();
        String realName = trimToNull(request.realName());
        String idCard = trimToNull(request.idCard());
        if ("admin".equals(role)) {
            if (ADMIN_TYPE_STORE.equals(adminType)) {
                if (bindStoreId == null || !aeStoreRepository.existsById(bindStoreId)) {
                    throw new BusinessException("门店管理员必须绑定有效门店");
                }
            } else {
                bindStoreId = null;
            }
            if (request.id() == null && rawPassword.isEmpty()) {
                throw new BusinessException("新增管理员时请设置密码");
            }
            if (request.id() == null && nickname.isEmpty()) {
                nickname = buildAdminAccount(account);
            }
            if (!rawPassword.isEmpty()) {
                encodedPassword = passwordEncoder.encode(rawPassword);
            }
        }
        if (request.realNameStatus() != null && request.realNameStatus() == 1) {
            if (realName == null) {
                throw new BusinessException("已实名状态必须填写姓名");
            }
            if (idCard == null || !ID_CARD_PATTERN.matcher(idCard).matches()) {
                throw new BusinessException("已实名状态必须填写合法身份证号");
            }
        } else {
            realName = null;
            idCard = null;
        }
        AdminUserSaveRequest normalized = new AdminUserSaveRequest(
                request.id(),
                role,
                adminType,
                bindStoreId,
                account,
                nickname,
                encodedPassword,
                realName,
                idCard,
                request.realNameStatus(),
                request.status()
        );
        if (request.id() == null) {
            aeUserRepository.insertAdminManagedUser(normalized);
            return;
        }
        if ("admin".equals(role) && encodedPassword != null) {
            aeUserRepository.updateAdminManagedUserWithPassword(normalized);
            return;
        }
        aeUserRepository.updateAdminManagedUser(normalized);
    }

    private String buildAdminAccount(String base) {
        String normalized = base == null ? "" : base.trim().toLowerCase(Locale.ROOT);
        String suffix = normalized.length() >= 4 ? normalized.substring(normalized.length() - 4) : normalized;
        if (suffix.isEmpty()) {
            suffix = String.valueOf(System.currentTimeMillis() % 10000);
        }
        return "admin_" + suffix;
    }

    @Override
    public void updateUserStatus(Long userId, Integer status, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            throw new BusinessException("仅系统管理员可修改账号状态");
        }
        aeUserRepository.updateStatus(userId, status);
    }

    @Override
    public void saveStore(AdminStoreSaveRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            throw new BusinessException("仅系统管理员可维护门店信息");
        }
        Long storeId;
        if (request.id() == null) {
            storeId = aeStoreRepository.insertAdminManagedStore(request);
            staffAccountService.syncStaffForStore(storeId, true, request.staffUsername(), request.staffPassword());
            return;
        }
        var existing = aeStoreRepository.findEntityById(request.id())
                .orElseThrow(() -> new NotFoundException("门店不存在: " + request.id()));
        if (Integer.valueOf(StoreStatus.CLOSED).equals(existing.getStatus())
                && !Integer.valueOf(StoreStatus.CLOSED).equals(request.status())) {
            throw new BusinessException("已永久关闭的门店请使用「重新开业」，勿在编辑中直接改状态");
        }
        aeStoreRepository.updateAdminManagedStore(request);
        storeId = request.id();
        staffAccountService.syncStaffForStore(storeId, false, request.staffUsername(), request.staffPassword());
    }

    @Override
    public void saveVehicle(AdminVehicleSaveRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            if (request.id() == null) {
                throw new BusinessException("门店管理员仅可维护车辆详细信息");
            }
            Long targetStoreId = aeVehicleRepository.findById(request.id())
                    .map(vehicle -> vehicle.getStoreId())
                    .orElseThrow(() -> new BusinessException("车辆不存在"));
            enforceStoreScope(scope, targetStoreId);
            aeVehicleRepository.updateVehicleRemark(request.id(), trimToNull(request.remark()));
            return;
        }
        String vehicleNo = request.vehicleNo() == null ? "" : request.vehicleNo().trim();
        String plateNo = request.plateNo() == null ? "" : request.plateNo().trim().toUpperCase(Locale.ROOT);
        if (!CN_PLATE_PATTERN.matcher(plateNo).matches()) {
            throw new BusinessException("车牌号格式不合法，请输入国内合法车牌");
        }
        boolean duplicatedPlate = request.id() == null
                ? aeVehicleRepository.existsByPlateNo(plateNo)
                : aeVehicleRepository.existsByPlateNoExcludingId(plateNo, request.id());
        if (duplicatedPlate) {
            throw new BusinessException("车牌号已存在，请更换后再保存");
        }
        if (request.id() == null && vehicleNo.isEmpty()) {
            vehicleNo = generateVehicleNo();
        }
        if (request.id() != null && vehicleNo.isEmpty()) {
            throw new BusinessException("车辆编号不能为空");
        }
        String normalizedStatus = request.id() == null ? "0" : request.status();
        dictService.ensureVehicleStatusExists(normalizedStatus);
        String normalizedRemark = trimToNull(request.remark());
        if (request.storeId() == null) {
            normalizedRemark = appendUnissuedTag(normalizedRemark);
        } else {
            normalizedRemark = removeUnissuedTag(normalizedRemark);
        }
        BigDecimal depositAmount = request.depositAmount() == null ? BigDecimal.ZERO : request.depositAmount();
        if (depositAmount.signum() < 0) {
            throw new BusinessException("押金不能为负数");
        }
        String fuelType = trimToNull(request.fuelType());
        if (fuelType == null) {
            throw new BusinessException("请填写能源类型（如：汽油、纯电）");
        }
        String color = trimToNull(request.color());
        Integer seatCount = request.seatCount();
        if (seatCount != null && (seatCount < 2 || seatCount > 99)) {
            throw new BusinessException("座位数须在 2-99 之间");
        }
        AdminVehicleSaveRequest normalized = new AdminVehicleSaveRequest(
                request.id(),
                vehicleNo,
                plateNo,
                request.brand(),
                request.modelName(),
                fuelType,
                color,
                seatCount,
                request.storeId(),
                normalizedStatus,
                request.dailyPrice(),
                depositAmount,
                request.coverImage(),
                request.brandLogo(),
                normalizedRemark
        );
        if (request.id() == null) {
            aeVehicleRepository.insertAdminManagedVehicle(normalized);
            return;
        }
        aeVehicleRepository.updateAdminManagedVehicle(normalized);
    }

    @Override
    public int replaceVehicleBrandLogo(AdminBrandLogoReplaceRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            throw new BusinessException("仅系统管理员可批量更换品牌 logo");
        }
        String brand = trimToNull(request.brand());
        String logo = trimToNull(request.brandLogo());
        if (brand == null || logo == null) {
            throw new BusinessException("品牌与 logo 均不能为空");
        }
        int updated = aeVehicleRepository.updateBrandLogoByBrand(brand, logo);
        if (updated <= 0) {
            throw new BusinessException("未找到可更新的品牌车辆");
        }
        return updated;
    }

    @Override
    public List<AdminDispatchRequestItemView> listDispatchRequests(AdminDataScope scope) {
        if (isSystemScope(scope)) {
            return aeDispatchRequestRepository.findAllForAdmin();
        }
        return aeDispatchRequestRepository.findAllForAdmin(requiredStoreId(scope));
    }

    @Override
    public void createDispatchRequest(AdminDispatchRequestCreateRequest request, AdminDataScope scope) {
        if (isSystemScope(scope)) {
            throw new BusinessException("系统管理员无需发起派车申请");
        }
        String model = trimToNull(request.targetModelName());
        String reason = trimToNull(request.reason());
        if (model == null) {
            throw new BusinessException("目标车型不能为空");
        }
        if (reason == null) {
            throw new BusinessException("申请原因不能为空");
        }
        AdminDispatchRequestCreateRequest normalized = new AdminDispatchRequestCreateRequest(
                model,
                request.desiredCount(),
                request.urgencyLevel(),
                reason
        );
        aeDispatchRequestRepository.insert(requiredStoreId(scope), scope.adminUserId(), normalized);
    }

    @Override
    public void reviewDispatchRequest(Long requestId, AdminDispatchRequestReviewRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            throw new BusinessException("仅系统管理员可审核派车申请");
        }
        AdminDispatchRequestItemView row = aeDispatchRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("派车申请不存在"));
        if (!"PENDING".equalsIgnoreCase(String.valueOf(row.getStatus()))) {
            throw new BusinessException("仅待审核申请可处理");
        }
        String action = request.action() == null ? "" : request.action().trim().toUpperCase(Locale.ROOT);
        String note = trimToNull(request.reviewerNote());
        if ("APPROVE".equals(action) || "APPROVED".equals(action)) {
            Long vehicleId = request.vehicleId();
            if (vehicleId == null) {
                throw new BusinessException("通过申请时必须选择派发车辆");
            }
            var vehicle = aeVehicleRepository.findById(vehicleId)
                    .orElseThrow(() -> new BusinessException("车辆不存在"));
            if (!hasUnissuedTag(vehicle.getRemark())) {
                throw new BusinessException("仅可选择未发放车辆进行派发");
            }
            if (vehicle.getStoreId() != null && vehicle.getStoreId().equals(row.getStoreId())) {
                throw new BusinessException("所选车辆已在目标门店，无需派发");
            }
            dictService.ensureVehicleStatusExists("2");
            aeVehicleRepository.updateVehicleRemark(vehicleId, removeUnissuedTag(vehicle.getRemark()));
            aeVehicleRepository.updateStoreAndStatus(vehicleId, row.getStoreId(), "2");
            aeDispatchRequestRepository.approve(requestId, scope.adminUserId(), vehicleId, note);
            return;
        }
        if ("REJECT".equals(action) || "REJECTED".equals(action)) {
            aeDispatchRequestRepository.reject(requestId, scope.adminUserId(), note);
            return;
        }
        throw new BusinessException("审核动作仅支持 APPROVE/REJECT");
    }

    @Override
    public List<AdminMaintenanceRequestItemView> listMaintenanceRequests(AdminDataScope scope) {
        if (isSystemScope(scope)) {
            return aeMaintenanceRequestRepository.findAllForAdmin();
        }
        return aeMaintenanceRequestRepository.findAllForAdmin(requiredStoreId(scope));
    }

    @Override
    public void createMaintenanceRequest(AdminMaintenanceRequestCreateRequest request, AdminDataScope scope) {
        if (isSystemScope(scope)) {
            throw new BusinessException("系统管理员无需提交维保申请");
        }
        String costType = normalizeCostType(request.costType());
        String issueDesc = trimToNull(request.issueDesc());
        if (issueDesc == null) {
            throw new BusinessException("问题描述不能为空");
        }
        var vehicle = aeVehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new BusinessException("车辆不存在"));
        Long storeId = requiredStoreId(scope);
        if (!storeId.equals(vehicle.getStoreId())) {
            throw new BusinessException("仅可上报本门店车辆");
        }
        aeMaintenanceRequestRepository.insert(
                storeId,
                scope.adminUserId(),
                new AdminMaintenanceRequestCreateRequest(
                        request.vehicleId(),
                        costType,
                        issueDesc,
                        request.estimatedCost(),
                        request.occurredTime()
                )
        );
    }

    @Override
    public void reviewMaintenanceRequest(Long requestId, AdminMaintenanceRequestReviewRequest request, AdminDataScope scope) {
        if (!isSystemScope(scope)) {
            throw new BusinessException("仅系统管理员可审核维保申请");
        }
        AdminMaintenanceRequestItemView row = aeMaintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("维保申请不存在"));
        if (!"PENDING".equalsIgnoreCase(String.valueOf(row.getStatus()))) {
            throw new BusinessException("仅待审核申请可处理");
        }
        String action = request.action() == null ? "" : request.action().trim().toUpperCase(Locale.ROOT);
        String reviewerNote = trimToNull(request.reviewerNote());
        if ("APPROVE".equals(action) || "APPROVED".equals(action)) {
            java.math.BigDecimal amount = request.actualCost() != null ? request.actualCost() : row.getEstimatedCost();
            if (amount == null) {
                throw new BusinessException("请填写实际费用");
            }
            String vehicleStatus = resolveVehicleStatusByCostType(row.getCostType());
            dictService.ensureVehicleStatusExists(vehicleStatus);
            aeVehicleRepository.updateStatus(row.getVehicleId(), vehicleStatus);
            vehicleCostRepository.save(new VehicleCostSaveRequest(
                    null,
                    row.getVehicleId(),
                    row.getStoreId(),
                    normalizeCostType(row.getCostType()),
                    amount,
                    trimToNull("[维保申请#" + row.getId() + "] " + row.getIssueDesc()),
                    java.time.LocalDateTime.now()
            ));
            aeMaintenanceRequestRepository.approve(requestId, scope.adminUserId(), amount, reviewerNote);
            return;
        }
        if ("REJECT".equals(action) || "REJECTED".equals(action)) {
            aeMaintenanceRequestRepository.reject(requestId, scope.adminUserId(), reviewerNote);
            return;
        }
        throw new BusinessException("审核动作仅支持 APPROVE/REJECT");
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String normalizeCostType(String costType) {
        String value = costType == null ? "" : costType.trim().toUpperCase(Locale.ROOT);
        if (!"MAINTAIN".equals(value) && !"ACCIDENT".equals(value) && !"OTHER".equals(value)) {
            throw new BusinessException("维保类型仅支持 MAINTAIN/ACCIDENT/OTHER");
        }
        return value;
    }

    private String resolveVehicleStatusByCostType(String costType) {
        String normalized = normalizeCostType(costType);
        if ("ACCIDENT".equals(normalized)) {
            return "5";
        }
        if ("OTHER".equals(normalized)) {
            return "6";
        }
        return "4";
    }

    private boolean hasUnissuedTag(String remark) {
        return remark != null && remark.contains(VEHICLE_UNISSUED_TAG);
    }

    private String appendUnissuedTag(String remark) {
        String normalized = trimToNull(remark);
        if (normalized == null) {
            return VEHICLE_UNISSUED_TAG;
        }
        if (normalized.contains(VEHICLE_UNISSUED_TAG)) {
            return normalized;
        }
        return VEHICLE_UNISSUED_TAG + " " + normalized;
    }

    private String removeUnissuedTag(String remark) {
        String normalized = trimToNull(remark);
        if (normalized == null) {
            return null;
        }
        String stripped = normalized.replace(VEHICLE_UNISSUED_TAG, "").trim();
        return stripped.isEmpty() ? null : stripped;
    }

    private String generateVehicleNo() {
        LocalDateTime now = LocalDateTime.now();
        String y = String.valueOf(now.getYear());
        String m = String.format("%02d", now.getMonthValue());
        String d = String.format("%02d", now.getDayOfMonth());
        String tail = String.valueOf(System.currentTimeMillis() % 10000).replace("-", "");
        return "VH" + y + m + d + String.format("%04d", Integer.parseInt(tail));
    }

    private boolean isSystemScope(AdminDataScope scope) {
        return scope == null || scope.systemAdmin();
    }

    private Long requiredStoreId(AdminDataScope scope) {
        if (scope == null || scope.storeId() == null) {
            throw new BusinessException("门店管理员未绑定门店");
        }
        return scope.storeId();
    }

    private void enforceStoreScope(AdminDataScope scope, Long targetStoreId) {
        if (isSystemScope(scope)) {
            return;
        }
        Long scopedStoreId = requiredStoreId(scope);
        if (targetStoreId == null || !scopedStoreId.equals(targetStoreId)) {
            throw new BusinessException("仅允许访问当前门店数据");
        }
    }

    private String normalizeAdminType(String adminType) {
        String normalized = adminType == null ? "" : adminType.trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return ADMIN_TYPE_SYSTEM;
        }
        if (!ADMIN_TYPE_SYSTEM.equals(normalized) && !ADMIN_TYPE_STORE.equals(normalized)) {
            throw new BusinessException("管理员类型仅支持 SYSTEM / STORE");
        }
        return normalized;
    }
}
