package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.response.LockResponse;

import java.util.Collection;

public interface SeatLockService {

    // Blocca da 1 a 6 posti per l'utente, tutti o nessuno
    LockResponse lockSeats(Long performanceId, Collection<Long> seatIds, Long userId);

    // Libera i blocchi ancora validi dell'utente su una replica
    void releaseSeats(Long performanceId, Long userId);

    // Libera tutti i blocchi scaduti; restituisce quanti posti sono tornati liberi
    int releaseExpiredLocks();
}
