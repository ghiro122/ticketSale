package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TheatreResponse {

    private final Long id;
    private final String name;
    private final String slug;
    private final String city;
    private final String description;
    private final String logoUrl;
    private final String primaryColor;
    private final boolean active;
}