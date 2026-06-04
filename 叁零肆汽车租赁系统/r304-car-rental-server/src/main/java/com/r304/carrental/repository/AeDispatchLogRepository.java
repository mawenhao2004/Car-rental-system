package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.DispatchLogCreateRequest;
import com.r304.carrental.domain.dto.DispatchLogItemView;
import java.util.List;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeDispatchLogRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeDispatchLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(Long storeId, Long staffId, DispatchLogCreateRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_dispatch_log(
                    store_id, staff_id, vehicle_id, plate_no, brand, model_name,
                    action_text, target_store_id, target_store_name, order_id, create_time
                ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now())
                """,
                storeId,
                staffId,
                request.vehicleId(),
                request.plateNo(),
                request.brand(),
                request.modelName(),
                request.actionText(),
                request.targetStoreId(),
                request.targetStoreName(),
                request.orderId()
        );
    }

    public List<DispatchLogItemView> listByStoreId(Long storeId, int limit) {
        return jdbcTemplate.query(
                """
                select id, store_id, staff_id, vehicle_id, plate_no, brand, model_name,
                       action_text, target_store_id, target_store_name, order_id, create_time
                  from ae_dispatch_log
                 where store_id = ?
                 order by create_time desc, id desc
                 limit ?
                """,
                BeanPropertyRowMapper.newInstance(DispatchLogItemView.class),
                storeId,
                limit
        );
    }
}
