package com.demo.ticketSale.service;

import java.math.BigDecimal;

public interface PaymentService {

    // Esegue il pagamento; restituisce false se viene rifiutato
    boolean charge(Long userId, BigDecimal amount);
}
