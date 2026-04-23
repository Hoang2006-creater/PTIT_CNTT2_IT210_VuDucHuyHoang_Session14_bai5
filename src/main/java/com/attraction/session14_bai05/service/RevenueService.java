package com.attraction.session14_bai05.service;

import com.attraction.session14_bai05.model.RevenueRow;
import com.attraction.session14_bai05.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RevenueService {

    private final OrderRepository orderRepository;

    public RevenueService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<RevenueRow> getRevenueSummary() {
        return orderRepository.revenueByVendor();
    }
}

