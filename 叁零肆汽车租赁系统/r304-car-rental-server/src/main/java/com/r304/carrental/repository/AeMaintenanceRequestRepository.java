package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminMaintenanceRequestCreateRequest;
import com.r304.carrental.domain.dto.AdminMaintenanceRequestItemView;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeMaintenanceRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeMaintenanceRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AdminMaintenanceRequestItemView> findAllForAdmin() {
        return jdbcTemplate.query(baseQuery() + " order by r.create_time desc, r.id desc",
                BeanPropertyRowMapper.newInstance(AdminMaintenanceRequestItemView.class));
    }

    public List<AdminMaintenanceRequestItemView> findAllForAdmin(Long storeId) {
        return jdbcTemplate.query(baseQuery() + " where r.store_id = ? order by r.create_time desc, r.id desc",
                BeanPropertyRowMapper.newInstance(AdminMaintenanceRequestItemView.class),
                storeId);
    }

    public Optional<AdminMaintenanceRequestItemView> findById(Long id) {
        List<AdminMaintenanceRequestItemView> rows = jdbcTemplate.query(
                baseQuery() + " where r.id = ?",
                BeanPropertyRowMapper.newInstance(AdminMaintenanceRequestItemView.class),
                id
        );
        return rows.stream().findFirst();
    }

    public void insert(Long storeId, Long requesterAdminId, AdminMaintenanceRequestCreateRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_maintenance_request(store_id, requester_admin_id, vehicle_id, cost_type, issue_desc,
                                                   estimated_cost, occurred_time, status, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, 'PENDING', now(), now())
                """,
                storeId,
                requesterAdminId,
                request.vehicleId(),
                request.costType(),
                request.issueDesc(),
                request.estimatedCost(),
                Timestamp.valueOf(request.occurredTime() == null ? LocalDateTime.now() : request.occurredTime())
        );
    }

    public void approve(Long id, Long reviewerAdminId, java.math.BigDecimal actualCost, String reviewerNote) {
        jdbcTemplate.update(
                """
                update ae_maintenance_request
                   set status = 'APPROVED',
                       reviewer_admin_id = ?,
                       actual_cost = ?,
                       reviewer_note = ?,
                       review_time = now(),
                       update_time = now()
                 where id = ?
                """,
                reviewerAdminId, actualCost, reviewerNote, id
        );
    }

    public void reject(Long id, Long reviewerAdminId, String reviewerNote) {
        jdbcTemplate.update(
                """
                update ae_maintenance_request
                   set status = 'REJECTED',
                       reviewer_admin_id = ?,
                       reviewer_note = ?,
                       review_time = now(),
                       update_time = now()
                 where id = ?
                """,
                reviewerAdminId, reviewerNote, id
        );
    }

    private String baseQuery() {
        return """
                select r.id, r.store_id, s.store_name, r.requester_admin_id,
                       coalesce(req.nickname, req.phone, cast(r.requester_admin_id as char)) as requester_name,
                       r.vehicle_id, concat(v.brand, ' ', v.model_name) as vehicle_name, v.plate_no,
                       r.cost_type, r.issue_desc, r.estimated_cost, r.occurred_time,
                       r.status, r.reviewer_admin_id,
                       coalesce(reviewer.nickname, reviewer.phone, cast(r.reviewer_admin_id as char)) as reviewer_name,
                       r.actual_cost, r.reviewer_note, r.create_time, r.review_time
                  from ae_maintenance_request r
                  join ae_store s on s.id = r.store_id
                  join ae_vehicle v on v.id = r.vehicle_id
             left join ae_user req on req.id = r.requester_admin_id
             left join ae_user reviewer on reviewer.id = r.reviewer_admin_id
                """;
    }
}
