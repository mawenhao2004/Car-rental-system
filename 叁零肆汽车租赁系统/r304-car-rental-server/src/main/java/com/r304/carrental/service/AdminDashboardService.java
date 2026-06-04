package com.r304.carrental.service;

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
import com.r304.carrental.domain.dto.AdminStoreBusinessLogItemView;
import com.r304.carrental.domain.dto.AdminStoreItemView;
import com.r304.carrental.domain.dto.AdminStoreDetailView;
import com.r304.carrental.domain.dto.AdminStoreRevenueSummaryView;
import com.r304.carrental.domain.dto.AdminUserSaveRequest;
import com.r304.carrental.domain.dto.AdminUserItemView;
import com.r304.carrental.domain.dto.AdminRevenueTrendPointView;
import com.r304.carrental.domain.dto.AdminVehicleSaveRequest;
import com.r304.carrental.domain.dto.AdminVehicleItemView;
import com.r304.carrental.domain.dto.VehicleCostItemView;
import com.r304.carrental.domain.dto.VehicleCostSaveRequest;
import com.r304.carrental.common.web.PageResult;
import java.util.List;

public interface AdminDashboardService {
    AdminDashboardView getDashboard(AdminDataScope scope);

    PageResult<AdminOrderItemView> listOrders(AdminOrderQuery query, AdminDataScope scope, int page, int pageSize);

    PageResult<AdminFinanceItemView> listFinances(AdminFinanceQuery query, AdminDataScope scope, int page, int pageSize);

    List<AdminUserItemView> listUsers(AdminDataScope scope);

    List<AdminStoreCustomerItemView> listStoreCustomers(AdminDataScope scope);

    List<AdminStoreItemView> listStores(AdminDataScope scope);

    List<AdminStoreBusinessLogItemView> listStoreBusinessLogs(Long storeId, AdminDataScope scope);

    List<AdminVehicleItemView> listVehicles(AdminDataScope scope);

    List<AdminBrandLogoOptionView> listBrandLogoOptions(AdminDataScope scope);

    List<AdminStoreRevenueSummaryView> listStoreRevenueSummary(AdminDataScope scope);

    AdminStoreDetailView getStoreDetail(Long storeId, AdminDataScope scope);

    List<AdminRevenueTrendPointView> listRevenueTrend(String granularity, AdminDataScope scope);

    List<VehicleCostItemView> listVehicleCosts(Long storeId, String costType, AdminDataScope scope);

    void saveVehicleCost(VehicleCostSaveRequest request, AdminDataScope scope);

    void saveUser(AdminUserSaveRequest request, AdminDataScope scope);

    void updateUserStatus(Long userId, Integer status, AdminDataScope scope);

    void saveStore(AdminStoreSaveRequest request, AdminDataScope scope);

    void saveVehicle(AdminVehicleSaveRequest request, AdminDataScope scope);

    int replaceVehicleBrandLogo(AdminBrandLogoReplaceRequest request, AdminDataScope scope);

    List<AdminDispatchRequestItemView> listDispatchRequests(AdminDataScope scope);

    void createDispatchRequest(AdminDispatchRequestCreateRequest request, AdminDataScope scope);

    void reviewDispatchRequest(Long requestId, AdminDispatchRequestReviewRequest request, AdminDataScope scope);

    List<AdminMaintenanceRequestItemView> listMaintenanceRequests(AdminDataScope scope);

    void createMaintenanceRequest(AdminMaintenanceRequestCreateRequest request, AdminDataScope scope);

    void reviewMaintenanceRequest(Long requestId, AdminMaintenanceRequestReviewRequest request, AdminDataScope scope);
}
