package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.request.ShowRequest;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.entity.Performance;
import com.demo.ticketSale.entity.TheatreShow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ShowMapper {
    private final PerformanceMapper performanceMapper;

    // mappa show senza performance (campo omesso nel json)
    public ShowResponse toResponse(TheatreShow show) {
        return base(show).build();
    }

    // mappa show con le performance
    public ShowResponse toResponse(TheatreShow show, List<Performance> performances) {
        return base(show)
                .performances(performances.stream().map(performanceMapper::toResponse).toList())
                .build();
    }

    private ShowResponse.ShowResponseBuilder base(TheatreShow show) {
        return ShowResponse.builder()
                .id(show.getId())
                .theatreId(show.getTheatre().getId())
                .title(show.getTitle())
                .description(show.getDescription())
                .genre(show.getGenre())
                .imageUrl(show.getImageUrl())
                .durationMinutes(show.getDurationMinutes())
                .active(show.isActive());
    }

    // Copia i campi della richiesta sullo spettacolo; active resta invariato se non indicato
    public void applyRequest(ShowRequest request, TheatreShow show) {
        show.setTitle(request.getTitle().trim());
        show.setDescription(request.getDescription());
        show.setGenre(request.getGenre());
        show.setImageUrl(request.getImageUrl());
        show.setDurationMinutes(request.getDurationMinutes());
        if (request.getActive() != null) {
            show.setActive(request.getActive());
        }
    }
}
