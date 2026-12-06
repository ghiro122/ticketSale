package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.response.SeatResponse;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.dto.response.TheatreResponse;
import com.demo.ticketSale.service.CatalogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogueController {

    private final CatalogueService catalogueService;

    @GetMapping("/theatres")
    public List<TheatreResponse> listTheatres() {
        return catalogueService.listTheatres();
    }

    @GetMapping("/theatres/{slug}")
    public TheatreResponse getTheatre(@PathVariable String slug) {
        return catalogueService.getTheatre(slug);
    }

    // from e to in formato ISO, per esempio 2026-12-10T00:00:00Z
    @GetMapping("/theatres/{slug}/shows")
    public List<ShowResponse> listShows(@PathVariable String slug,
                                        @RequestParam(required = false) String genre,
                                        @RequestParam(required = false) Instant from,
                                        @RequestParam(required = false) Instant to) {
        return catalogueService.listShows(slug, genre, from, to);
    }

    @GetMapping("/shows/{id}")
    public ShowResponse getShow(@PathVariable Long id) {
        return catalogueService.getShow(id);
    }

    @GetMapping("/performances/{id}/seats")
    public List<SeatResponse> getSeatMap(@PathVariable Long id) {
        return catalogueService.getSeatMap(id);
    }
}
