package com.demo.ticketSale.dto.mapper;

import com.demo.ticketSale.dto.response.FeedbackResponse;
import com.demo.ticketSale.dto.response.ShowFeedbackResponse;
import com.demo.ticketSale.entity.Feedback;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FeedbackMapper {
    public FeedbackResponse toResponse(Feedback feedback) {
        return FeedbackResponse.builder()
                .id(feedback.getId())
                .authorName(feedback.getUser().getFullName())
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .createdAt(feedback.getCreatedAt())
                .build();
    }

    public ShowFeedbackResponse toShowFeedbackResponse(Double averageRating, List<Feedback> feedback) {
        return ShowFeedbackResponse.builder()
                .averageRating(averageRating)
                .feedbackCount(feedback.size())
                .feedback(feedback.stream().map(this::toResponse).toList())
                .build();
    }
}
