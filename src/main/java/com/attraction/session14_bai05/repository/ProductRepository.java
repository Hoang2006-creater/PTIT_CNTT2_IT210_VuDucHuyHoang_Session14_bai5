package com.attraction.session14_bai05.repository;

import com.attraction.session14_bai05.model.ProductView;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ProductView> findAll() {
        return jdbcTemplate.query(
                """
                SELECT p.id, p.name, p.vendor_id, v.name vendor_name, p.price, p.stock
                FROM product p
                JOIN vendor v ON v.id = p.vendor_id
                ORDER BY p.id
                """,
                (rs, rowNum) -> new ProductView(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getLong("vendor_id"),
                        rs.getString("vendor_name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock")
                )
        );
    }

    public Map<Long, ProductSnapshot> findByIdsForUpdate(List<Long> ids) {
        Map<Long, ProductSnapshot> result = new HashMap<>();
        for (Long id : ids) {
            ProductSnapshot snapshot = jdbcTemplate.queryForObject(
                    """
                    SELECT p.id, p.vendor_id, p.price, p.stock
                    FROM product p
                    WHERE p.id = ?
                    FOR UPDATE
                    """,
                    (rs, rowNum) -> new ProductSnapshot(
                            rs.getLong("id"),
                            rs.getLong("vendor_id"),
                            rs.getBigDecimal("price"),
                            rs.getInt("stock")
                    ),
                    id
            );
            if (snapshot != null) {
                result.put(id, snapshot);
            }
        }
        return result;
    }

    public int decreaseStock(long productId, int quantity) {
        return jdbcTemplate.update(
                "UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantity,
                productId,
                quantity
        );
    }

    public record ProductSnapshot(Long id, Long vendorId, BigDecimal price, int stock) {
    }
}

