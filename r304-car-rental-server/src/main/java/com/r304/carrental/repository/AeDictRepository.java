package com.r304.carrental.repository;

import com.r304.carrental.domain.entity.AeDict;
import com.r304.carrental.domain.dto.AdminBrandLogoOptionView;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeDictRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeDictRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeDict> findFirstByType(String type) {
        List<AeDict> results = jdbcTemplate.query(
                "select id, type, label, value, sort_no, remark from ae_dict where type = ? order by sort_no asc, id asc limit 1",
                BeanPropertyRowMapper.newInstance(AeDict.class),
                type
        );
        return results.stream().findFirst();
    }

    public boolean existsByTypeAndValue(String type, String value) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from ae_dict where type = ? and value = ?",
                Integer.class,
                type,
                value
        );
        return count != null && count > 0;
    }

    public int updateFirstValueByType(String type, String value) {
        return jdbcTemplate.update(
                """
                update ae_dict
                   set value = ?, update_time = now()
                 where type = ?
                 order by sort_no asc, id asc
                 limit 1
                """,
                value, type
        );
    }

    public void insertTypeValue(String type, String label, String value, Integer sortNo, String remark) {
        jdbcTemplate.update(
                """
                insert into ae_dict(type, label, value, sort_no, remark, create_time, update_time)
                values (?, ?, ?, ?, ?, now(), now())
                """,
                type, label, value, sortNo, remark
        );
    }

    public List<AdminBrandLogoOptionView> findBrandLogoMappings(String type) {
        return jdbcTemplate.query(
                """
                select label as brand, value as logo
                  from ae_dict
                 where type = ?
                   and label is not null
                   and label <> ''
                   and value is not null
                   and value <> ''
                 order by update_time desc, id desc
                """,
                (rs, rowNum) -> new AdminBrandLogoOptionView(
                        rs.getString("brand"),
                        rs.getString("logo")
                ),
                type
        );
    }

    public void upsertBrandLogoMapping(String type, String brand, String logo) {
        int updated = jdbcTemplate.update(
                """
                update ae_dict
                   set value = ?, update_time = now()
                 where type = ?
                   and lower(label) = lower(?)
                """,
                logo, type, brand
        );
        if (updated > 0) {
            return;
        }
        Integer maxSort = jdbcTemplate.queryForObject(
                "select coalesce(max(sort_no), 0) from ae_dict where type = ?",
                Integer.class,
                type
        );
        jdbcTemplate.update(
                """
                insert into ae_dict(type, label, value, sort_no, remark, create_time, update_time)
                values (?, ?, ?, ?, '品牌 logo 映射', now(), now())
                """,
                type, brand, logo, (maxSort == null ? 0 : maxSort) + 1
        );
    }
}
