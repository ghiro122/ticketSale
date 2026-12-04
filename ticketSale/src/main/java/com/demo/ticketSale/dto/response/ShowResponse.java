package com.demo.ticketSale.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ShowResponse {

    private final Long id;
    private final Long theatreId;
    private final String title;
    private final String description;
    private final String genre;
    private final String imageUrl;
    private final int durationMinutes;
    private final boolean active;


    // performance future. omesse dal json se endpoint non le include
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final List<PerformanceResponse> performances;
}