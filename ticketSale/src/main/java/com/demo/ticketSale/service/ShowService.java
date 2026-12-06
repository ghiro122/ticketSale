package com.demo.ticketSale.service;


import com.demo.ticketSale.dto.request.ShowRequest;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.security.AuthenticatedUser;

import java.util.List;

public interface ShowService {

    List<ShowResponse> listShows(AuthenticatedUser admin);

    ShowResponse getShow(AuthenticatedUser admin, Long showId);

    ShowResponse createShow(AuthenticatedUser admin, ShowRequest request);

    ShowResponse updateShow(AuthenticatedUser admin, Long showId, ShowRequest request);

    // Disattiva lo spettacolo senza cancellarlo, perché ha repliche e feedback collegati
    void deactivateShow(AuthenticatedUser admin, Long showId);
}
