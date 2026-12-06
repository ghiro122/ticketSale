package com.demo.ticketSale.service;


import com.demo.ticketSale.dto.response.BookingResponse;

import java.util.Collection;
import java.util.List;

public interface BookingService {

    // Trasforma i posti bloccati dall'utente in biglietti pagati; idempotente sulla chiave indicata
    BookingResponse checkout(Long userId, Long performanceId, Collection<Long> seatIds, String idempotencyKey);

    List<BookingResponse> listBookings(Long userId);
}
