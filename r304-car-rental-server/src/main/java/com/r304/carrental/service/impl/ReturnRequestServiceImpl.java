package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.domain.dto.ReturnRequestCreateRequest;
import com.r304.carrental.domain.dto.ReturnRequestItemView;
import com.r304.carrental.domain.dto.ReturnRequestProcessRequest;
import com.r304.carrental.domain.entity.AeOrder;
import com.r304.carrental.domain.entity.AeReturnRequest;
import com.r304.carrental.domain.enums.OrderStatus;
import com.r304.carrental.domain.enums.ReturnRequestStatus;
import com.r304.carrental.domain.enums.VehicleStatus;
import com.r304.carrental.repository.AeOrderRepository;
import com.r304.carrental.repository.AeReturnRequestRepository;
import com.r304.carrental.repository.AeStoreRepository;
import com.r304.carrental.repository.AeVehicleRepository;
import com.r304.carrental.service.DictService;
import com.r304.carrental.service.ReturnRequestService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReturnRequestServiceImpl implements ReturnRequestService {

    private static final DateTimeFormatter LOG_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AeOrderRepository aeOrderRepository;
    private final AeReturnRequestRepository aeReturnRequestRepository;
    private final AeStoreRepository aeStoreRepository;
    private final AeVehicleRepository aeVehicleRepository;
    private final DictService dictService;

    public ReturnRequestServiceImpl(AeOrderRepository aeOrderRepository,
                                    AeReturnRequestRepository aeReturnRequestRepository,
                                    AeStoreRepository aeStoreRepository,
                                    AeVehicleRepository aeVehicleRepository,
                                    DictService dictService) {
        this.aeOrderRepository = aeOrderRepository;
        this.aeReturnRequestRepository = aeReturnRequestRepository;
        this.aeStoreRepository = aeStoreRepository;
        this.aeVehicleRepository = aeVehicleRepository;
        this.dictService = dictService;
    }

    @Override
    @Transactional
    public Long createTenantRequest(Long orderId, Long userId, ReturnRequestCreateRequest request) {
        AeOrder order = aeOrderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("订单不存在: " + orderId));
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("订单不属于当前用户");
        }
        if (!(OrderStatus.WAIT_PICKUP.equals(order.getOrderStatus())
                || OrderStatus.RENTING.equals(order.getOrderStatus())
                || OrderStatus.WAIT_CHECK.equals(order.getOrderStatus()))) {
            throw new BusinessException("当前订单状态不可申请还车");
        }
        if (aeReturnRequestRepository.findLatestActiveByOrderId(orderId).isPresent()) {
            throw new BusinessException("该订单已有进行中的还车申请，请勿重复提交");
        }

        String returnType = normalizeReturnType(request.returnType());
        if ("REMOTE".equals(returnType)) {
            String desiredCity = trimToNull(request.desiredCity());
            String desiredAddress = trimToNull(request.desiredAddress());
            if (desiredCity == null && desiredAddress == null) {
                throw new BusinessException("异地还车请填写目标城市或详细地址");
            }
        }
        Long targetStoreId = resolveTargetStoreId(returnType, order.getReturnStoreId(), request.targetStoreId());
        if (targetStoreId != null) {
            aeStoreRepository.findById(targetStoreId)
                    .orElseThrow(() -> new NotFoundException("还车门店不存在: " + targetStoreId));
        }

        AeReturnRequest row = new AeReturnRequest();
        row.setOrderId(orderId);
        row.setVehicleId(order.getVehicleId());
        row.setUserId(order.getUserId());
        row.setPickupStoreId(order.getPickupStoreId());
        row.setTargetStoreId(targetStoreId);
        row.setReturnType(returnType);
        row.setDesiredCity(trimToNull(request.desiredCity()));
        row.setDesiredAddress(trimToNull(request.desiredAddress()));
        row.setStatus("LOCAL".equals(returnType)
                ? ReturnRequestStatus.LOCAL_PENDING_AUDIT
                : (targetStoreId == null ? ReturnRequestStatus.REMOTE_PENDING_ASSIGN : ReturnRequestStatus.REMOTE_PENDING_A_AUDIT));
        row.setTenantRemark(trimToNull(request.tenantRemark()));
        row.setProgressLog(buildLog("租客提交还车申请"));
        return aeReturnRequestRepository.insert(row);
    }

    @Override
    public List<ReturnRequestItemView> listTenantRequests(Long userId) {
        return aeReturnRequestRepository.findByUserId(userId);
    }

    @Override
    public List<ReturnRequestItemView> listStaffRequests(Long storeId) {
        return aeReturnRequestRepository.findForStaffStore(storeId);
    }

    @Override
    @Transactional
    public void processByStaff(Long requestId, Long staffId, Long staffStoreId, ReturnRequestProcessRequest request) {
        AeReturnRequest row = aeReturnRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("还车申请不存在: " + requestId));
        AeOrder order = aeOrderRepository.findById(row.getOrderId())
                .orElseThrow(() -> new NotFoundException("订单不存在: " + row.getOrderId()));
        String action = normalizeAction(request.action());
        String append = "店员处理：" + action;

        if (ReturnRequestStatus.LOCAL_PENDING_AUDIT.equals(row.getStatus())) {
            if (!staffStoreId.equals(row.getPickupStoreId())) {
                throw new BusinessException("仅租车门店店员可处理本地还车申请");
            }
            if ("REJECT".equals(action)) {
                row.setStatus(ReturnRequestStatus.REJECTED);
            } else if ("APPROVE".equals(action)) {
                finalizeReturn(order, row.getVehicleId(), row.getTargetStoreId());
                row.setStatus(ReturnRequestStatus.COMPLETED);
                row.setCompletedTime(LocalDateTime.now());
                row.setAStaffId(staffId);
                append = "A店审核通过，本地还车完成";
            } else {
                throw new BusinessException("当前流程仅支持通过/驳回");
            }
        } else if (ReturnRequestStatus.REMOTE_PENDING_A_AUDIT.equals(row.getStatus())
                || ReturnRequestStatus.REMOTE_PENDING_ASSIGN.equals(row.getStatus())) {
            if (!staffStoreId.equals(row.getPickupStoreId())) {
                throw new BusinessException("仅A店店员可处理异地还车申请");
            }
            if ("REJECT".equals(action)) {
                row.setStatus(ReturnRequestStatus.REJECTED);
            } else if ("APPROVE".equals(action)) {
                Long assignedStoreId = row.getTargetStoreId();
                if (assignedStoreId == null) {
                    assignedStoreId = request.targetStoreId();
                }
                if (assignedStoreId == null) {
                    throw new BusinessException("请先分配承接门店");
                }
                final Long resolvedStoreId = assignedStoreId;
                aeStoreRepository.findById(resolvedStoreId)
                        .orElseThrow(() -> new NotFoundException("承接门店不存在: " + resolvedStoreId));
                row.setTargetStoreId(resolvedStoreId);
                dictService.ensureVehicleStatusExists(VehicleStatus.PENDING_DISPATCH);
                aeVehicleRepository.updateStoreAndStatus(row.getVehicleId(), resolvedStoreId, VehicleStatus.PENDING_DISPATCH);
                row.setStatus(ReturnRequestStatus.REMOTE_PENDING_B_CONFIRM);
                row.setAStaffId(staffId);
                append = "A店审核通过，已分配承接门店并转入B店待交接";
            } else {
                throw new BusinessException("当前流程仅支持通过/驳回");
            }
        } else if (ReturnRequestStatus.REMOTE_PENDING_B_CONFIRM.equals(row.getStatus())) {
            if (!staffStoreId.equals(row.getTargetStoreId())) {
                throw new BusinessException("仅B店店员可确认交接");
            }
            if (!"CONFIRM".equals(action)) {
                throw new BusinessException("当前流程仅支持B店确认交接");
            }
            finalizeReturn(order, row.getVehicleId(), row.getTargetStoreId());
            row.setStatus(ReturnRequestStatus.COMPLETED);
            row.setCompletedTime(LocalDateTime.now());
            row.setBStaffId(staffId);
            append = "B店确认交接，异地还车完成";
        } else {
            throw new BusinessException("当前还车申请状态不允许处理");
        }

        row.setStaffRemark(trimToNull(request.staffRemark()));
        row.setProgressLog(appendLog(row.getProgressLog(), append));
        aeReturnRequestRepository.update(row);
    }

    @Override
    public List<ReturnRequestItemView> listAdminRequests(Long scopedStoreId) {
        if (scopedStoreId == null) {
            return aeReturnRequestRepository.findAllForAdmin();
        }
        return aeReturnRequestRepository.findAllForAdmin(scopedStoreId);
    }

    private void finalizeReturn(AeOrder order, Long vehicleId, Long targetStoreId) {
        // 客户已完成还车交接，但仍需后续核验/结算
        dictService.ensureOrderStatusExists(OrderStatus.WAIT_CHECK);
        aeOrderRepository.updateOrderStatus(order.getId(), OrderStatus.WAIT_CHECK);
        dictService.ensureVehicleStatusExists(VehicleStatus.PENDING_DISPATCH);
        aeVehicleRepository.updateStoreAndStatus(vehicleId, targetStoreId, VehicleStatus.PENDING_DISPATCH);
    }

    private String normalizeReturnType(String raw) {
        String value = raw == null ? "" : raw.trim().toUpperCase();
        if (!"LOCAL".equals(value) && !"REMOTE".equals(value)) {
            throw new BusinessException("还车类型仅支持 LOCAL / REMOTE");
        }
        return value;
    }

    private String normalizeAction(String raw) {
        String value = raw == null ? "" : raw.trim().toUpperCase();
        if (!"APPROVE".equals(value) && !"REJECT".equals(value) && !"CONFIRM".equals(value)) {
            throw new BusinessException("处理动作仅支持 APPROVE / REJECT / CONFIRM");
        }
        return value;
    }

    private Long resolveTargetStoreId(String returnType, Long orderReturnStoreId, Long requestTargetStoreId) {
        if ("LOCAL".equals(returnType)) {
            return orderReturnStoreId;
        }
        return requestTargetStoreId;
    }

    private String trimToNull(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        return value.isEmpty() ? null : value;
    }

    private String buildLog(String text) {
        return LOG_TIME.format(LocalDateTime.now()) + " " + text;
    }

    private String appendLog(String existing, String text) {
        String tail = buildLog(text);
        if (existing == null || existing.isBlank()) {
            return tail;
        }
        return existing + "\n" + tail;
    }
}
