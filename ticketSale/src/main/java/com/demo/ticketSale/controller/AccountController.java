package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.ChangePasswordRequest;
import com.demo.ticketSale.dto.request.UpdateProfileRequest;
import com.demo.ticketSale.dto.response.UserResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public UserResponse getProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return accountService.getProfile(user.getId());
    }

    @PutMapping
    public UserResponse updateProfile(@AuthenticationPrincipal AuthenticatedUser user,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        return accountService.updateProfile(user.getId(), request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal AuthenticatedUser user,
                               @Valid @RequestBody ChangePasswordRequest request) {
        accountService.changePassword(user.getId(), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        accountService.deleteAccount(user.getId());
    }
}
