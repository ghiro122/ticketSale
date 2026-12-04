package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class HallResponse {

    private final Long id;
    private final Long theatreId;
    private final String name;
}
