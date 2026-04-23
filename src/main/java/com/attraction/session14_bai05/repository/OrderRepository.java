package com.attraction.session14_bai05.repository;

import com.attraction.session14_bai05.model.RevenueRow;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long createOrder(long customerWalletId, BigDecimal totalAmount, String status) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO payment_order(customer_wallet_id, total_amount, status, created_at) VALUES(?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setLong(1, customerWalletId);
            statement.setBigDecimal(2, totalAmount);
            statement.setString(3, status);
            statement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            return statement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Cannot create order");
        }
        return key.longValue();
    }

    public void addOrderItem(long orderId, long productId, long vendorId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
        jdbcTemplate.update(
                "INSERT INTO order_item(order_id, product_id, vendor_id, quantity, unit_price, line_total) VALUES(?, ?, ?, ?, ?, ?)",
                orderId,
                productId,
                vendorId,
                quantity,
                unitPrice,
                lineTotal
        );
    }

    public void updateStatus(long orderId, String status) {
        jdbcTemplate.update("UPDATE payment_order SET status = ? WHERE id = ?", status, orderId);
    }

    public List<RevenueRow> revenueByVendor() {
        return jdbcTemplate.query(
                """
                SELECT v.id vendor_id, v.name vendor_name, COALESCE(SUM(oi.line_total), 0) revenue
                FROM vendor v
                LEFT JOIN order_item oi ON oi.vendor_id = v.id
                LEFT JOIN payment_order po ON po.id = oi.order_id AND po.status = 'SUCCESS'
                GROUP BY v.id, v.name
                ORDER BY v.id
                """,
                (rs, rowNum) -> new RevenueRow(
                        rs.getLong("vendor_id"),
                        rs.getString("vendor_name"),
                        rs.getBigDecimal("revenue")
                )
        );
    }
}

