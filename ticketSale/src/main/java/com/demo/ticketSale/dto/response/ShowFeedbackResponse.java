package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ShowFeedbackResponse {

    // null se show non ha feedback
    private final Double averageRating;
    private final int feedbackCount;
    private final List<FeedbackResponse> feedback;
}
