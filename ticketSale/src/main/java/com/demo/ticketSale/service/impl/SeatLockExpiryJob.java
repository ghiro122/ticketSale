package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Attività periodica che libera i blocchi scaduti; l'intervallo viene da app.lock-cleanup-interval-ms
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatLockExpiryJob {

    private final SeatLockService seatLockService;

    @Scheduled(fixedDelayString = "${app.lock-cleanup-interval-ms}")
    public void releaseExpiredLocks() {
        int released = seatLockService.releaseExpiredLocks();
        if (released > 0) {
            log.info("Released {} expired seat locks", released);
        }
    }
}
