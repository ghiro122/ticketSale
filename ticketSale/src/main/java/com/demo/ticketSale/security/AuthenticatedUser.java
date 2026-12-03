package com.demo.ticketSale.security;

import com.demo.ticketSale.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

// Utente autenticato: i dati arrivano dal token, senza interrogare il DB
@Getter
@AllArgsConstructor
public class AuthenticatedUser {

    private final Long id;
    private final Role role;
    // Null per USER e SUPER_ADMIN
    private final Long theatreId;
}
