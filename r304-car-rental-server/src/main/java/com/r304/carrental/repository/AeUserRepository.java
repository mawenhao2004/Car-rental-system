package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminUserSaveRequest;
import com.r304.carrental.domain.dto.AdminUserItemView;
import com.r304.carrental.domain.entity.AeUser;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeUserRepository {

    private static final String USER_COLUMNS = """
            id, role, admin_type, store_id, phone, nickname, real_name, real_name_status, id_card,
            password_hash, login_token, login_token_expires_at, last_active_time, avatar, status
            """;

    private final JdbcTemplate jdbcTemplate;

    public AeUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeUser> findByPhone(String phone) {
        List<AeUser> results = jdbcTemplate.query(
                """
                select %s
                from ae_user
                where phone = ?
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class),
                phone
        );
        return results.stream().findFirst();
    }

    public Optional<AeUser> findTenantByPhone(String phone) {
        List<AeUser> results = jdbcTemplate.query(
                """
                select %s
                from ae_user
                where phone = ?
                  and role = 'user'
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class),
                phone
        );
        return results.stream().findFirst();
    }

    public Optional<AeUser> findById(Long id) {
        List<AeUser> results = jdbcTemplate.query(
                """
                select %s
                from ae_user
                where id = ?
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class),
                id
        );
        return results.stream().findFirst();
    }

    public Long insertTenantUser(String phone, String nickname, String passwordHash) {
        jdbcTemplate.update(
                """
                insert into ae_user(role, phone, nickname, password_hash, real_name_status, status, avatar, last_login_time, create_time, update_time)
                values ('user', ?, ?, ?, 0, 1, 'assets/avatar/default-user.png', now(), now(), now())
                """,
                phone, nickname, passwordHash
        );
        return jdbcTemplate.queryForObject("select id from ae_user where phone = ? and role = 'user'", Long.class, phone);
    }

    public void updateLastLoginTime(Long userId) {
        jdbcTemplate.update(
                "update ae_user set last_login_time = now(), update_time = now() where id = ?",
                userId
        );
    }

    public Integer countAll() {
        return jdbcTemplate.queryForObject("select count(1) from ae_user", Integer.class);
    }

    public List<AdminUserItemView> findAllForAdmin() {
        return jdbcTemplate.query(
                """
                select u.id, u.role, u.admin_type, u.phone, u.nickname, u.real_name, u.id_card, u.real_name_status, u.status,
                       u.store_id,
                       s.store_name,
                       case when u.role = 'admin' then 'admin' else 'user' end as account_kind
                  from ae_user u
             left join ae_store s on s.id = u.store_id
                 order by u.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminUserItemView.class)
        );
    }

    public void insertAdminManagedUser(AdminUserSaveRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_user(role, admin_type, store_id, phone, nickname, password_hash, real_name, id_card, real_name_status, status, avatar, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'assets/avatar/default-user.png', now(), now())
                """,
                request.role(), request.adminType(), request.storeId(),
                request.phone(), request.nickname(), request.password(), request.realName(), request.idCard(),
                request.realNameStatus(), request.status()
        );
    }

    public void updateAdminManagedUser(AdminUserSaveRequest request) {
        jdbcTemplate.update(
                """
                update ae_user
                   set role = ?, admin_type = ?, store_id = ?, phone = ?, nickname = ?, real_name = ?, id_card = ?, real_name_status = ?, status = ?, update_time = now()
                 where id = ?
                """,
                request.role(), request.adminType(), request.storeId(), request.phone(), request.nickname(),
                request.realName(), request.idCard(), request.realNameStatus(), request.status(), request.id()
        );
    }

    public void updateAdminManagedUserWithPassword(AdminUserSaveRequest request) {
        jdbcTemplate.update(
                """
                update ae_user
                   set role = ?, admin_type = ?, store_id = ?, phone = ?, nickname = ?, password_hash = ?, real_name = ?, id_card = ?, real_name_status = ?, status = ?, update_time = now()
                 where id = ?
                """,
                request.role(), request.adminType(), request.storeId(), request.phone(), request.nickname(),
                request.password(), request.realName(), request.idCard(), request.realNameStatus(), request.status(), request.id()
        );
    }

    public Optional<AeUser> findAdminByAccount(String account) {
        List<AeUser> results = jdbcTemplate.query(
                """
                select %s
                  from ae_user
                 where role = 'admin'
                   and status = 1
                   and (phone = ? or nickname = ?)
                 limit 1
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class),
                account,
                account
        );
        return results.stream().findFirst();
    }

    public Optional<AeUser> findFirstEnabledAdmin() {
        List<AeUser> results = jdbcTemplate.query(
                """
                select %s
                  from ae_user
                 where role = 'admin'
                   and status = 1
                 order by case when admin_type = 'SYSTEM' or admin_type is null then 0 else 1 end, id asc
                 limit 1
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class)
        );
        return results.stream().findFirst();
    }

    public Optional<AeUser> findActiveAdminById(Long id) {
        List<AeUser> results = jdbcTemplate.query(
                """
                select %s
                  from ae_user
                 where id = ?
                   and role = 'admin'
                   and status = 1
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class),
                id
        );
        return results.stream().findFirst();
    }

    public void updateStatus(Long userId, Integer status) {
        jdbcTemplate.update("update ae_user set status = ?, update_time = now() where id = ?", status, userId);
    }

    public void updateRealNameStatus(Long userId, Integer realNameStatus) {
        jdbcTemplate.update(
                "update ae_user set real_name_status = ?, update_time = now() where id = ?",
                realNameStatus,
                userId
        );
    }

    public void updateRealIdentity(Long userId, String realName, String idCard) {
        jdbcTemplate.update(
                """
                update ae_user
                   set real_name = ?, id_card = ?, real_name_status = 1, update_time = now()
                 where id = ?
                """,
                realName,
                idCard,
                userId
        );
    }

    public Optional<AeUser> findByValidToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        List<AeUser> rows = jdbcTemplate.query(
                """
                select %s
                  from ae_user
                 where login_token = ?
                   and login_token_expires_at > now()
                   and status = 1
                """.formatted(USER_COLUMNS),
                BeanPropertyRowMapper.newInstance(AeUser.class),
                token.trim()
        );
        return rows.stream().findFirst();
    }

    public int updateLoginToken(Long userId, String token, LocalDateTime expiresAt, LocalDateTime lastActiveTime) {
        return jdbcTemplate.update(
                """
                update ae_user
                   set login_token = ?, login_token_expires_at = ?, last_active_time = ?, update_time = now()
                 where id = ?
                """,
                token,
                expiresAt,
                lastActiveTime,
                userId
        );
    }

    public int clearLoginToken(Long userId) {
        return jdbcTemplate.update(
                """
                update ae_user
                   set login_token = null, login_token_expires_at = null, update_time = now()
                 where id = ?
                """,
                userId
        );
    }

    public int touchLastActiveTime(Long userId) {
        return jdbcTemplate.update(
                "update ae_user set last_active_time = now(), update_time = now() where id = ?",
                userId
        );
    }

    public void updateTenantPassword(Long userId, String passwordHash) {
        jdbcTemplate.update(
                """
                update ae_user
                   set password_hash = ?, login_token = null, login_token_expires_at = null,
                       update_time = now()
                 where id = ?
                   and role = 'user'
                """,
                passwordHash,
                userId
        );
    }
}
