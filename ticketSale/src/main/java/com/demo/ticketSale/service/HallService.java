package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.request.GenerateSeatsRequest;
import com.demo.ticketSale.dto.request.HallRequest;
import com.demo.ticketSale.dto.request.UpdateSeatsRequest;
import com.demo.ticketSale.dto.response.HallResponse;
import com.demo.ticketSale.dto.response.HallSeatResponse;
import com.demo.ticketSale.security.AuthenticatedUser;

import java.util.List;

public interface HallService {

    List<HallResponse> listHalls(AuthenticatedUser admin);

    HallResponse getHall(AuthenticatedUser admin, Long hallId);

    HallResponse createHall(AuthenticatedUser admin, HallRequest request);

    HallResponse updateHall(AuthenticatedUser admin, Long hallId, HallRequest request);

    // Elimina la sala solo se non ha repliche
    void deleteHall(AuthenticatedUser admin, Long hallId);

    List<HallSeatResponse> listSeats(AuthenticatedUser admin, Long hallId);

    // Crea la griglia di posti (file A, B, C... per numero di posti per fila) di una sala ancora vuota
    List<HallSeatResponse> generateSeats(AuthenticatedUser admin, Long hallId, GenerateSeatsRequest request);

    // Imposta accessible e/o enabled su un gruppo di posti della sala
    List<HallSeatResponse> updateSeats(AuthenticatedUser admin, Long hallId, UpdateSeatsRequest request);
}