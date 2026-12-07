package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.request.FeedbackRequest;
import com.demo.ticketSale.dto.response.FeedbackResponse;
import com.demo.ticketSale.dto.response.ShowFeedbackResponse;

public interface FeedbackService {

    // Inserisce la recensione di chi ha un biglietto valido per una replica già passata dello spettacolo
    FeedbackResponse create(Long userId, Long showId, FeedbackRequest request);

    // Recensioni pubbliche di uno spettacolo con la media dei voti
    ShowFeedbackResponse listForShow(Long showId);
}
