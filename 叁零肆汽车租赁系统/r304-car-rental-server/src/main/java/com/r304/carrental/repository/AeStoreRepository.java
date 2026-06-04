package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminStoreSaveRequest;
import com.r304.carrental.domain.dto.AdminStoreBusinessLogItemView;
import com.r304.carrental.domain.dto.StoreBusinessStatusView;
import com.r304.carrental.domain.dto.AdminStoreItemView;
import com.r304.carrental.domain.dto.StoreMapView;
import com.r304.carrental.domain.dto.TenantStoreOptionView;
import com.r304.carrental.domain.entity.AeStore;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeStoreRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeStoreRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeStore> findById(Long id) {
        List<AeStore> results = jdbcTemplate.query(
                """
                select id, store_name, contact_name, contact_phone, province, city, district, address, lng, lat, status
                from ae_store
                where id = ?
                """,
                BeanPropertyRowMapper.newInstance(AeStore.class),
                id
        );
        return results.stream().findFirst();
    }

    public List<StoreMapView> findAllForMap() {
        return jdbcTemplate.query(
                """
                select s.id, s.store_name, s.contact_phone, s.address, s.lng, s.lat,
                       count(v.id) as vehicle_count,
                       coalesce(sum(case when v.status = '0' then 1 else 0 end), 0) as available_count,
                       s.status,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'OPEN' and date(l.action_time) = curdate()
                       ) as business_start_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'PAUSE' and date(l.action_time) = curdate()
                       ) as business_pause_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id
                       ) as last_business_action_time
                  from ae_store s
             left join ae_vehicle v on v.store_id = s.id
                 group by s.id, s.store_name, s.contact_phone, s.address, s.lng, s.lat
                 order by s.id asc
                """,
                BeanPropertyRowMapper.newInstance(StoreMapView.class)
        );
    }

    public Integer countAll() {
        return jdbcTemplate.queryForObject("select count(1) from ae_store", Integer.class);
    }

    public List<TenantStoreOptionView> findAllForTenantOptions() {
        return jdbcTemplate.query(
                """
                select id, store_name, city
                  from ae_store
                 where status = 1
                 order by id asc
                """,
                BeanPropertyRowMapper.newInstance(TenantStoreOptionView.class)
        );
    }

    public List<AdminStoreItemView> findAllForAdmin() {
        return jdbcTemplate.query(
                """
                select s.id, s.store_name, s.contact_name, s.contact_phone, s.city, s.address, s.lng, s.lat, s.status,
                       s.closed_at, s.close_reason,
                       sf.username as staff_username,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'OPEN' and date(l.action_time) = curdate()
                       ) as business_start_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'PAUSE' and date(l.action_time) = curdate()
                       ) as business_pause_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id
                       ) as last_business_action_time
                  from ae_store s
             left join ae_staff sf on sf.store_id = s.id
                 order by s.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreItemView.class)
        );
    }

    public List<AdminStoreItemView> findAllForAdmin(Long storeId) {
        return jdbcTemplate.query(
                """
                select s.id, s.store_name, s.contact_name, s.contact_phone, s.city, s.address, s.lng, s.lat, s.status,
                       s.closed_at, s.close_reason,
                       sf.username as staff_username,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'OPEN' and date(l.action_time) = curdate()
                       ) as business_start_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'PAUSE' and date(l.action_time) = curdate()
                       ) as business_pause_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id
                       ) as last_business_action_time
                  from ae_store s
             left join ae_staff sf on sf.store_id = s.id
                 where s.id = ?
                 order by s.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreItemView.class),
                storeId
        );
    }

    public Long insertAdminManagedStore(AdminStoreSaveRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_store(store_name, contact_name, contact_phone, city, address, lng, lat, status, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, now(), now())
                """,
                request.storeName(), request.contactName(), request.contactPhone(), request.city(),
                request.address(), request.lng(), request.lat(), request.status()
        );
        Long id = jdbcTemplate.queryForObject("select last_insert_id()", Long.class);
        if (id == null) {
            throw new IllegalStateException("last_insert_id() returned null");
        }
        return id;
    }

    public void updateAdminManagedStore(AdminStoreSaveRequest request) {
        jdbcTemplate.update(
                """
                update ae_store
                   set store_name = ?, contact_name = ?, contact_phone = ?, city = ?, address = ?, lng = ?, lat = ?, status = ?, update_time = now()
                 where id = ?
                """,
                request.storeName(), request.contactName(), request.contactPhone(), request.city(),
                request.address(), request.lng(), request.lat(), request.status(), request.id()
        );
    }

    public void updateStoreStatus(Long storeId, Integer status) {
        jdbcTemplate.update(
                "update ae_store set status = ?, update_time = now() where id = ?",
                status, storeId
        );
    }

    public void insertBusinessLog(Long storeId, Long staffId, String action, LocalDateTime actionTime) {
        jdbcTemplate.update(
                """
                insert into ae_store_business_log(store_id, staff_id, action, action_time, create_time)
                values (?, ?, ?, ?, now())
                """,
                storeId, staffId, action, actionTime
        );
    }

    public StoreBusinessStatusView findBusinessStatus(Long storeId) {
        List<StoreBusinessStatusView> rows = jdbcTemplate.query(
                """
                select s.id as store_id,
                       s.status,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'OPEN' and date(l.action_time) = curdate()
                       ) as business_start_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id and l.action = 'PAUSE' and date(l.action_time) = curdate()
                       ) as business_pause_time,
                       (
                         select max(l.action_time) from ae_store_business_log l
                          where l.store_id = s.id
                       ) as last_business_action_time
                  from ae_store s
                 where s.id = ?
                """,
                BeanPropertyRowMapper.newInstance(StoreBusinessStatusView.class),
                storeId
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<AdminStoreBusinessLogItemView> findBusinessLogsByStoreId(Long storeId) {
        return jdbcTemplate.query(
                """
                select l.id, l.store_id, l.staff_id, sf.username as staff_username, l.action, l.action_time
                  from ae_store_business_log l
             left join ae_staff sf on sf.id = l.staff_id
                 where l.store_id = ?
                 order by l.action_time desc, l.id desc
                 limit 50
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreBusinessLogItemView.class),
                storeId
        );
    }

    public boolean existsById(Long storeId) {
        Integer count = jdbcTemplate.queryForObject("select count(1) from ae_store where id = ?", Integer.class, storeId);
        return count != null && count > 0;
    }

    public Optional<com.r304.carrental.domain.entity.AeStore> findEntityById(Long storeId) {
        List<com.r304.carrental.domain.entity.AeStore> rows = jdbcTemplate.query(
                """
                select id, store_name, status, closed_at, close_reason
                  from ae_store
                 where id = ?
                """,
                BeanPropertyRowMapper.newInstance(com.r304.carrental.domain.entity.AeStore.class),
                storeId
        );
        return rows.stream().findFirst();
    }

    public void markStoreClosed(Long storeId, String reason) {
        jdbcTemplate.update(
                """
                update ae_store
                   set status = 2,
                       closed_at = now(),
                       close_reason = ?,
                       update_time = now()
                 where id = ?
                """,
                reason,
                storeId
        );
    }

    public void reopenStore(Long storeId) {
        jdbcTemplate.update(
                """
                update ae_store
                   set status = 1,
                       closed_at = null,
                       close_reason = null,
                       update_time = now()
                 where id = ?
                """,
                storeId
        );
    }
}
