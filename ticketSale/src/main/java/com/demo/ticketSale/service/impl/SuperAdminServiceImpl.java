package com.demo.ticketSale.service.impl;

import com.demo.ticketSale.dto.mapper.TheatreMapper;
import com.demo.ticketSale.dto.mapper.UserMapper;
import com.demo.ticketSale.dto.request.RegisterRequest;
import com.demo.ticketSale.dto.request.TheatreRequest;
import com.demo.ticketSale.dto.response.TheatreResponse;
import com.demo.ticketSale.dto.response.UserResponse;
import com.demo.ticketSale.entity.AppUser;
import com.demo.ticketSale.entity.Theatre;
import com.demo.ticketSale.entity.enums.Role;
import com.demo.ticketSale.exception.DuplicateResourceException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.AppUserRepo;
import com.demo.ticketSale.repository.TheatreRepo;
import com.demo.ticketSale.service.SuperAdminService;
import com.demo.ticketSale.utils.EmailUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuperAdminServiceImpl implements SuperAdminService {

    private final TheatreRepo theatreRepository;
    private final AppUserRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TheatreMapper theatreMapper;
    private final UserMapper userMapper;

    @Override
    public List<TheatreResponse> listTheatres() {
        return theatreRepository.findAll(Sort.by("name")).stream()
                .map(theatreMapper::toResponse)
                .toList();
    }

    @Override
    public TheatreResponse getTheatre(Long id) {
        return theatreMapper.toResponse(findTheatre(id));
    }

    @Override
    @Transactional
    public TheatreResponse createTheatre(TheatreRequest request) {
        if (theatreRepository.existsBySlug(request.getSlug())) {
            throw new DuplicateResourceException("Slug already in use");
        }
        Theatre theatre = new Theatre();
        theatreMapper.applyRequest(request, theatre);
        return theatreMapper.toResponse(theatreRepository.save(theatre));
    }

    @Override
    @Transactional
    public TheatreResponse updateTheatre(Long id, TheatreRequest request) {
        Theatre theatre = findTheatre(id);
        // Lo slug può restare uguale a quello attuale, ma non a quello di un altro teatro
        if (theatreRepository.existsBySlugAndIdNot(request.getSlug(), id)) {
            throw new DuplicateResourceException("Slug already in use");
        }
        theatreMapper.applyRequest(request, theatre);
        return theatreMapper.toResponse(theatre);
    }

    @Override
    @Transactional
    public void deactivateTheatre(Long id) {
        findTheatre(id).setActive(false);
    }

    @Override
    @Transactional
    public UserResponse createTheatreAdmin(Long theatreId, RegisterRequest request) {
        Theatre theatre = findTheatre(theatreId);
        String email = EmailUtils.normalize(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered");
        }
        AppUser admin = new AppUser();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setFullName(request.getFullName().trim());
        admin.setRole(Role.THEATRE_ADMIN);
        admin.setTheatre(theatre);
        return userMapper.toResponse(userRepository.save(admin));
    }

    private Theatre findTheatre(Long id) {
        return theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
    }
}
