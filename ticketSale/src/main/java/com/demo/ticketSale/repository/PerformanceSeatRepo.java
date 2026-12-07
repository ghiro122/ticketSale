package com.demo.ticketSale.repository;

import com.demo.ticketSale.dto.response.PerformanceOccupancyResponse;
import com.demo.ticketSale.entity.PerformanceSeat;
import com.demo.ticketSale.entity.enums.PerformanceStatus;
import com.demo.ticketSale.entity.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface PerformanceSeatRepo extends JpaRepository<PerformanceSeat, Long> {

    // mappa dei posti per performance, ordinati per fila e numero
    @Query("""
            select ps from PerformanceSeat ps
              join fetch ps.seat s
            where ps.performance.id = :performanceId
            order by s.rowLabel, s.seatNumber
            """)
    List<PerformanceSeat> findSeatMap(Long performanceId);


    // carica posti per performance (no lock DB)
    @Query("""
            select ps from PerformanceSeat ps
              join fetch ps.seat
            where ps.performance.id = :performanceId
              and ps.seat.id in :seatIds
            order by ps.id
            """)
    List<PerformanceSeat> findByPerformanceIdAndSeatIds(Long performanceId, Collection<Long> seatIds);

    // posti occupati in una performance da utente (con status)
    @Query("""
            select ps from PerformanceSeat ps
            where ps.performance.id = :performanceId
              and ps.lockedBy.id = :userId
              and ps.status = :status
            """)
    List<PerformanceSeat> findHeldByUser(Long performanceId, Long userId, SeatStatus status);


    // libera i lock scaduti con un update.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update PerformanceSeat ps
               set ps.status = :free,
                   ps.lockedUntil = null,
                   ps.lockedBy = null,
                   ps.version = ps.version + 1
             where ps.status = :locked
               and ps.lockedUntil < :now
            """)
    int releaseExpiredLocks(SeatStatus free, SeatStatus locked, Instant now);


    @Modifying(flushAutomatically = true)
    @Query(value = """
            insert into performance_seat (performance_id, seat_id)
            select :performanceId, s.id
            from seat s
            where s.hall_id = :hallId and s.enabled = true
            """, nativeQuery = true)
    int createForPerformance(Long performanceId, Long hallId);


    // dashboard, totale e seat venduti per ogni performanc
    @Query("""
            select new com.demo.ticketSale.dto.response.PerformanceOccupancyResponse(
                                   p.id, s.title, p.startsAt,
                                   count(ps.id),
                                   count(case when ps.status = :sold then 1 end))
            from Performance p
              join p.show s
              left join PerformanceSeat ps on ps.performance = p
            where s.theatre.id = :theatreId
              and p.status = :performanceStatus
            group by p.id, s.title, p.startsAt
            order by p.startsAt desc
            """)
    List<PerformanceOccupancyResponse> findOccupancyByTheatre(Long theatreId, PerformanceStatus performanceStatus,
                                                              SeatStatus sold);

    // Cancella in blocco i posti di una replica, senza caricarli uno per uno
    @Modifying
    @Query("delete from PerformanceSeat ps where ps.performance.id = :performanceId")
    void deleteByPerformanceId(Long performanceId);


}
