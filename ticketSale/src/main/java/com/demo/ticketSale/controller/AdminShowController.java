package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.ShowRequest;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/shows")
@PreAuthorize("hasRole('THEATRE_ADMIN')")
@RequiredArgsConstructor
public class AdminShowController {

    private final ShowService showService;

    @GetMapping
    public List<ShowResponse> list(@AuthenticationPrincipal AuthenticatedUser admin) {
        return showService.listShows(admin);
    }

    @GetMapping("/{id}")
    public ShowResponse get(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        return showService.getShow(admin, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShowResponse create(@AuthenticationPrincipal AuthenticatedUser admin,
                               @Valid @RequestBody ShowRequest request) {
        return showService.createShow(admin, request);
    }

    @PutMapping("/{id}")
    public ShowResponse update(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id,
                               @Valid @RequestBody ShowRequest request) {
        return showService.updateShow(admin, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        showService.deactivateShow(admin, id);
    }
}
