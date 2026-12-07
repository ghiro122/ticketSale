package com.demo.ticketSale.service;

import java.math.BigDecimal;

public interface PaymentService {

    // Esegue il pagamento; restituisce false se viene rifiutato
    boolean charge(Long userId, BigDecimal amount);

    // Rimborsa un importo all'utente (simulato)
    void refund(Long userId, BigDecimal amount);
}
