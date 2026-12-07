package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ShowFeedbackResponse {

    // Null se lo spettacolo non ha ancora recensioni
    private final Double averageRating;
    private final long totalCount;
    private final List<FeedbackResponse> feedbacks;
}
