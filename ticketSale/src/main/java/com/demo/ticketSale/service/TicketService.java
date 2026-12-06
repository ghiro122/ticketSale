package com.demo.ticketSale.service;


import com.demo.ticketSale.dto.response.TicketResponse;

import java.util.List;

public interface TicketService {

    List<TicketResponse> listTickets(Long userId);
}
