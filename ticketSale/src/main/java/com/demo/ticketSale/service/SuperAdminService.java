package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.request.RegisterRequest;
import com.demo.ticketSale.dto.request.TheatreRequest;
import com.demo.ticketSale.dto.response.TheatreResponse;
import com.demo.ticketSale.dto.response.UserResponse;

import java.util.List;

public interface SuperAdminService {

    // Elenca tutti i teatri, anche quelli disattivati
    List<TheatreResponse> listTheatres();

    TheatreResponse getTheatre(Long id);

    TheatreResponse createTheatre(TheatreRequest request);

    TheatreResponse updateTheatre(Long id, TheatreRequest request);

    // Disattiva il teatro senza cancellarlo, perché ha dati collegati
    void deactivateTheatre(Long id);

    // Crea un utente THEATRE_ADMIN legato al teatro indicato
    UserResponse createTheatreAdmin(Long theatreId, RegisterRequest request);
}
