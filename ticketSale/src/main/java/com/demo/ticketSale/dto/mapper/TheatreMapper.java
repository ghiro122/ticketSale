package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.request.TheatreRequest;
import com.demo.ticketSale.dto.response.TheatreResponse;
import com.demo.ticketSale.entity.Theatre;
import org.springframework.stereotype.Component;

@Component
public class TheatreMapper {
    public TheatreResponse toResponse(Theatre theatre) {
        return TheatreResponse.builder()
                .id(theatre.getId())
                .name(theatre.getName())
                .slug(theatre.getSlug())
                .city(theatre.getCity())
                .description(theatre.getDescription())
                .logoUrl(theatre.getLogoUrl())
                .primaryColor(theatre.getPrimaryColor())
                .active(theatre.isActive())
                .build();
    }

    public void applyRequest(TheatreRequest request, Theatre theatre) {
        theatre.setName(request.getName().trim());
        theatre.setSlug(request.getSlug());
        theatre.setCity(request.getCity());
        theatre.setDescription(request.getDescription());
        theatre.setLogoUrl(request.getLogoUrl());
        theatre.setPrimaryColor(request.getPrimaryColor());
        if (request.getActive() != null) {
            theatre.setActive(request.getActive());
        }
    }
}
