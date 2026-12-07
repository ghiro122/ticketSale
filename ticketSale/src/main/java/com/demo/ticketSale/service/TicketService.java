package com.demo.ticketSale.service;


import com.demo.ticketSale.dto.response.TicketResponse;

import java.util.List;

public interface TicketService {

    List<TicketResponse> listTickets(Long userId);

    // Annulla un biglietto dell'utente, fino a 24 ore prima della replica
    TicketResponse cancelTicket(Long userId, Long ticketId);
}
