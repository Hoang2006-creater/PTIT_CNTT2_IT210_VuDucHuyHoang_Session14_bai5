package com.attraction.session14_bai05.model;

import java.math.BigDecimal;

public record CheckoutResult(Long orderId, BigDecimal totalAmount, String status) {
}

