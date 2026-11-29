package com.demo.ticketSale.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class AuthResponse {

    private final String token;
    private final Instant expiresAt;
    private final UserResponse user;
}