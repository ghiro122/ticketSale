package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.request.LoginRequest;
import com.demo.ticketSale.dto.request.RegisterRequest;
import com.demo.ticketSale.dto.response.AuthResponse;
import com.demo.ticketSale.dto.response.UserResponse;
import com.demo.ticketSale.dto.mapper.UserMapper;
import com.demo.ticketSale.entity.AppUser;
import com.demo.ticketSale.entity.enums.Role;
import com.demo.ticketSale.exception.DuplicateResourceException;
import com.demo.ticketSale.repository.AppUserRepo;
import com.demo.ticketSale.security.JwtService;
import com.demo.ticketSale.security.JwtToken;
import com.demo.ticketSale.service.AuthService;
import com.demo.ticketSale.utils.EmailUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private static final String INVALID_CREDENTIALS = "Invalid credentials";

    private final AppUserRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    // Hash fittizio: serve a spendere lo stesso tempo anche quando l'email non esiste
    private final String dummyHash;

    public AuthServiceImpl(AppUserRepo userRepository, PasswordEncoder passwordEncoder,
                           JwtService jwtService, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.dummyHash = passwordEncoder.encode("dummy-password");
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = EmailUtils.normalize(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered");
        }
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(Role.USER);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmail(EmailUtils.normalize(request.getEmail())).orElse(null);
        if (user == null) {
            passwordEncoder.matches(request.getPassword(), dummyHash);
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }
        if (!user.isEnabled() || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }
        JwtToken token = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(token.getToken())
                .expiresAt(token.getExpiresAt())
                .user(userMapper.toResponse(user))
                .build();
    }

}
