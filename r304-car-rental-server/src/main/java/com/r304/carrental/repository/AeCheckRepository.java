package com.r304.carrental.repository;

import com.r304.carrental.domain.entity.AeCheck;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeCheckRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeCheckRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeCheck> findByOrderId(Long orderId) {
        List<AeCheck> results = jdbcTemplate.query(
                """
                select id, order_id, check_type, start_mileage, end_mileage, damage_amount, damage_desc,
                       damage_image_path, staff_checker_id, check_time, remark
                  from ae_check
                 where order_id = ?
                """,
                BeanPropertyRowMapper.newInstance(AeCheck.class),
                orderId
        );
        return results.stream().findFirst();
    }

    public void save(AeCheck aeCheck) {
        jdbcTemplate.update(
                """
                insert into ae_check(order_id, check_type, start_mileage, end_mileage, damage_amount, damage_desc,
                                     damage_image_path, staff_checker_id, check_time, remark)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                aeCheck.getOrderId(), aeCheck.getCheckType(), aeCheck.getStartMileage(), aeCheck.getEndMileage(),
                aeCheck.getDamageAmount(), aeCheck.getDamageDesc(), aeCheck.getDamageImagePath(),
                aeCheck.getStaffCheckerId(), aeCheck.getCheckTime(), aeCheck.getRemark()
        );
    }

    public void update(AeCheck aeCheck) {
        jdbcTemplate.update(
                """
                update ae_check
                   set check_type = ?,
                       start_mileage = ?,
                       end_mileage = ?,
                       damage_amount = ?,
                       damage_desc = ?,
                       damage_image_path = ?,
                       staff_checker_id = ?,
                       check_time = ?,
                       remark = ?
                 where id = ?
                """,
                aeCheck.getCheckType(), aeCheck.getStartMileage(), aeCheck.getEndMileage(), aeCheck.getDamageAmount(),
                aeCheck.getDamageDesc(), aeCheck.getDamageImagePath(), aeCheck.getStaffCheckerId(),
                aeCheck.getCheckTime(), aeCheck.getRemark(), aeCheck.getId()
        );
    }
}
