package com.attraction.session14_bai05.service;

import com.attraction.session14_bai05.exception.BusinessException;
import com.attraction.session14_bai05.repository.WalletRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    public static final long CUSTOMER_WALLET_ID = 1L;

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public BigDecimal customerBalance() {
        return walletRepository.getBalance(CUSTOMER_WALLET_ID);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public BigDecimal topUpCustomerWallet(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("So tien nap phai lon hon 0");
        }
        int updated = walletRepository.topUp(CUSTOMER_WALLET_ID, amount);
        if (updated == 0) {
            throw new BusinessException("Khong tim thay vi khach hang");
        }
        return customerBalance();
    }
}

