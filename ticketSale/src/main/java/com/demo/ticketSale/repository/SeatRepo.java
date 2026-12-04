package com.demo.ticketSale.repository;

import com.demo.ticketSale.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface SeatRepo extends JpaRepository<Seat, Long> {

    List<Seat> findByHallIdOrderByRowLabelAscSeatNumberAsc(Long hallId);

    List<Seat> findByIdInAndHallId(Collection<Long> ids, Long hallId);

    boolean existsByHallId(Long hallId);

    // Cancella in blocco i posti di una sala, senza caricarli uno per uno
    @Modifying
    @Query("delete from Seat s where s.hall.id = :hallId")
    void deleteByHallId(Long hallId);
}
