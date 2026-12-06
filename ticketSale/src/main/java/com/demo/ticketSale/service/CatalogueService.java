package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.response.SeatResponse;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.dto.response.TheatreResponse;

import java.time.Instant;
import java.util.List;

public interface CatalogueService {

    List<TheatreResponse> listTheatres();

    TheatreResponse getTheatre(String slug);

    // Spettacoli attivi del teatro con le repliche future, filtrabili per genere e intervallo di date
    List<ShowResponse> listShows(String slug, String genre, Instant from, Instant to);

    ShowResponse getShow(Long showId);

    // Mappa dei posti di una replica; un lock scaduto è riportato come libero
    List<SeatResponse> getSeatMap(Long performanceId);
}
