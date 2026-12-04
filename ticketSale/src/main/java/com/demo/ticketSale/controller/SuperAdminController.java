package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.RegisterRequest;
import com.demo.ticketSale.dto.request.TheatreRequest;
import com.demo.ticketSale.dto.response.TheatreResponse;
import com.demo.ticketSale.dto.response.UserResponse;
import com.demo.ticketSale.service.SuperAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/v1/superadmin/theatres")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class SuperAdminController {

    private final SuperAdminService superAdminService;

    @GetMapping
    public List<TheatreResponse> list() {
        return superAdminService.listTheatres();
    }

    @GetMapping("/{id}")
    public TheatreResponse get(@PathVariable Long id) {
        return superAdminService.getTheatre(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TheatreResponse create(@Valid @RequestBody TheatreRequest request) {
        return superAdminService.createTheatre(request);
    }

    @PutMapping("/{id}")
    public TheatreResponse update(@PathVariable Long id, @Valid @RequestBody TheatreRequest request) {
        return superAdminService.updateTheatre(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        superAdminService.deactivateTheatre(id);
    }

    @PostMapping("/{id}/admins")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createAdmin(@PathVariable Long id, @Valid @RequestBody RegisterRequest request) {
        return superAdminService.createTheatreAdmin(id, request);
    }
}
