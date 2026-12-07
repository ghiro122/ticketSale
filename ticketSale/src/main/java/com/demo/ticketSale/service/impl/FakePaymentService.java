package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.service.PaymentService;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

// Pagamento simulato: accetta sempre, a meno che un test non lo configuri per rifiutare
@Service
public class FakePaymentService implements PaymentService {

    @Setter
    private volatile boolean failing = false;

    @Override
    public boolean charge(Long userId, BigDecimal amount) {
        return !failing;
    }

    @Override
    public void refund(Long userId, BigDecimal amount) {
        // il rimborso simulato non deve fare nulla
    }
}
