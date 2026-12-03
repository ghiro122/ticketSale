package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.request.ChangePasswordRequest;
import com.demo.ticketSale.dto.request.UpdateProfileRequest;
import com.demo.ticketSale.dto.response.UserResponse;

public interface AccountService {
    UserResponse getProfile(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    // Anonimizza l'account invece di cancellarlo, per conservare prenotazioni e biglietti
    void deleteAccount(Long userId);
}
