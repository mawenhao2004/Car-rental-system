package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminVehicleSaveRequest;
import com.r304.carrental.domain.dto.AdminStoreDetailView;
import com.r304.carrental.domain.dto.AdminVehicleItemView;
import com.r304.carrental.domain.dto.AdminBrandLogoOptionView;
import com.r304.carrental.domain.dto.StoreVehicleInventoryView;
import com.r304.carrental.domain.dto.TenantVehicleCardView;
import com.r304.carrental.domain.entity.AeVehicle;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeVehicleRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeVehicleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeVehicle> findById(Long id) {
        List<AeVehicle> results = jdbcTemplate.query(
                """
                select id, vehicle_no, plate_no, brand, series, model_name, daily_price, deposit_amount, store_id, status, mileage_total, remark
                from ae_vehicle
                where id = ?
                """,
                BeanPropertyRowMapper.newInstance(AeVehicle.class),
                id
        );
        return results.stream().findFirst();
    }

    public void updateStoreAndStatus(Long vehicleId, Long storeId, String status) {
        jdbcTemplate.update(
                "update ae_vehicle set store_id = ?, status = ?, update_time = now() where id = ?",
                storeId, status, vehicleId
        );
    }

    public void updateStatus(Long vehicleId, String status) {
        jdbcTemplate.update(
                "update ae_vehicle set status = ?, update_time = now() where id = ?",
                status, vehicleId
        );
    }

    public void updateMileage(Long vehicleId, java.math.BigDecimal mileageTotal) {
        jdbcTemplate.update(
                "update ae_vehicle set mileage_total = ?, update_time = now() where id = ?",
                mileageTotal, vehicleId
        );
    }

    public List<TenantVehicleCardView> findTenantVehicleCards() {
        return jdbcTemplate.query(
                """
                select v.id, v.vehicle_no, v.plate_no, v.brand, v.series, v.model_name, v.color, v.seat_count,
                       v.fuel_type, v.daily_price, v.deposit_amount, v.cover_image, v.brand_logo, v.remark,
                       case when v.status = '6' then '1' else v.status end as status,
                       v.create_time,
                       v.store_id,
                       s.store_name, s.address
                  from ae_vehicle v
                  join ae_store s on s.id = v.store_id
                 where (v.remark is null or v.remark not like '%[未发放]%')
                   and v.status <> '6'
                 order by v.create_time desc, v.id desc
                """,
                BeanPropertyRowMapper.newInstance(TenantVehicleCardView.class)
        );
    }

    public Optional<TenantVehicleCardView> findTenantVehicleCardById(Long id) {
        List<TenantVehicleCardView> rows = jdbcTemplate.query(
                """
                select v.id, v.vehicle_no, v.plate_no, v.brand, v.series, v.model_name, v.color, v.seat_count,
                       v.fuel_type, v.daily_price, v.deposit_amount, v.cover_image, v.brand_logo, v.remark,
                       case when v.status = '6' then '1' else v.status end as status,
                       v.create_time,
                       v.store_id,
                       s.store_name, s.address
                  from ae_vehicle v
                  join ae_store s on s.id = v.store_id
                 where v.id = ?
                   and (v.remark is null or v.remark not like '%[未发放]%')
                   and v.status <> '6'
                """,
                BeanPropertyRowMapper.newInstance(TenantVehicleCardView.class),
                id
        );
        return rows.stream().findFirst();
    }

    public List<TenantVehicleCardView> findTenantFavoriteVehicleCards(Long userId) {
        return jdbcTemplate.query(
                """
                select v.id, v.vehicle_no, v.plate_no, v.brand, v.series, v.model_name, v.color, v.seat_count,
                       v.fuel_type, v.daily_price, v.deposit_amount, v.cover_image, v.brand_logo, v.remark,
                       case when v.status = '6' then '1' else v.status end as status,
                       v.create_time,
                       v.store_id,
                       s.store_name, s.address
                  from ae_vehicle_favorite f
                  join ae_vehicle v on v.id = f.vehicle_id
                  join ae_store s on s.id = v.store_id
                 where f.user_id = ?
                   and (v.remark is null or v.remark not like '%[未发放]%')
                   and v.status <> '6'
                 order by f.create_time desc, f.id desc
                """,
                BeanPropertyRowMapper.newInstance(TenantVehicleCardView.class),
                userId
        );
    }

    public List<StoreVehicleInventoryView> findByStoreId(Long storeId) {
        return jdbcTemplate.query(
                """
                select v.id as vehicle_id,
                       (select o.id from ae_order o where o.vehicle_id = v.id order by o.id desc limit 1) as order_id,
                       v.brand, v.model_name, v.plate_no, v.status, v.daily_price
                  from ae_vehicle v
                 where v.store_id = ?
                 order by v.id asc
                """,
                BeanPropertyRowMapper.newInstance(StoreVehicleInventoryView.class),
                storeId
        );
    }

    public Integer countAll() {
        return jdbcTemplate.queryForObject("select count(1) from ae_vehicle", Integer.class);
    }

    public Integer countByStoreId(Long storeId) {
        return jdbcTemplate.queryForObject("select count(1) from ae_vehicle where store_id = ?", Integer.class, storeId);
    }

    public int countVehiclesByStoreId(Long storeId) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from ae_vehicle where store_id = ?",
                Integer.class,
                storeId
        );
        return count == null ? 0 : count;
    }

    public int countVehiclesByStoreIdAndStatus(Long storeId, String status) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from ae_vehicle where store_id = ? and status = ?",
                Integer.class,
                storeId,
                status
        );
        return count == null ? 0 : count;
    }

    public int transferAvailableVehicles(Long fromStoreId, Long toStoreId) {
        return jdbcTemplate.update(
                """
                update ae_vehicle
                   set store_id = ?, update_time = now()
                 where store_id = ?
                   and status = '0'
                """,
                toStoreId,
                fromStoreId
        );
    }

    public boolean existsByPlateNo(String plateNo) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from ae_vehicle where upper(plate_no) = upper(?)",
                Integer.class,
                plateNo
        );
        return count != null && count > 0;
    }

    public boolean existsByPlateNoExcludingId(String plateNo, Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from ae_vehicle where upper(plate_no) = upper(?) and id <> ?",
                Integer.class,
                plateNo,
                id
        );
        return count != null && count > 0;
    }

    public List<String> listDistinctBrands() {
        return jdbcTemplate.query(
                """
                select brand
                  from ae_vehicle
                 where brand is not null
                   and brand <> ''
                 group by brand
                 order by brand asc
                """,
                (rs, rowNum) -> rs.getString("brand")
        );
    }

    public List<AdminVehicleItemView> findAllForAdmin() {
        return jdbcTemplate.query(
                """
                select v.id, v.vehicle_no, v.plate_no, v.brand, v.model_name, v.fuel_type, v.color, v.seat_count,
                       v.store_id, s.store_name, v.status as internal_status, v.status, v.daily_price, v.deposit_amount, v.cover_image, v.brand_logo, v.remark
                  from ae_vehicle v
             left join ae_store s on s.id = v.store_id
                 order by v.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminVehicleItemView.class)
        );
    }

    public List<AdminVehicleItemView> findAllForAdmin(Long storeId) {
        return jdbcTemplate.query(
                """
                select v.id, v.vehicle_no, v.plate_no, v.brand, v.model_name, v.fuel_type, v.color, v.seat_count,
                       v.store_id, s.store_name, v.status as internal_status, v.status, v.daily_price, v.deposit_amount, v.cover_image, v.brand_logo, v.remark
                  from ae_vehicle v
                  join ae_store s on s.id = v.store_id
                 where v.store_id = ?
                 order by v.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminVehicleItemView.class),
                storeId
        );
    }

    public List<AdminBrandLogoOptionView> findBrandLogoOptions() {
        return jdbcTemplate.query(
                """
                select v.brand as brand, v.brand_logo as logo
                  from ae_vehicle v
                 where v.brand is not null
                   and v.brand <> ''
                   and v.brand_logo is not null
                   and v.brand_logo <> ''
                   and v.id = (
                        select v2.id
                          from ae_vehicle v2
                         where lower(v2.brand) = lower(v.brand)
                           and v2.brand_logo is not null
                           and v2.brand_logo <> ''
                         order by v2.update_time desc, v2.id desc
                         limit 1
                   )
                 order by v.update_time desc, v.id desc
                """,
                (rs, rowNum) -> new AdminBrandLogoOptionView(
                        rs.getString("brand"),
                        rs.getString("logo")
                )
        );
    }

    public AdminStoreDetailView findStoreDetail(Long storeId) {
        List<AdminStoreDetailView> rows = jdbcTemplate.query(
                """
                select s.id as store_id,
                       s.store_name,
                       count(v.id) as total_vehicles,
                       sum(case when v.status = '0' then 1 else 0 end) as available_vehicles,
                       sum(case when v.status = '1' then 1 else 0 end) as renting_vehicles,
                       sum(case when v.status = '2' then 1 else 0 end) as dispatch_vehicles,
                       sum(case when v.status = '3' then 1 else 0 end) as returning_vehicles,
                       sum(case when v.status = '4' then 1 else 0 end) as maintenance_vehicles,
                       sum(case when v.status = '5' then 1 else 0 end) as accident_vehicles,
                       sum(case when v.status = '6' then 1 else 0 end) as suspended_vehicles,
                       coalesce((
                           select count(1) from ae_order o
                            where o.return_store_id = s.id
                              and o.create_time >= date_sub(now(), interval 30 day)
                       ), 0) as recent_order_count,
                       coalesce((
                           select sum(f.received_amount)
                             from ae_finance f
                             join ae_order o2 on o2.id = f.order_id
                            where o2.return_store_id = s.id
                              and f.payment_time >= date_sub(now(), interval 30 day)
                       ), 0) as recent_received_amount
                  from ae_store s
                  left join ae_vehicle v on v.store_id = s.id
                 where s.id = ?
                 group by s.id, s.store_name
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreDetailView.class),
                storeId
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void insertAdminManagedVehicle(AdminVehicleSaveRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_vehicle(vehicle_no, plate_no, brand, model_name, fuel_type, color, seat_count,
                                       store_id, status, daily_price, deposit_amount, cover_image, brand_logo, remark,
                                       create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(), now())
                """,
                request.vehicleNo(), request.plateNo(), request.brand(), request.modelName(),
                blankToNull(request.fuelType()), blankToNull(request.color()), request.seatCount(),
                request.storeId(), request.status(), request.dailyPrice(), request.depositAmount(),
                blankToNull(request.coverImage()),
                blankToNull(request.brandLogo()), blankToNull(request.remark())
        );
    }

    public void updateAdminManagedVehicle(AdminVehicleSaveRequest request) {
        jdbcTemplate.update(
                """
                update ae_vehicle
                   set vehicle_no = ?, plate_no = ?, brand = ?, model_name = ?, fuel_type = ?, color = ?, seat_count = ?,
                       store_id = ?, status = ?, daily_price = ?,
                       deposit_amount = ?, cover_image = ?, brand_logo = ?, remark = ?, update_time = now()
                 where id = ?
                """,
                request.vehicleNo(), request.plateNo(), request.brand(), request.modelName(),
                blankToNull(request.fuelType()), blankToNull(request.color()), request.seatCount(),
                request.storeId(), request.status(), request.dailyPrice(), request.depositAmount(),
                blankToNull(request.coverImage()),
                blankToNull(request.brandLogo()), blankToNull(request.remark()), request.id()
        );
    }

    public void updateVehicleRemark(Long vehicleId, String remark) {
        jdbcTemplate.update(
                "update ae_vehicle set remark = ?, update_time = now() where id = ?",
                blankToNull(remark), vehicleId
        );
    }

    public int updateBrandLogoByBrand(String brand, String brandLogo) {
        return jdbcTemplate.update(
                """
                update ae_vehicle
                   set brand_logo = ?, update_time = now()
                 where lower(brand) = lower(?)
                """,
                blankToNull(brandLogo), brand
        );
    }

    private static String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
