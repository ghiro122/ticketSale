package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.request.ChangePasswordRequest;
import com.demo.ticketSale.dto.request.UpdateProfileRequest;
import com.demo.ticketSale.dto.response.UserResponse;
import com.demo.ticketSale.dto.mapper.UserMapper;
import com.demo.ticketSale.entity.AppUser;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.AppUserRepo;
import com.demo.ticketSale.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountServiceImpl implements AccountService {

    private final AppUserRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserResponse getProfile(Long userId) {
        return userMapper.toResponse(findUser(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        AppUser user = findUser(userId);
        user.setFullName(request.getFullName().trim());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        AppUser user = findUser(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
    }

    @Override
    @Transactional
    public void deleteAccount(Long userId) {
        AppUser user = findUser(userId);
        user.setEmail("deleted-" + user.getId() + "@anonymous.invalid");
        user.setFullName("Deleted user");
        user.setEnabled(false);
    }

    private AppUser findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
