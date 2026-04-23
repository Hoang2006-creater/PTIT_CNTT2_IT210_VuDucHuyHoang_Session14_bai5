package com.attraction.session14_bai05.repository;

import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class WalletRepository {

    private final JdbcTemplate jdbcTemplate;

    public WalletRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BigDecimal getBalance(long walletId) {
        return jdbcTemplate.queryForObject("SELECT balance FROM wallet WHERE id = ?", BigDecimal.class, walletId);
    }

    public int topUp(long walletId, BigDecimal amount) {
        return jdbcTemplate.update("UPDATE wallet SET balance = balance + ? WHERE id = ?", amount, walletId);
    }

    public int debitIfEnough(long walletId, BigDecimal amount) {
        return jdbcTemplate.update(
                "UPDATE wallet SET balance = balance - ? WHERE id = ? AND balance >= ?",
                amount,
                walletId,
                amount
        );
    }

    public int creditVendorByVendorId(long vendorId, BigDecimal amount) {
        return jdbcTemplate.update(
                "UPDATE wallet SET balance = balance + ? WHERE owner_type = 'VENDOR' AND owner_id = ?",
                amount,
                vendorId
        );
    }
}

