package com.demo.ticketSale.security;

import com.demo.ticketSale.entity.enums.Role;
import com.demo.ticketSale.exception.ForbiddenOperationException;
import org.springframework.stereotype.Component;

// Unico punto in cui si ricava il teatro di un admin: tutti i service admin passano da qui
@Component
public class TheatreAccessGuard {

    // Restituisce il teatro dell'admin che chiama; rifiuta chi non è un admin di teatro
    public Long requireTheatreId(AuthenticatedUser user) {
        if (user.getRole() != Role.THEATRE_ADMIN || user.getTheatreId() == null) {
            throw new ForbiddenOperationException("Theatre admin role required");
        }
        return user.getTheatreId();
    }
}
