package com.attraction.session14_bai05.service;

import com.attraction.session14_bai05.exception.BusinessException;
import com.attraction.session14_bai05.repository.ProductRepository;
import com.attraction.session14_bai05.repository.WalletRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorSettlementService {

    private final ProductRepository productRepository;
    private final WalletRepository walletRepository;

    public VendorSettlementService(ProductRepository productRepository, WalletRepository walletRepository) {
        this.productRepository = productRepository;
        this.walletRepository = walletRepository;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void processVendorSettlement(Long vendorId, List<SettlementLine> lines, BigDecimal vendorAmount) {
        for (SettlementLine line : lines) {
            int stockUpdated = productRepository.decreaseStock(line.productId(), line.quantity());
            if (stockUpdated == 0) {
                throw new BusinessException("San pham " + line.productId() + " khong du ton kho");
            }
        }

        int credited = walletRepository.creditVendorByVendorId(vendorId, vendorAmount);
        if (credited == 0) {
            throw new BusinessException("Khong tim thay vi cua vendor " + vendorId);
        }
    }

    public record SettlementLine(Long productId, int quantity) {
    }
}

