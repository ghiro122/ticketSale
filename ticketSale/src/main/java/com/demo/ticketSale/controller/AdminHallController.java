package com.demo.ticketSale.controller;

import com.demo.ticketSale.dto.request.GenerateSeatsRequest;
import com.demo.ticketSale.dto.request.HallRequest;
import com.demo.ticketSale.dto.request.UpdateSeatsRequest;
import com.demo.ticketSale.dto.response.HallResponse;
import com.demo.ticketSale.dto.response.HallSeatResponse;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.service.HallService;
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
@RequestMapping("/api/v1/admin/halls")
@PreAuthorize("hasRole('THEATRE_ADMIN')")
@RequiredArgsConstructor
public class AdminHallController {

    private final HallService hallService;

    @GetMapping
    public List<HallResponse> list(@AuthenticationPrincipal AuthenticatedUser admin) {
        return hallService.listHalls(admin);
    }

    @GetMapping("/{id}")
    public HallResponse get(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        return hallService.getHall(admin, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HallResponse create(@AuthenticationPrincipal AuthenticatedUser admin,
                               @Valid @RequestBody HallRequest request) {
        return hallService.createHall(admin, request);
    }

    @PutMapping("/{id}")
    public HallResponse update(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id,
                               @Valid @RequestBody HallRequest request) {
        return hallService.updateHall(admin, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id) {
        hallService.deleteHall(admin, id);
    }

    @GetMapping("/{id}/seats")
    public List<HallSeatResponse> listSeats(@AuthenticationPrincipal AuthenticatedUser admin,
                                            @PathVariable Long id) {
        return hallService.listSeats(admin, id);
    }

    @PostMapping("/{id}/seats/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<HallSeatResponse> generateSeats(@AuthenticationPrincipal AuthenticatedUser admin,
                                                @PathVariable Long id,
                                                @Valid @RequestBody GenerateSeatsRequest request) {
        return hallService.generateSeats(admin, id, request);
    }

    @PutMapping("/{id}/seats")
    public List<HallSeatResponse> updateSeats(@AuthenticationPrincipal AuthenticatedUser admin,
                                              @PathVariable Long id,
                                              @Valid @RequestBody UpdateSeatsRequest request) {
        return hallService.updateSeats(admin, id, request);
    }
}
