package com.demo.ticketSale.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

// Token appena emesso, con la sua scadenza
@Getter
@AllArgsConstructor
public class JwtToken {

    private final String token;
    private final Instant expiresAt;
}
