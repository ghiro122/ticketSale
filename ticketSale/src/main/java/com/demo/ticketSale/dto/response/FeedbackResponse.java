package com.demo.ticketSale.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class FeedbackResponse {

    private final Long id;
    private final Integer rating;
    private final String comment;
    private final String authorName;
    private final Instant createdAt;
}
