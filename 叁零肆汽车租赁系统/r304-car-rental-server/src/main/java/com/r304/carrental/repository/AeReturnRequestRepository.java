package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.ReturnRequestItemView;
import com.r304.carrental.domain.entity.AeReturnRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeReturnRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeReturnRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeReturnRequest> findById(Long id) {
        List<AeReturnRequest> rows = jdbcTemplate.query(
                """
                select id, order_id, vehicle_id, user_id, pickup_store_id, target_store_id,
                       return_type, desired_city, desired_address, status, tenant_remark, staff_remark, progress_log,
                       a_staff_id, b_staff_id, completed_time, create_time, update_time
                  from ae_return_request
                 where id = ?
                """,
                BeanPropertyRowMapper.newInstance(AeReturnRequest.class),
                id
        );
        return rows.stream().findFirst();
    }

    public Optional<AeReturnRequest> findLatestActiveByOrderId(Long orderId) {
        List<AeReturnRequest> rows = jdbcTemplate.query(
                """
                select id, order_id, vehicle_id, user_id, pickup_store_id, target_store_id,
                       return_type, desired_city, desired_address, status, tenant_remark, staff_remark, progress_log,
                       a_staff_id, b_staff_id, completed_time, create_time, update_time
                  from ae_return_request
                 where order_id = ?
                   and status not in ('COMPLETED', 'REJECTED')
                 order by id desc
                 limit 1
                """,
                BeanPropertyRowMapper.newInstance(AeReturnRequest.class),
                orderId
        );
        return rows.stream().findFirst();
    }

    public Long insert(AeReturnRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_return_request(order_id, vehicle_id, user_id, pickup_store_id, target_store_id,
                                              return_type, desired_city, desired_address, status, tenant_remark, staff_remark, progress_log,
                                              a_staff_id, b_staff_id, completed_time, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(), now())
                """,
                request.getOrderId(), request.getVehicleId(), request.getUserId(), request.getPickupStoreId(),
                request.getTargetStoreId(), request.getReturnType(), request.getDesiredCity(), request.getDesiredAddress(),
                request.getStatus(), request.getTenantRemark(), request.getStaffRemark(), request.getProgressLog(),
                request.getAStaffId(), request.getBStaffId(),
                request.getCompletedTime()
        );
        return jdbcTemplate.queryForObject("select last_insert_id()", Long.class);
    }

    public void update(AeReturnRequest request) {
        jdbcTemplate.update(
                """
                update ae_return_request
                   set target_store_id = ?,
                       status = ?,
                       staff_remark = ?,
                       progress_log = ?,
                       a_staff_id = ?,
                       b_staff_id = ?,
                       completed_time = ?,
                       update_time = now()
                 where id = ?
                """,
                request.getTargetStoreId(), request.getStatus(), request.getStaffRemark(), request.getProgressLog(),
                request.getAStaffId(), request.getBStaffId(), request.getCompletedTime(), request.getId()
        );
    }

    public List<ReturnRequestItemView> findByUserId(Long userId) {
        return jdbcTemplate.query(buildViewSql() + " where rr.user_id = ? order by rr.id desc",
                BeanPropertyRowMapper.newInstance(ReturnRequestItemView.class), userId);
    }

    public List<ReturnRequestItemView> findForStaffStore(Long storeId) {
        return jdbcTemplate.query(
                buildViewSql() + """
                 where (rr.pickup_store_id = ? and rr.status in ('LOCAL_PENDING_AUDIT', 'REMOTE_PENDING_A_AUDIT', 'REMOTE_PENDING_ASSIGN'))
                    or (rr.target_store_id = ? and rr.status = 'REMOTE_PENDING_B_CONFIRM')
                 order by rr.id desc
                """,
                BeanPropertyRowMapper.newInstance(ReturnRequestItemView.class),
                storeId, storeId
        );
    }

    public List<ReturnRequestItemView> findAllForAdmin() {
        return jdbcTemplate.query(buildViewSql() + " order by rr.id desc",
                BeanPropertyRowMapper.newInstance(ReturnRequestItemView.class));
    }

    public List<ReturnRequestItemView> findAllForAdmin(Long storeId) {
        return jdbcTemplate.query(
                buildViewSql() + """
                 where rr.pickup_store_id = ? or rr.target_store_id = ?
                 order by rr.id desc
                """,
                BeanPropertyRowMapper.newInstance(ReturnRequestItemView.class),
                storeId, storeId
        );
    }

    public int countPendingByStoreId(Long storeId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                select count(1)
                  from ae_return_request rr
                 where rr.status not in ('COMPLETED', 'REJECTED')
                   and (rr.pickup_store_id = ? or rr.target_store_id = ?)
                """,
                Integer.class,
                storeId,
                storeId
        );
        return count == null ? 0 : count;
    }

    private String buildViewSql() {
        return """
                select rr.id, rr.order_id, o.order_no, o.order_status, rr.vehicle_id, concat(v.brand, ' ', v.model_name) as vehicle_name,
                       v.plate_no, rr.user_id, u.phone as customer_phone, rr.pickup_store_id, ps.store_name as pickup_store_name,
                       rr.target_store_id, ts.store_name as target_store_name, rr.return_type, rr.desired_city, rr.desired_address, rr.status,
                       rr.tenant_remark, rr.staff_remark, rr.progress_log, rr.a_staff_id, rr.b_staff_id,
                       rr.completed_time, rr.create_time, rr.update_time
                  from ae_return_request rr
                  join ae_order o on o.id = rr.order_id
                  join ae_vehicle v on v.id = rr.vehicle_id
                  join ae_user u on u.id = rr.user_id
                  join ae_store ps on ps.id = rr.pickup_store_id
             left join ae_store ts on ts.id = rr.target_store_id
                """;
    }
}
