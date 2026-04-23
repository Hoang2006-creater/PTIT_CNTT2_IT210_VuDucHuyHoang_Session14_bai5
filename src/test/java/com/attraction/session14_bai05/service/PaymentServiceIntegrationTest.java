package com.attraction.session14_bai05.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.attraction.session14_bai05.exception.BusinessException;
import com.attraction.session14_bai05.model.OrderLineRequest;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "flash.console.enabled=false")
class PaymentServiceIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private WalletService walletService;

    @Test
    void checkoutSuccessWhenAllVendorsHaveStock() {
        BigDecimal before = walletService.customerBalance();

        paymentService.checkoutMultiVendor(
                WalletService.CUSTOMER_WALLET_ID,
                List.of(new OrderLineRequest(1L, 1), new OrderLineRequest(2L, 1))
        );

        BigDecimal after = walletService.customerBalance();
        assertThat(after).isEqualByComparingTo(before.subtract(new BigDecimal("300000.00")));
    }

    @Test
    void checkoutRollbackWhenOneVendorOutOfStock() {
        BigDecimal before = walletService.customerBalance();

        assertThatThrownBy(() -> paymentService.checkoutMultiVendor(
                WalletService.CUSTOMER_WALLET_ID,
                List.of(new OrderLineRequest(1L, 1), new OrderLineRequest(4L, 99))
        )).isInstanceOf(BusinessException.class);

        BigDecimal after = walletService.customerBalance();
        assertThat(after).isEqualByComparingTo(before);
    }
}

