package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.AdminFinanceItemView;
import com.r304.carrental.domain.dto.AdminFinanceQuery;
import com.r304.carrental.domain.dto.AdminRevenueTrendPointView;
import com.r304.carrental.domain.dto.AdminStoreRevenueSummaryView;
import com.r304.carrental.domain.dto.FinanceExportRow;
import com.r304.carrental.domain.dto.FinanceImportRowContext;
import com.r304.carrental.domain.entity.AeFinance;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeFinanceRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeFinanceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<FinanceExportRow> findAllForExport() {
        return jdbcTemplate.query(
                """
                select f.id as finance_id,
                       o.order_no,
                       u.phone as customer_phone,
                       ps.store_name as pickup_store_name,
                       rs.store_name as return_store_name,
                       f.receivable_amount,
                       f.received_amount,
                       f.refund_amount,
                       f.payment_method,
                       f.payment_time,
                       f.finance_status,
                       f.remark
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                 order by f.id asc
                """,
                BeanPropertyRowMapper.newInstance(FinanceExportRow.class)
        );
    }

    public List<FinanceExportRow> findAllForExportByReturnStoreId(Long storeId) {
        return jdbcTemplate.query(
                """
                select f.id as finance_id,
                       o.order_no,
                       u.phone as customer_phone,
                       ps.store_name as pickup_store_name,
                       rs.store_name as return_store_name,
                       f.receivable_amount,
                       f.received_amount,
                       f.refund_amount,
                       f.payment_method,
                       f.payment_time,
                       f.finance_status,
                       f.remark
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                 where o.return_store_id = ?
                 order by f.id asc
                """,
                BeanPropertyRowMapper.newInstance(FinanceExportRow.class),
                storeId
        );
    }

    public List<FinanceExportRow> findAllForExportByReturnStoreIds(List<Long> storeIds) {
        if (storeIds == null || storeIds.isEmpty()) {
            return findAllForExport();
        }
        String placeholders = storeIds.stream().map(id -> "?").collect(Collectors.joining(","));
        String sql = """
                select f.id as finance_id,
                       o.order_no,
                       u.phone as customer_phone,
                       ps.store_name as pickup_store_name,
                       rs.store_name as return_store_name,
                       f.receivable_amount,
                       f.received_amount,
                       f.refund_amount,
                       f.payment_method,
                       f.payment_time,
                       f.finance_status,
                       f.remark
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                 where o.return_store_id in (%s)
                 order by f.id asc
                """.formatted(placeholders);
        return jdbcTemplate.query(
                sql,
                BeanPropertyRowMapper.newInstance(FinanceExportRow.class),
                storeIds.toArray()
        );
    }

    public Optional<FinanceImportRowContext> findImportContext(Long financeId) {
        List<FinanceImportRowContext> rows = jdbcTemplate.query(
                """
                select f.id, f.order_id, f.receivable_amount, f.received_amount, f.refund_amount,
                       f.payment_method, f.payment_time, f.invoice_status, f.finance_status, f.remark,
                       o.order_no as order_no,
                       o.return_store_id as return_store_id
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                 where f.id = ?
                """,
                (rs, rowNum) -> {
                    AeFinance entity = new AeFinance();
                    entity.setId(rs.getLong("id"));
                    entity.setOrderId(rs.getLong("order_id"));
                    entity.setReceivableAmount(rs.getBigDecimal("receivable_amount"));
                    entity.setReceivedAmount(rs.getBigDecimal("received_amount"));
                    entity.setRefundAmount(rs.getBigDecimal("refund_amount"));
                    entity.setPaymentMethod(rs.getString("payment_method"));
                    entity.setPaymentTime(rs.getTimestamp("payment_time") == null
                            ? null
                            : rs.getTimestamp("payment_time").toLocalDateTime());
                    entity.setInvoiceStatus(rs.getObject("invoice_status") == null ? 0 : rs.getInt("invoice_status"));
                    entity.setFinanceStatus(rs.getObject("finance_status") == null ? null : rs.getInt("finance_status"));
                    entity.setRemark(rs.getString("remark"));
                    FinanceImportRowContext ctx = new FinanceImportRowContext();
                    ctx.setFinance(entity);
                    ctx.setOrderNo(rs.getString("order_no"));
                    ctx.setReturnStoreId(rs.getLong("return_store_id"));
                    return ctx;
                },
                financeId
        );
        return rows.stream().findFirst();
    }

    public Optional<AeFinance> findByOrderId(Long orderId) {
        List<AeFinance> results = jdbcTemplate.query(
                """
                select id, order_id, receivable_amount, received_amount, refund_amount, payment_method,
                       payment_time, invoice_status, finance_status, remark
                  from ae_finance
                 where order_id = ?
                """,
                BeanPropertyRowMapper.newInstance(AeFinance.class),
                orderId
        );
        return results.stream().findFirst();
    }

    public Optional<BigDecimal> sumReceivedAmount() {
        return Optional.ofNullable(jdbcTemplate.queryForObject(
                "select coalesce(sum(received_amount), 0) from ae_finance",
                BigDecimal.class
        ));
    }

    public Optional<BigDecimal> sumReceivedAmountByStoreId(Long storeId) {
        return Optional.ofNullable(jdbcTemplate.queryForObject(
                """
                select coalesce(sum(f.received_amount), 0)
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                 where o.return_store_id = ?
                """,
                BigDecimal.class,
                storeId
        ));
    }

    public List<FinanceExportRow> findRecentForDashboard() {
        return jdbcTemplate.query(
                """
                select f.id as finance_id,
                       o.order_no,
                       u.phone as customer_phone,
                       ps.store_name as pickup_store_name,
                       rs.store_name as return_store_name,
                       f.receivable_amount,
                       f.received_amount,
                       f.refund_amount,
                       f.payment_method,
                       f.payment_time,
                       f.finance_status,
                       f.remark
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                 order by f.payment_time desc, f.id desc
                 limit 5
                """,
                BeanPropertyRowMapper.newInstance(FinanceExportRow.class)
        );
    }

    public List<FinanceExportRow> findRecentForDashboardByStoreId(Long storeId) {
        return jdbcTemplate.query(
                """
                select f.id as finance_id,
                       o.order_no,
                       u.phone as customer_phone,
                       ps.store_name as pickup_store_name,
                       rs.store_name as return_store_name,
                       f.receivable_amount,
                       f.received_amount,
                       f.refund_amount,
                       f.payment_method,
                       f.payment_time,
                       f.finance_status,
                       f.remark
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store ps on ps.id = o.pickup_store_id
                  join ae_store rs on rs.id = o.return_store_id
                 where o.return_store_id = ?
                 order by f.payment_time desc, f.id desc
                 limit 5
                """,
                BeanPropertyRowMapper.newInstance(FinanceExportRow.class),
                storeId
        );
    }

    public long countForAdmin(AdminFinanceQuery query) {
        AdminFinanceFilter filter = buildAdminFinanceFilter(query);
        String countSql = """
                select count(1)
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store rs on rs.id = o.return_store_id
                  join ae_vehicle v on v.id = o.vehicle_id
                """ + filter.whereClause();
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, filter.args().toArray());
        return total == null ? 0L : total;
    }

    public List<AdminFinanceItemView> findForAdmin(AdminFinanceQuery query, int offset, int limit) {
        AdminFinanceFilter filter = buildAdminFinanceFilter(query);
        StringBuilder sql = new StringBuilder("""
                select f.id as finance_id,
                       o.order_no,
                       u.phone as customer_phone,
                       o.return_store_id as store_id,
                       rs.store_name,
                       o.vehicle_id,
                       concat(v.brand, ' ', v.model_name) as vehicle_name,
                       f.payment_method,
                       f.finance_status,
                       f.receivable_amount,
                       f.received_amount,
                       greatest(f.receivable_amount - f.received_amount, 0) as outstanding_amount,
                       least(f.received_amount, o.payable_amount) as rent_income,
                       greatest(f.received_amount - o.payable_amount, 0) as penalty_income,
                       o.deposit_amount,
                       case
                         when coalesce(o.deposit_amount, 0) <= 0 then 'NONE'
                         when coalesce(f.refund_amount, 0) >= o.deposit_amount then 'REFUNDED'
                         when o.order_status = '4' then 'PENDING_REFUND'
                         when f.received_amount >= o.deposit_amount then 'HELD'
                         else 'UNPAID'
                       end as deposit_status,
                       f.remark, f.payment_time
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_user u on u.id = o.user_id
                  join ae_store rs on rs.id = o.return_store_id
                  join ae_vehicle v on v.id = o.vehicle_id
                """);
        sql.append(filter.whereClause());
        sql.append(" order by f.payment_time desc, f.id desc limit ? offset ? ");
        List<Object> args = new ArrayList<>(filter.args());
        args.add(limit);
        args.add(offset);
        return jdbcTemplate.query(sql.toString(), BeanPropertyRowMapper.newInstance(AdminFinanceItemView.class), args.toArray());
    }

    private AdminFinanceFilter buildAdminFinanceFilter(AdminFinanceQuery query) {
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
        if (hasText(query.paymentMethod())) {
            where.append(" and f.payment_method = ? ");
            args.add(query.paymentMethod().trim());
        }
        if (hasText(query.depositStatus())) {
            where.append("""
                     and (
                          case
                            when coalesce(o.deposit_amount, 0) <= 0 then 'NONE'
                            when coalesce(f.refund_amount, 0) >= o.deposit_amount then 'REFUNDED'
                            when o.order_status = '4' then 'PENDING_REFUND'
                            when f.received_amount >= o.deposit_amount then 'HELD'
                            else 'UNPAID'
                          end = ?
                     )
                    """);
            args.add(query.depositStatus().trim());
        }
        if (query.storeId() != null) {
            where.append(" and o.return_store_id = ? ");
            args.add(query.storeId());
        }
        return new AdminFinanceFilter(where.toString(), args);
    }

    private record AdminFinanceFilter(String whereClause, List<Object> args) {
    }

    public List<AdminStoreRevenueSummaryView> listStoreRevenueSummary() {
        return jdbcTemplate.query(
                """
                select o.return_store_id as store_id,
                       rs.store_name,
                       count(1) as order_count,
                       coalesce(sum(least(f.received_amount, o.payable_amount)), 0) as rent_income,
                       coalesce(sum(greatest(f.received_amount - o.payable_amount, 0)), 0) as penalty_income,
                       coalesce(sum(o.deposit_amount), 0) as deposit_amount,
                       coalesce(sum(f.received_amount), 0) as total_received_amount,
                       coalesce(sum(greatest(f.receivable_amount - f.received_amount, 0)), 0) as outstanding_amount
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_store rs on rs.id = o.return_store_id
                 group by o.return_store_id, rs.store_name
                 order by total_received_amount desc, store_id asc
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreRevenueSummaryView.class)
        );
    }

    public List<AdminStoreRevenueSummaryView> listStoreRevenueSummary(Long storeId) {
        return jdbcTemplate.query(
                """
                select o.return_store_id as store_id,
                       rs.store_name,
                       count(1) as order_count,
                       coalesce(sum(least(f.received_amount, o.payable_amount)), 0) as rent_income,
                       coalesce(sum(greatest(f.received_amount - o.payable_amount, 0)), 0) as penalty_income,
                       coalesce(sum(o.deposit_amount), 0) as deposit_amount,
                       coalesce(sum(f.received_amount), 0) as total_received_amount,
                       coalesce(sum(greatest(f.receivable_amount - f.received_amount, 0)), 0) as outstanding_amount
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                  join ae_store rs on rs.id = o.return_store_id
                 where o.return_store_id = ?
                 group by o.return_store_id, rs.store_name
                 order by total_received_amount desc, store_id asc
                """,
                BeanPropertyRowMapper.newInstance(AdminStoreRevenueSummaryView.class),
                storeId
        );
    }

    public List<AdminRevenueTrendPointView> listRevenueTrend(String granularity) {
        String format = switch ((granularity == null ? "" : granularity.trim().toLowerCase())) {
            case "week" -> "%x-W%v";
            case "month" -> "%Y-%m";
            default -> "%Y-%m-%d";
        };
        return jdbcTemplate.query(
                """
                select date_format(coalesce(f.payment_time, now()), ?) as period_key,
                       coalesce(sum(f.received_amount), 0) as revenue_amount,
                       cast(0 as decimal(10,2)) as utilization_rate
                  from ae_finance f
                 group by date_format(coalesce(f.payment_time, now()), ?)
                 order by period_key asc
                """,
                BeanPropertyRowMapper.newInstance(AdminRevenueTrendPointView.class),
                format, format
        );
    }

    public List<AdminRevenueTrendPointView> listRevenueTrend(String granularity, Long storeId) {
        String format = switch ((granularity == null ? "" : granularity.trim().toLowerCase())) {
            case "week" -> "%x-W%v";
            case "month" -> "%Y-%m";
            default -> "%Y-%m-%d";
        };
        return jdbcTemplate.query(
                """
                select date_format(coalesce(f.payment_time, now()), ?) as period_key,
                       coalesce(sum(f.received_amount), 0) as revenue_amount,
                       cast(0 as decimal(10,2)) as utilization_rate
                  from ae_finance f
                  join ae_order o on o.id = f.order_id
                 where o.return_store_id = ?
                 group by date_format(coalesce(f.payment_time, now()), ?)
                 order by period_key asc
                """,
                BeanPropertyRowMapper.newInstance(AdminRevenueTrendPointView.class),
                format, storeId, format
        );
    }

    public void save(AeFinance aeFinance) {
        jdbcTemplate.update(
                """
                insert into ae_finance(order_id, receivable_amount, received_amount, refund_amount, payment_method,
                                       payment_time, invoice_status, finance_status, remark)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                aeFinance.getOrderId(), aeFinance.getReceivableAmount(), aeFinance.getReceivedAmount(),
                aeFinance.getRefundAmount(), aeFinance.getPaymentMethod(), aeFinance.getPaymentTime(),
                aeFinance.getInvoiceStatus(), aeFinance.getFinanceStatus(), aeFinance.getRemark()
        );
    }

    public void update(AeFinance aeFinance) {
        jdbcTemplate.update(
                """
                update ae_finance
                   set receivable_amount = ?,
                       received_amount = ?,
                       refund_amount = ?,
                       payment_method = ?,
                       payment_time = ?,
                       invoice_status = ?,
                       finance_status = ?,
                       remark = ?,
                       update_time = now()
                 where id = ?
                """,
                aeFinance.getReceivableAmount(), aeFinance.getReceivedAmount(), aeFinance.getRefundAmount(),
                aeFinance.getPaymentMethod(), aeFinance.getPaymentTime(), aeFinance.getInvoiceStatus(),
                aeFinance.getFinanceStatus(), aeFinance.getRemark(), aeFinance.getId()
        );
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
