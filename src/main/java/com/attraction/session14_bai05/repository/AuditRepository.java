package com.attraction.session14_bai05.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AuditRepository {

    private final JdbcTemplate jdbcTemplate;

    public AuditRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(Long orderId, Long vendorId, String stage, String status, String message) {
        jdbcTemplate.update(
                "INSERT INTO payment_audit(order_id, vendor_id, stage, status, message, created_at) VALUES(?, ?, ?, ?, ?, ?)",
                orderId,
                vendorId,
                stage,
                status,
                message,
                Timestamp.valueOf(LocalDateTime.now())
        );
    }
}

