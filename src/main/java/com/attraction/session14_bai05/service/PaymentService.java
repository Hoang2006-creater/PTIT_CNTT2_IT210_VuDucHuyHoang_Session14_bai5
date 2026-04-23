package com.attraction.session14_bai05.service;

import com.attraction.session14_bai05.exception.BusinessException;
import com.attraction.session14_bai05.model.CheckoutResult;
import com.attraction.session14_bai05.model.OrderLineRequest;
import com.attraction.session14_bai05.repository.OrderRepository;
import com.attraction.session14_bai05.repository.ProductRepository;
import com.attraction.session14_bai05.repository.ProductRepository.ProductSnapshot;
import com.attraction.session14_bai05.repository.WalletRepository;
import com.attraction.session14_bai05.service.VendorSettlementService.SettlementLine;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final ProductRepository productRepository;
    private final WalletRepository walletRepository;
    private final OrderRepository orderRepository;
    private final VendorSettlementService vendorSettlementService;
    private final AuditService auditService;

    public PaymentService(
            ProductRepository productRepository,
            WalletRepository walletRepository,
            OrderRepository orderRepository,
            VendorSettlementService vendorSettlementService,
            AuditService auditService
    ) {
        this.productRepository = productRepository;
        this.walletRepository = walletRepository;
        this.orderRepository = orderRepository;
        this.vendorSettlementService = vendorSettlementService;
        this.auditService = auditService;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public CheckoutResult checkoutMultiVendor(long customerWalletId, List<OrderLineRequest> requestedLines) {
        Long orderId = null;
        try {
            List<OrderLineRequest> normalizedLines = normalizeAndValidate(requestedLines);
            Map<Long, ProductSnapshot> products = productRepository.findByIdsForUpdate(
                    normalizedLines.stream().map(OrderLineRequest::productId).toList()
            );

            if (products.size() != normalizedLines.size()) {
                throw new BusinessException("Co san pham khong ton tai hoac da bi xoa");
            }

            BigDecimal totalAmount = BigDecimal.ZERO;
            Map<Long, BigDecimal> amountByVendor = new HashMap<>();
            Map<Long, List<SettlementLine>> linesByVendor = new HashMap<>();

            for (OrderLineRequest line : normalizedLines) {
                ProductSnapshot product = products.get(line.productId());
                if (product.stock() < line.quantity()) {
                    throw new BusinessException("San pham " + line.productId() + " khong du ton kho");
                }

                BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(line.quantity()));
                totalAmount = totalAmount.add(lineTotal);

                amountByVendor.merge(product.vendorId(), lineTotal, BigDecimal::add);
                linesByVendor.computeIfAbsent(product.vendorId(), key -> new ArrayList<>())
                        .add(new SettlementLine(line.productId(), line.quantity()));
            }

            int debited = walletRepository.debitIfEnough(customerWalletId, totalAmount);
            if (debited == 0) {
                throw new BusinessException("So du vi khach hang khong du");
            }

            orderId = orderRepository.createOrder(customerWalletId, totalAmount, "PENDING");

            for (OrderLineRequest line : normalizedLines) {
                ProductSnapshot product = products.get(line.productId());
                BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(line.quantity()));
                orderRepository.addOrderItem(orderId, line.productId(), product.vendorId(), line.quantity(), product.price(), lineTotal);
            }

            for (Map.Entry<Long, List<SettlementLine>> vendorEntry : linesByVendor.entrySet()) {
                Long vendorId = vendorEntry.getKey();
                try {
                    vendorSettlementService.processVendorSettlement(vendorId, vendorEntry.getValue(), amountByVendor.get(vendorId));
                    auditService.log(orderId, vendorId, "VENDOR_SETTLEMENT", "SUCCESS", "Vendor xu ly thanh cong");
                } catch (RuntimeException ex) {
                    auditService.log(orderId, vendorId, "VENDOR_SETTLEMENT", "FAILED", ex.getMessage());
                    throw ex;
                }
            }

            orderRepository.updateStatus(orderId, "SUCCESS");
            auditService.log(orderId, null, "CHECKOUT", "SUCCESS", "Thanh toan da vendor thanh cong");
            return new CheckoutResult(orderId, totalAmount, "SUCCESS");
        } catch (RuntimeException ex) {
            auditService.log(orderId, null, "CHECKOUT", "FAILED", ex.getMessage());
            throw ex;
        }
    }

    private List<OrderLineRequest> normalizeAndValidate(List<OrderLineRequest> requestedLines) {
        if (requestedLines == null || requestedLines.isEmpty()) {
            throw new BusinessException("Don hang khong duoc rong");
        }

        Map<Long, Integer> quantityByProduct = new HashMap<>();
        for (OrderLineRequest line : requestedLines) {
            if (line.productId() == null || line.productId() <= 0) {
                throw new BusinessException("Product ID khong hop le");
            }
            if (line.quantity() <= 0) {
                throw new BusinessException("So luong phai lon hon 0");
            }
            quantityByProduct.merge(line.productId(), line.quantity(), Integer::sum);
        }

        List<OrderLineRequest> normalized = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : quantityByProduct.entrySet()) {
            normalized.add(new OrderLineRequest(entry.getKey(), entry.getValue()));
        }
        return normalized;
    }
}

