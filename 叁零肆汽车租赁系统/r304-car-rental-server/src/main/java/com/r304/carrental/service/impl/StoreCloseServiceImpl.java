package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.AdminDataScope;
import com.r304.carrental.domain.dto.AdminStoreClosePreviewView;
import com.r304.carrental.domain.dto.AdminStoreCloseRequest;
import com.r304.carrental.domain.dto.TenantStoreOptionView;
import com.r304.carrental.domain.entity.AeStore;
import com.r304.carrental.domain.enums.StoreStatus;
import com.r304.carrental.domain.enums.VehicleStatus;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeReturnRequestRepository;
import com.r304.carrental.repository.AeStaffRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.StoreCloseService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreCloseServiceImpl implements StoreCloseService {

    private final AeStoreRepository aeStoreRepository;
    private final AeOrderRepository aeOrderRepository;
    private final AeVehicleRepository aeVehicleRepository;
    private final AeReturnRequestRepository aeReturnRequestRepository;
    private final AeStaffRepository aeStaffRepository;

    public StoreCloseServiceImpl(AeStoreRepository aeStoreRepository,
                                 AeOrderRepository aeOrderRepository,
                                 AeVehicleRepository aeVehicleRepository,
                                 AeReturnRequestRepository aeReturnRequestRepository,
                                 AeStaffRepository aeStaffRepository) {
        this.aeStoreRepository = aeStoreRepository;
        this.aeOrderRepository = aeOrderRepository;
        this.aeVehicleRepository = aeVehicleRepository;
        this.aeReturnRequestRepository = aeReturnRequestRepository;
        this.aeStaffRepository = aeStaffRepository;
    }

    @Override
    public AdminStoreClosePreviewView previewClose(Long storeId, AdminDataScope scope) {
        assertSystemAdmin(scope);
        AeStore store = loadStore(storeId);
        AdminStoreClosePreviewView view = buildPreview(store);
        view.setTransferTargetStores(listTransferTargets(storeId));
        return view;
    }

    @Override
    @Transactional
    public void closeStore(Long storeId, AdminStoreCloseRequest request, AdminDataScope scope) {
        assertSystemAdmin(scope);
        AeStore store = loadStore(storeId);
        if (Integer.valueOf(StoreStatus.CLOSED).equals(store.getStatus())) {
            throw new BusinessException("该门店已关闭，无需重复操作");
        }
        AdminStoreClosePreviewView preview = buildPreview(store);
        if (!preview.isCanClose()) {
            throw new BusinessException(String.join("；", preview.getBlockers()));
        }

        String reason = request.reason() == null ? "" : request.reason().trim();
        if (reason.isEmpty()) {
            throw new BusinessException("请填写关店原因");
        }

        int availableCount = preview.getAvailableVehicleCount();
        Long targetStoreId = request.transferVehicleToStoreId();
        if (availableCount > 0) {
            if (targetStoreId == null) {
                throw new BusinessException("仍有 " + availableCount + " 台待租车辆，请选择接收门店或先调拨车辆");
            }
            if (targetStoreId.equals(storeId)) {
                throw new BusinessException("接收门店不能与当前门店相同");
            }
            if (!aeStoreRepository.existsById(targetStoreId)) {
                throw new NotFoundException("接收门店不存在: " + targetStoreId);
            }
            AeStore target = aeStoreRepository.findEntityById(targetStoreId)
                    .orElseThrow(() -> new NotFoundException("接收门店不存在: " + targetStoreId));
            if (!Integer.valueOf(StoreStatus.OPEN).equals(target.getStatus())) {
                throw new BusinessException("接收门店未处于营业状态，无法调入车辆");
            }
            aeVehicleRepository.transferAvailableVehicles(storeId, targetStoreId);
        }

        aeStoreRepository.markStoreClosed(storeId, reason);
        aeStoreRepository.insertBusinessLog(storeId, null, "CLOSED", LocalDateTime.now());

        boolean disableStaff = request.disableStaff() == null || request.disableStaff();
        if (disableStaff) {
            aeStaffRepository.disableByStoreId(storeId);
        }
    }

    @Override
    @Transactional
    public void reopenStore(Long storeId, AdminDataScope scope) {
        assertSystemAdmin(scope);
        AeStore store = loadStore(storeId);
        if (!Integer.valueOf(StoreStatus.CLOSED).equals(store.getStatus())) {
            throw new BusinessException("仅已永久关闭的门店可重新开业");
        }
        aeStoreRepository.reopenStore(storeId);
        aeStoreRepository.insertBusinessLog(storeId, null, "REOPEN", LocalDateTime.now());
    }

    private AdminStoreClosePreviewView buildPreview(AeStore store) {
        Long storeId = store.getId();
        AdminStoreClosePreviewView view = new AdminStoreClosePreviewView();
        view.setStoreId(storeId);
        view.setStoreName(store.getStoreName());
        view.setStatus(store.getStatus());
        view.setClosedAt(store.getClosedAt());
        view.setCloseReason(store.getCloseReason());

        boolean alreadyClosed = Integer.valueOf(StoreStatus.CLOSED).equals(store.getStatus());
        view.setAlreadyClosed(alreadyClosed);

        int activeOrders = aeOrderRepository.countActiveOrdersByStoreId(storeId);
        int rentedVehicles = aeVehicleRepository.countVehiclesByStoreIdAndStatus(storeId, VehicleStatus.RENTED);
        int pendingReturns = aeReturnRequestRepository.countPendingByStoreId(storeId);
        int vehicleCount = aeVehicleRepository.countVehiclesByStoreId(storeId);
        int availableCount = aeVehicleRepository.countVehiclesByStoreIdAndStatus(storeId, VehicleStatus.AVAILABLE);

        view.setActiveOrderCount(activeOrders);
        view.setRentedVehicleCount(rentedVehicles);
        view.setPendingReturnCount(pendingReturns);
        view.setVehicleCount(vehicleCount);
        view.setAvailableVehicleCount(availableCount);

        aeStaffRepository.findUsernameByStoreId(storeId).ifPresent(view::setStaffUsername);

        List<String> blockers = new ArrayList<>();
        if (alreadyClosed) {
            blockers.add("门店已处于永久关闭状态");
        }
        if (activeOrders > 0) {
            blockers.add("存在 " + activeOrders + " 笔未完结订单（待支付/待取车/租赁中/待核验）");
        }
        if (rentedVehicles > 0) {
            blockers.add("仍有 " + rentedVehicles + " 台车辆处于已租状态，请先完成还车与结算");
        }
        if (pendingReturns > 0) {
            blockers.add("存在 " + pendingReturns + " 条进行中的还车申请，请先处理完毕");
        }
        view.setBlockers(blockers);
        view.setCanClose(blockers.isEmpty());
        return view;
    }

    private List<TenantStoreOptionView> listTransferTargets(Long excludeStoreId) {
        return aeStoreRepository.findAllForTenantOptions().stream()
                .filter(item -> !excludeStoreId.equals(item.getId()))
                .toList();
    }

    private AeStore loadStore(Long storeId) {
        return aeStoreRepository.findEntityById(storeId)
                .orElseThrow(() -> new NotFoundException("门店不存在: " + storeId));
    }

    private static void assertSystemAdmin(AdminDataScope scope) {
        if (scope == null || !scope.systemAdmin()) {
            throw new BusinessException("仅系统管理员可执行门店关闭/重开操作");
        }
    }
}
