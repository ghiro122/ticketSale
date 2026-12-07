package com.demo.ticketSale.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class ShowRatingResponse {
    private final Long showId;
    private final String title;
    private final Double averageRating;
    private final Long ratingsCount;

    public ShowRatingResponse(Long showId, String title, Double averageRating, Long ratingsCount) {
        this.showId = showId;
        this.title = title;
        this.averageRating = Math.round(averageRating * 10) / 10.0;
        this.ratingsCount = ratingsCount;
    }
}
