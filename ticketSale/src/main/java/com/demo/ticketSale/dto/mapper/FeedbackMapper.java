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
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .authorName(displayName(feedback.getUser().getFullName()))
                .createdAt(feedback.getCreatedAt())
                .build();
    }

    public ShowFeedbackResponse toShowResponse(Double averageRating, List<Feedback> feedbacks) {
        return ShowFeedbackResponse.builder()
                .averageRating(averageRating)
                .totalCount(feedbacks.size())
                .feedbacks(feedbacks.stream().map(this::toResponse).toList())
                .build();
    }

    // Nell'elenco pubblico mostro solo il nome di battesimo
    private String displayName(String fullName) {
        String trimmed = fullName.trim();
        int space = trimmed.indexOf(' ');
        return space < 0 ? trimmed : trimmed.substring(0, space);
    }
}
