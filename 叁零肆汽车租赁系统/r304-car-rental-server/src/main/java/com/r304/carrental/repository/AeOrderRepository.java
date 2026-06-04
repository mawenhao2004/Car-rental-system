package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminOrderItemView;
import com.r304.carrental.domain.dto.AdminOrderQuery;
import com.r304.carrental.domain.dto.AdminStoreCustomerItemView;
import com.r304.carrental.domain.dto.StaffPickupOrderView;
import com.r304.carrental.domain.dto.StaffSettlementItemView;
import com.r304.carrental.domain.dto.TenantOrderItemView;
import com.r304.carrental.domain.entity.AeOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeOrderRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AeOrder> findById(Long id) {
        List<AeOrder> results = jdbcTemplate.query(
                """
                select id, order_no, user_id, vehicle_id, pickup_store_id, return_store_id, order_status, pickup_time, return_time,
                       actual_pickup_time, actual_return_time, rent_days, daily_price, base_amount, remote_fee, deposit_amount,
                       discount_amount, damage_amount, payable_amount, remark
                from ae_order
                where id = ?
                """,
                BeanPropertyRowMapper.newInstance(AeOrder.class),
                id
        );
        return results.stream().findFirst();
    }

    public Long insertOrder(String orderNo,
                            Long userId,
                            Long vehicleId,
                            Long pickupStoreId,
                            Long returnStoreId,
                            String orderStatus,
                            LocalDateTime pickupTime,
                            LocalDateTime returnTime,
                            Integer rentDays,
                            BigDecimal dailyPrice,
                            BigDecimal baseAmount,
                            BigDecimal depositAmount,
                            BigDecimal payableAmount,
                            String remark) {
        jdbcTemplate.update(
                """
                insert into ae_order(order_no, user_id, vehicle_id, pickup_store_id, return_store_id, order_status,
                                     pickup_time, return_time, rent_days, daily_price, base_amount, remote_fee,
                                     deposit_amount, discount_amount, damage_amount, payable_amount, remark, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, 0, 0, ?, ?, now(), now())
                """,
                orderNo, userId, vehicleId, pickupStoreId, returnStoreId, orderStatus,
                pickupTime, returnTime, rentDays, dailyPrice, baseAmount, depositAmount, payableAmount, remark
        );
        return jdbcTemplate.queryForObject("select id from ae_order where order_no = ?", Long.class, orderNo);
    }

    public void updateSettlement(Long orderId,
                                 BigDecimal remoteFee,
                                 BigDecimal damageAmount,
                                 BigDecimal payableAmount,
                                 String orderStatus,
                                 LocalDateTime actualReturnTime) {
        jdbcTemplate.update(
                """
                update ae_order
                   set remote_fee = ?,
                       damage_amount = ?,
                       payable_amount = ?,
                       order_status = ?,
                       actual_return_time = ?,
                       update_time = now()
                 where id = ?
                """,
                remoteFee, damageAmount, payableAmount, orderStatus, actualReturnTime, orderId
        );
    }

    public void updateOrderStatus(Long orderId, String orderStatus) {
        jdbcTemplate.update(
                "update ae_order set order_status = ?, update_time = now() where id = ?",
                orderStatus, orderId
        );
    }

    public int confirmPickup(Long orderId, String fromStatus, String toStatus, LocalDateTime actualPickupTime) {
        return jdbcTemplate.update(
                """
                update ae_order
                   set order_status = ?,
                       actual_pickup_time = ?,
                       update_time = now()
                 where id = ?
                   and order_status = ?
                """,
                toStatus, actualPickupTime, orderId, fromStatus
        );
    }

    public Integer countAll() {
        return jdbcTemplate.queryForObject("select count(1) from ae_order", Integer.class);
    }

    public Integer countByReturnStoreId(Long storeId) {
        return jdbcTemplate.queryForObject(
                "select count(1) from ae_order where return_store_id = ?",
                Integer.class,
                storeId
        );
    }

    public int countActiveOrdersByStoreId(Long storeId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                select count(1)
                  from ae_order
                 where (pickup_store_id = ? or return_store_id = ?)
                   and order_status in ('0', '1', '2', '3')
                """,
                Integer.class,
                storeId,
                storeId
        );
        return count == null ? 0 : count;
    }

    public Integer countDistinctUsersByReturnStoreId(Long storeId) {
        return jdbcTemplate.queryForObject(
                "select count(distinct user_id) from ae_order where return_store_id = ?",
                Integer.class,
                storeId
        );
    }

    public List<TenantOrderItemView> findByUserIdForTenant(Long userId) {
        return jdbcTemplate.query(
                """
                select o.id, o.order_no, concat(v.brand, ' ', v.model_name) as vehicle_name,
                       ps.store_name as pickup_store_name, rs.store_name as return_store_name,
                       o.order_status, o.payable_amount, o.remote_fee, o.pickup_time, o.return_time,
                       coalesce(f.receivable_amount, o.payable_amount) as receivable_amount,
                       coalesce(f.received_amount, o.payable_amount) as received_amount,
                       greatest(coalesce(f.receivable_amount, o.payable_amount) - o.payable_amount, 0) as penalty_amount,
                       greatest(coalesce(f.receivable_amount, o.payable_amount) - coalesce(f.received_amount, o.payable_amount), 0) as outstanding_penalty_amount,
                       coalesce(f.finance_status, -1) as settlement_status,
                       f.payment_method as settlement_pay_method
                  from ae_order o
                  join ae_vehicle v on v.id = o.vehicle_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                  left join ae_finance f on f.order_id = o.id
                 where o.user_id = ?
                 order by o.id desc
                """,
                BeanPropertyRowMapper.newInstance(TenantOrderItemView.class),
                userId
        );
    }

    public long countForAdmin(AdminOrderQuery query) {
        AdminOrderFilter filter = buildAdminOrderFilter(query);
        String countSql = """
                select count(1)
                  from ae_order o
                  join ae_user u on u.id = o.user_id
                  join ae_vehicle v on v.id = o.vehicle_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                  left join ae_finance f on f.order_id = o.id
                """ + filter.whereClause();
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, filter.args().toArray());
        return total == null ? 0L : total;
    }

    public List<AdminOrderItemView> findForAdmin(AdminOrderQuery query, int offset, int limit) {
        AdminOrderFilter filter = buildAdminOrderFilter(query);
        StringBuilder sql = new StringBuilder("""
                select o.id, o.order_no, u.phone as customer_phone,
                       concat(v.brand, ' ', v.model_name) as vehicle_name,
                       ps.store_name as pickup_store_name,
                       rs.store_name as return_store_name,
                       o.order_status, o.payable_amount, o.remote_fee, o.damage_amount,
                       coalesce(f.receivable_amount, o.payable_amount) as receivable_amount,
                       coalesce(f.received_amount, o.payable_amount) as received_amount,
                       greatest(coalesce(f.receivable_amount, o.payable_amount) - coalesce(f.received_amount, o.payable_amount), 0) as outstanding_amount,
                       coalesce(f.finance_status, -1) as settlement_status
                  from ae_order o
                  join ae_user u on u.id = o.user_id
                  join ae_vehicle v on v.id = o.vehicle_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                  left join ae_finance f on f.order_id = o.id
                """);
        sql.append(filter.whereClause());
        sql.append(" order by o.id desc limit ? offset ? ");
        List<Object> args = new ArrayList<>(filter.args());
        args.add(limit);
        args.add(offset);
        return jdbcTemplate.query(sql.toString(), BeanPropertyRowMapper.newInstance(AdminOrderItemView.class), args.toArray());
    }

    private AdminOrderFilter buildAdminOrderFilter(AdminOrderQuery query) {
        StringBuilder where = new StringBuilder(" where 1 = 1 ");
        List<Object> args = new ArrayList<>();
        if (hasText(query.orderNo())) {
            where.append(" and o.order_no like ? ");
            args.add("%" + query.orderNo().trim() + "%");
        }
        if (hasText(query.customerPhone())) {
            where.append(" and u.phone like ? ");
            args.add("%" + query.customerPhone().trim() + "%");
        }
        if (hasText(query.orderStatus())) {
            where.append(" and o.order_status = ? ");
            args.add(query.orderStatus().trim());
        }
        if (query.storeId() != null) {
            where.append(" and o.return_store_id = ? ");
            args.add(query.storeId());
        }
        return new AdminOrderFilter(where.toString(), args);
    }

    private record AdminOrderFilter(String whereClause, List<Object> args) {
    }

    public List<AdminStoreCustomerItemView> findStoreCustomers(Long storeId) {
        return jdbcTemplate.query(
                """
                select summary.user_id,
                       u.phone,
                       u.nickname,
                       u.real_name_status,
                       u.status,
                       summary.order_count,
                       summary.active_order_count,
                       summary.total_paid_amount,
                       latest.order_no as latest_order_no,
                       latest.order_status as latest_order_status,
                       latest.pickup_time as latest_order_time
                  from (
                        select o.user_id,
                               count(1) as order_count,
                               sum(case when o.order_status in ('1', '2', '3') then 1 else 0 end) as active_order_count,
                               sum(coalesce(o.payable_amount, 0)) as total_paid_amount,
                               max(o.id) as latest_order_id
                          from ae_order o
                         where o.pickup_store_id = ?
                         group by o.user_id
                       ) summary
                  join ae_user u on u.id = summary.user_id
                  left join ae_order latest on latest.id = summary.latest_order_id
                 order by latest.id desc
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreCustomerItemView.class),
                storeId
        );
    }

    public List<StaffPickupOrderView> findWaitPickupOrdersByStoreId(Long storeId, String waitPickupStatus) {
        return jdbcTemplate.query(
                """
                select o.id as order_id,
                       o.order_no,
                       o.user_id,
                       u.phone as user_phone,
                       concat(v.brand, ' ', v.model_name) as vehicle_name,
                       v.plate_no,
                       o.pickup_time,
                       o.return_time,
                       o.payable_amount
                  from ae_order o
                  join ae_user u on u.id = o.user_id
                  join ae_vehicle v on v.id = o.vehicle_id
                 where o.pickup_store_id = ?
                   and o.order_status = ?
                 order by o.pickup_time asc, o.id asc
                """,
                BeanPropertyRowMapper.newInstance(StaffPickupOrderView.class),
                storeId, waitPickupStatus
        );
    }

    public List<StaffSettlementItemView> findWaitCheckOrdersByStoreId(Long storeId, String waitCheckStatus) {
        return jdbcTemplate.query(
                """
                select o.id as order_id,
                       o.order_no,
                       u.phone as customer_phone,
                       concat(v.brand, ' ', v.model_name) as vehicle_name,
                       v.plate_no,
                       o.return_time,
                       o.payable_amount,
                       coalesce(f.receivable_amount, o.payable_amount) as receivable_amount,
                       coalesce(f.received_amount, o.payable_amount) as received_amount,
                       greatest(coalesce(f.receivable_amount, o.payable_amount) - coalesce(f.received_amount, o.payable_amount), 0) as outstanding_amount,
                       coalesce(f.finance_status, 3) as settlement_status,
                       f.payment_method as settlement_pay_method,
                       c.damage_desc,
                       c.damage_image_path
                  from ae_order o
                  join ae_user u on u.id = o.user_id
                  join ae_vehicle v on v.id = o.vehicle_id
                  left join ae_finance f on f.order_id = o.id
                  left join ae_check c on c.order_id = o.id and c.check_type = 'return'
                 where o.return_store_id = ?
                   and o.order_status = ?
                 order by o.id desc
                """,
                BeanPropertyRowMapper.newInstance(StaffSettlementItemView.class),
                storeId, waitCheckStatus
        );
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
