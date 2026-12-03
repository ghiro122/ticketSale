package com.demo.ticketSale.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShowRatingResponse {
    private final Long showId;
    private final String title;
    private final Double averageRating;
    private final Long feedbackCount;
}
