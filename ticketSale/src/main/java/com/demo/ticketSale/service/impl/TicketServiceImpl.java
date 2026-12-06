package com.demo.ticketSale.service.impl;


import com.demo.ticketSale.dto.mapper.TicketMapper;
import com.demo.ticketSale.dto.response.TicketResponse;
import com.demo.ticketSale.repository.TicketRepo;
import com.demo.ticketSale.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketServiceImpl implements TicketService {

    private final TicketRepo ticketRepository;
    private final TicketMapper ticketMapper;

    @Override
    public List<TicketResponse> listTickets(Long userId) {
        return ticketRepository.findDetailedByUserId(userId).stream()
                .map(ticketMapper::toResponse)
                .toList();
    }
}
