package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.VehicleCostItemView;
import com.r304.carrental.domain.dto.VehicleCostSaveRequest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VehicleCostRepository {

    private final JdbcTemplate jdbcTemplate;

    public VehicleCostRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<VehicleCostItemView> findForAdmin(Long storeId, String costType) {
        StringBuilder sql = new StringBuilder("""
                select c.id, c.vehicle_id,
                       concat(v.brand, ' ', v.model_name) as vehicle_name,
                       v.plate_no,
                       c.store_id, s.store_name,
                       c.cost_type, c.amount, c.description, c.cost_time
                  from ae_vehicle_cost c
                  join ae_vehicle v on v.id = c.vehicle_id
                  join ae_store s on s.id = c.store_id
                 where 1 = 1
                """);
        List<Object> args = new ArrayList<>();
        if (storeId != null) {
            sql.append(" and c.store_id = ? ");
            args.add(storeId);
        }
        if (costType != null && !costType.trim().isEmpty()) {
            sql.append(" and c.cost_type = ? ");
            args.add(costType.trim());
        }
        sql.append(" order by c.cost_time desc, c.id desc ");
        return jdbcTemplate.query(sql.toString(), BeanPropertyRowMapper.newInstance(VehicleCostItemView.class), args.toArray());
    }

    public void save(VehicleCostSaveRequest request) {
        if (request.id() == null) {
            jdbcTemplate.update(
                    """
                    insert into ae_vehicle_cost(vehicle_id, store_id, cost_type, amount, description, cost_time, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, now(), now())
                    """,
                    request.vehicleId(),
                    request.storeId(),
                    request.costType(),
                    request.amount(),
                    request.description(),
                    Timestamp.valueOf(request.costTime() == null ? LocalDateTime.now() : request.costTime())
            );
            return;
        }
        jdbcTemplate.update(
                """
                update ae_vehicle_cost
                   set vehicle_id = ?,
                       store_id = ?,
                       cost_type = ?,
                       amount = ?,
                       description = ?,
                       cost_time = ?,
                       update_time = now()
                 where id = ?
                """,
                request.vehicleId(),
                request.storeId(),
                request.costType(),
                request.amount(),
                request.description(),
                Timestamp.valueOf(request.costTime() == null ? LocalDateTime.now() : request.costTime()),
                request.id()
        );
    }
}
