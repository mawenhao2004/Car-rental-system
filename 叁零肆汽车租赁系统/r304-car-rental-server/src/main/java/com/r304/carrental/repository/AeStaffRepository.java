package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminUserItemView;
import com.r304.carrental.domain.entity.AeStaff;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeStaffRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeStaffRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeStaff> findByUsername(String username) {
        List<AeStaff> rows = jdbcTemplate.query(
                """
                select id, store_id, username, password_hash, login_token, login_token_expires_at, status
                  from ae_staff
                 where username = ?
                """,
                BeanPropertyRowMapper.newInstance(AeStaff.class),
                username.trim()
        );
        return rows.stream().findFirst();
    }

    public Optional<AeStaff> findByValidToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        List<AeStaff> rows = jdbcTemplate.query(
                """
                select id, store_id, username, password_hash, login_token, login_token_expires_at, status
                  from ae_staff
                 where login_token = ?
                   and login_token_expires_at > now()
                   and status = 1
                """,
                BeanPropertyRowMapper.newInstance(AeStaff.class),
                token.trim()
        );
        return rows.stream().findFirst();
    }

    public Optional<String> findUsernameByStoreId(Long storeId) {
        List<String> rows = jdbcTemplate.query(
                "select username from ae_staff where store_id = ? limit 1",
                (rs, rowNum) -> rs.getString("username"),
                storeId
        );
        return rows.stream().findFirst();
    }

    public int updateToken(Long staffId, String token, LocalDateTime expiresAt) {
        return jdbcTemplate.update(
                """
                update ae_staff
                   set login_token = ?, login_token_expires_at = ?, update_time = now()
                 where id = ?
                """,
                token,
                expiresAt,
                staffId
        );
    }

    public int clearToken(Long staffId) {
        return jdbcTemplate.update(
                """
                update ae_staff
                   set login_token = null, login_token_expires_at = null, update_time = now()
                 where id = ?
                """,
                staffId
        );
    }

    public int updateUsername(Long storeId, String username) {
        return jdbcTemplate.update(
                "update ae_staff set username = ?, update_time = now() where store_id = ?",
                username.trim(),
                storeId
        );
    }

    public void deleteByStoreId(Long storeId) {
        jdbcTemplate.update("delete from ae_staff where store_id = ?", storeId);
    }

    public void insert(Long storeId, String username, String passwordHash) {
        jdbcTemplate.update(
                """
                insert into ae_staff(store_id, username, password_hash, status, create_time, update_time)
                values (?, ?, ?, 1, now(), now())
                """,
                storeId,
                username.trim(),
                passwordHash
        );
    }

    public List<AdminUserItemView> findAllForAdminUserListView() {
        return jdbcTemplate.query(
                """
                select sf.id as id,
                       'staff' as role,
                       '' as phone,
                       sf.username as nickname,
                       0 as real_name_status,
                       sf.status as status,
                       s.id as store_id,
                       s.store_name as store_name,
                       'staff' as account_kind
                  from ae_staff sf
                  join ae_store s on s.id = sf.store_id
                 order by sf.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminUserItemView.class)
        );
    }

    public int disableByStoreId(Long storeId) {
        return jdbcTemplate.update(
                """
                update ae_staff
                   set status = 0,
                       login_token = null,
                       login_token_expires_at = null,
                       update_time = now()
                 where store_id = ?
                """,
                storeId
        );
    }

    public boolean existsUsernameForOtherStore(String username, Long excludeStoreId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                select count(1) from ae_staff
                 where username = ?
                   and store_id <> ?
                """,
                Integer.class,
                username.trim(),
                excludeStoreId
        );
        return count != null && count > 0;
    }
}
