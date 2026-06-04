package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminDispatchRequestCreateRequest;
import com.r304.carrental.domain.dto.AdminDispatchRequestItemView;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeDispatchRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeDispatchRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AdminDispatchRequestItemView> findAllForAdmin() {
        return jdbcTemplate.query(baseQuery() + " order by r.create_time desc, r.id desc",
                BeanPropertyRowMapper.newInstance(AdminDispatchRequestItemView.class));
    }

    public List<AdminDispatchRequestItemView> findAllForAdmin(Long storeId) {
        return jdbcTemplate.query(baseQuery() + " where r.store_id = ? order by r.create_time desc, r.id desc",
                BeanPropertyRowMapper.newInstance(AdminDispatchRequestItemView.class),
                storeId);
    }

    public Optional<AdminDispatchRequestItemView> findById(Long requestId) {
        List<AdminDispatchRequestItemView> rows = jdbcTemplate.query(
                baseQuery() + " where r.id = ?",
                BeanPropertyRowMapper.newInstance(AdminDispatchRequestItemView.class),
                requestId
        );
        return rows.stream().findFirst();
    }

    public void insert(Long storeId, Long requesterAdminId, AdminDispatchRequestCreateRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_dispatch_request(store_id, requester_admin_id, target_model_name, desired_count,
                                                urgency_level, reason, status, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, 'PENDING', now(), now())
                """,
                storeId, requesterAdminId, request.targetModelName(), request.desiredCount(),
                request.urgencyLevel(), request.reason()
        );
    }

    public void approve(Long requestId, Long reviewerAdminId, Long vehicleId, String reviewerNote) {
        jdbcTemplate.update(
                """
                update ae_dispatch_request
                   set status = 'APPROVED',
                       reviewer_admin_id = ?,
                       vehicle_id = ?,
                       reviewer_note = ?,
                       review_time = now(),
                       update_time = now()
                 where id = ?
                """,
                reviewerAdminId, vehicleId, reviewerNote, requestId
        );
    }

    public void reject(Long requestId, Long reviewerAdminId, String reviewerNote) {
        jdbcTemplate.update(
                """
                update ae_dispatch_request
                   set status = 'REJECTED',
                       reviewer_admin_id = ?,
                       reviewer_note = ?,
                       review_time = now(),
                       update_time = now()
                 where id = ?
                """,
                reviewerAdminId, reviewerNote, requestId
        );
    }

    private String baseQuery() {
        return """
                select r.id, r.store_id, s.store_name, r.requester_admin_id,
                       coalesce(req.nickname, req.phone, cast(r.requester_admin_id as char)) as requester_name,
                       r.target_model_name, r.desired_count, r.urgency_level, r.reason, r.status,
                       r.reviewer_admin_id,
                       coalesce(reviewer.nickname, reviewer.phone, cast(r.reviewer_admin_id as char)) as reviewer_name,
                       r.vehicle_id, v.vehicle_no, v.plate_no, r.reviewer_note, r.create_time, r.review_time
                  from ae_dispatch_request r
                  join ae_store s on s.id = r.store_id
             left join ae_user req on req.id = r.requester_admin_id
             left join ae_user reviewer on reviewer.id = r.reviewer_admin_id
             left join ae_vehicle v on v.id = r.vehicle_id
                """;
    }
}
