package com.attraction.session14_bai05.model;

import java.math.BigDecimal;

public record ProductView(Long id, String name, Long vendorId, String vendorName, BigDecimal price, int stock) {
}

