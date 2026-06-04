package com.r304.carrental.repository;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeVehicleFavoriteRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeVehicleFavoriteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Long> findVehicleIdsByUserId(Long userId) {
        return jdbcTemplate.query(
                """
                select vehicle_id
                  from ae_vehicle_favorite
                 where user_id = ?
                 order by create_time desc, id desc
                """,
                (rs, rowNum) -> rs.getLong("vehicle_id"),
                userId
        );
    }

    public boolean exists(Long userId, Long vehicleId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                select count(1)
                  from ae_vehicle_favorite
                 where user_id = ?
                   and vehicle_id = ?
                """,
                Integer.class,
                userId,
                vehicleId
        );
        return count != null && count > 0;
    }

    public void insert(Long userId, Long vehicleId) {
        jdbcTemplate.update(
                """
                insert into ae_vehicle_favorite(user_id, vehicle_id, create_time)
                values (?, ?, now())
                """,
                userId,
                vehicleId
        );
    }

    public void delete(Long userId, Long vehicleId) {
        jdbcTemplate.update(
                "delete from ae_vehicle_favorite where user_id = ? and vehicle_id = ?",
                userId,
                vehicleId
        );
    }
}
