package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.FeedbackMapper;
import com.demo.ticketSale.dto.request.FeedbackRequest;
import com.demo.ticketSale.dto.response.FeedbackResponse;
import com.demo.ticketSale.dto.response.ShowFeedbackResponse;
import com.demo.ticketSale.entity.AppUser;
import com.demo.ticketSale.entity.Feedback;
import com.demo.ticketSale.entity.TheatreShow;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.DuplicateResourceException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.AppUserRepo;
import com.demo.ticketSale.repository.FeedbackRepo;
import com.demo.ticketSale.repository.TheatreShowRepo;
import com.demo.ticketSale.repository.TicketRepo;
import com.demo.ticketSale.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepo feedbackRepository;
    private final TheatreShowRepo showRepository;
    private final AppUserRepo userRepository;
    private final TicketRepo ticketRepository;
    private final FeedbackMapper feedbackMapper;

    @Override
    @Transactional
    public FeedbackResponse create(Long userId, Long showId, FeedbackRequest request) {
        TheatreShow show = findActiveShow(showId);
        if (feedbackRepository.existsByUserIdAndShowId(userId, showId)) {
            throw new DuplicateResourceException("You have already reviewed this show");
        }
        if (!ticketRepository.existsAttendedByUser(userId, showId, Instant.now())) {
            throw new BusinessRuleException("You can review only shows you have attended");
        }
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Feedback feedback = new Feedback();
        feedback.setUser(user);
        feedback.setShow(show);
        feedback.setRating(request.getRating());
        feedback.setComment(normalizeComment(request.getComment()));
        feedback.setCreatedAt(Instant.now());
        return feedbackMapper.toResponse(feedbackRepository.save(feedback));
    }

    @Override
    public ShowFeedbackResponse listForShow(Long showId) {
        findActiveShow(showId);
        List<Feedback> feedbacks = feedbackRepository.findByShowIdWithUser(showId);
        Double average = feedbackRepository.findAverageRatingByShowId(showId)
                .map(this::roundToOneDecimal)
                .orElse(null);
        return feedbackMapper.toShowResponse(average, feedbacks);
    }

    private TheatreShow findActiveShow(Long showId) {
        return showRepository.findByIdAndActiveTrue(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
    }

    // Un commento vuoto o di soli spazi viene salvato come assente
    private String normalizeComment(String comment) {
        if (comment == null || comment.isBlank()) {
            return null;
        }
        return comment.trim();
    }

    private double roundToOneDecimal(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
