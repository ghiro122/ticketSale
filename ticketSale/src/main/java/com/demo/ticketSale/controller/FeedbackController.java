package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.FeedbackRequest;
import com.demo.ticketSale.dto.response.FeedbackResponse;
import com.demo.ticketSale.dto.response.ShowFeedbackResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/shows/{showId}/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    public ShowFeedbackResponse listForShow(@PathVariable Long showId) {
        return feedbackService.listForShow(showId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackResponse create(@AuthenticationPrincipal AuthenticatedUser user,
                                   @PathVariable Long showId,
                                   @Valid @RequestBody FeedbackRequest request) {
        return feedbackService.create(user.getId(), showId, request);
    }
}
