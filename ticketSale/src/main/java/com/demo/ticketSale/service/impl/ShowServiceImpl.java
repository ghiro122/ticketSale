package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.ShowMapper;
import com.demo.ticketSale.dto.request.ShowRequest;
import com.demo.ticketSale.dto.response.ShowResponse;
import com.demo.ticketSale.entity.TheatreShow;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.TheatreRepo;
import com.demo.ticketSale.repository.TheatreShowRepo;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.security.TheatreAccessGuard;
import com.demo.ticketSale.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowServiceImpl implements ShowService {

    private final TheatreShowRepo showRepository;
    private final TheatreRepo theatreRepository;
    private final TheatreAccessGuard accessGuard;
    private final ShowMapper showMapper;

    @Override
    public List<ShowResponse> listShows(AuthenticatedUser admin) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        return showRepository.findByTheatreIdOrderByTitle(theatreId).stream()
                .map(showMapper::toResponse)
                .toList();
    }

    @Override
    public ShowResponse getShow(AuthenticatedUser admin, Long showId) {
        return showMapper.toResponse(findShow(accessGuard.requireTheatreId(admin), showId));
    }

    @Override
    @Transactional
    public ShowResponse createShow(AuthenticatedUser admin, ShowRequest request) {
        Long theatreId = accessGuard.requireTheatreId(admin);
        TheatreShow show = new TheatreShow();
        show.setTheatre(theatreRepository.getReferenceById(theatreId));
        showMapper.applyRequest(request, show);
        return showMapper.toResponse(showRepository.save(show));
    }

    @Override
    @Transactional
    public ShowResponse updateShow(AuthenticatedUser admin, Long showId, ShowRequest request) {
        TheatreShow show = findShow(accessGuard.requireTheatreId(admin), showId);
        showMapper.applyRequest(request, show);
        return showMapper.toResponse(show);
    }

    @Override
    @Transactional
    public void deactivateShow(AuthenticatedUser admin, Long showId) {
        findShow(accessGuard.requireTheatreId(admin), showId).setActive(false);
    }

    // Cerca lo spettacolo solo tra quelli del teatro dell'admin: gli altri risultano inesistenti (404)
    private TheatreShow findShow(Long theatreId, Long showId) {
        return showRepository.findByIdAndTheatreId(showId, theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
    }
}
