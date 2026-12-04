package com.demo.ticketSale.service;

import com.demo.ticketSale.dto.request.LoginRequest;
import com.demo.ticketSale.dto.request.RegisterRequest;
import com.demo.ticketSale.dto.response.AuthResponse;
import com.demo.ticketSale.dto.response.UserResponse;

public interface AuthService {
    // Registra un nuovo utente con ruolo USER
    UserResponse register(RegisterRequest request);

    // Verifica le credenziali ed emette il token
    AuthResponse login(LoginRequest request);
}
