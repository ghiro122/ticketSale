package com.demo.ticketSale.repository;

import com.demo.ticketSale.dto.response.DailySalesResponse;
import com.demo.ticketSale.entity.Ticket;
import com.demo.ticketSale.entity.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepo extends JpaRepository<Ticket, Long> {

    @Query("""
            select t from Ticket t
              join fetch t.booking b
              join fetch t.performanceSeat ps
              join fetch ps.seat
              join fetch ps.performance p
              join fetch p.show
              join fetch p.hall
            where t.id = :ticketId
              and b.user.id = :userId
            """)
    Optional<Ticket> findDetailedByIdAndUserId(Long ticketId, Long userId);

    @Query("""
            select t from Ticket t
              join fetch t.booking b
              join fetch t.performanceSeat ps
              join fetch ps.seat
              join fetch ps.performance p
              join fetch p.show
              join fetch p.hall
            where t.code = :code
              and b.user.id = :userId
            """)
    Optional<Ticket> findDetailedByCodeAndUserId(UUID code, Long userId);

    @Query("""
            select t from Ticket t
              join fetch t.booking b
              join fetch t.performanceSeat ps
              join fetch ps.seat
              join fetch ps.performance p
              join fetch p.show
              join fetch p.hall
            where b.user.id = :userId
            order by p.startsAt desc, t.id
            """)
    List<Ticket> findDetailedByUserId(Long userId);

    @Query("""
            select t from Ticket t
              join fetch t.booking b
              join fetch t.performanceSeat ps
              join fetch ps.seat
              join fetch ps.performance p
              join fetch p.show
              join fetch p.hall
            where b.id in :bookingIds
            order by t.id
            """)
    List<Ticket> findDetailedByBookingIds(Collection<Long> bookingIds);


    // tickets per performance, con status, seat e booking
    @Query("""
            select t from Ticket t
              join fetch t.booking
              join fetch t.performanceSeat ps
            where ps.performance.id = :performanceId
              and t.status = :status
            """)
    List<Ticket> findByPerformanceIdAndStatus(Long performanceId, TicketStatus status);

    boolean existsByBookingIdAndStatus(Long bookingId, TicketStatus status);

    // true se user ha un ticket con certo status per performance (iniziato prima di)
    @Query("""
            select case when count(t) > 0 then true else false end
            from Ticket t
            where t.booking.user.id = :userId
              and t.status = :status
              and t.performanceSeat.performance.show.id = :showId
              and t.performanceSeat.performance.startsAt < :now
            """)
    boolean existsAttendedByUser(Long userId, Long showId, TicketStatus status, Instant now);


    // dashboard, revenue di un theatre dai biglietti con certo status. vuoto se none
    @Query("select sum(t.price) from Ticket t "
            + "where t.status = com.demo.ticketSale.entity.enums.TicketStatus.VALID "
            + "and t.performanceSeat.performance.show.theatre.id = :theatreId")
    Optional<BigDecimal> sumPriceByTheatre(@Param("theatreId") Long theatreId);


    // Biglietti validi venduti per giorno di acquisto, a partire dall'istante indicato
    @Query("select new com.demo.ticketSale.dto.response.DailySalesResponse("
            + "year(b.createdAt), month(b.createdAt), day(b.createdAt), count(t)) "
            + "from Ticket t join t.booking b "
            + "where t.status = it.stagepass.ticketing.entity.enums.TicketStatus.VALID "
            + "and t.performanceSeat.performance.show.theatre.id = :theatreId "
            + "and b.createdAt >= :since "
            + "group by year(b.createdAt), month(b.createdAt), day(b.createdAt) "
            + "order by year(b.createdAt), month(b.createdAt), day(b.createdAt)")
    List<DailySalesResponse> findDailySalesByTheatre(@Param("theatreId") Long theatreId,
                                                     @Param("since") Instant since);

    // True se per la replica esiste almeno un biglietto, in qualunque stato
    boolean existsByPerformanceSeatPerformanceId(Long performanceId);

    // Biglietti di una replica con prenotazione e posto già caricati
    @Query("select t from Ticket t join fetch t.booking join fetch t.performanceSeat ps "
            + "where ps.performance.id = :performanceId and t.status = :status")
    List<Ticket> findDetailedByPerformanceIdAndStatus(@Param("performanceId") Long performanceId,
                                                      @Param("status") TicketStatus status);

    @Query("select count(t) > 0 from Ticket t "
            + "where t.booking.user.id = :userId "
            + "and t.status = com.demo.ticketSale.entity.enums.TicketStatus.VALID "
            + "and t.performanceSeat.performance.show.id = :showId "
            + "and t.performanceSeat.performance.startsAt < :now")
    boolean existsAttendedByUser(@Param("userId") Long userId,
                                 @Param("showId") Long showId,
                                 @Param("now") Instant now);
}
