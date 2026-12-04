package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.HallResponse;
import com.demo.ticketSale.entity.Hall;
import org.springframework.stereotype.Component;

@Component
public class HallMapper {

    public HallResponse toResponse(Hall hall) {
        return HallResponse.builder()
                .id(hall.getId())
                .theatreId(hall.getTheatre().getId())
                .name(hall.getName())
                .build();
    }
}
