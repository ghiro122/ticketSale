package com.demo.ticketSale.test;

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
import com.demo.ticketSale.service.impl.SuperAdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuperAdminServiceImplTest {

    @Mock
    private TheatreRepo theatreRepository;

    @Mock
    private AppUserRepo userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private SuperAdminServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SuperAdminServiceImpl(theatreRepository, userRepository, passwordEncoder,
                new TheatreMapper(), new UserMapper());
    }

    private TheatreRequest theatreRequest(String name, String slug, Boolean active) {
        TheatreRequest request = new TheatreRequest();
        request.setName(name);
        request.setSlug(slug);
        request.setCity("Roma");
        request.setActive(active);
        return request;
    }

    private Theatre storedTheatre(Long id, String slug, boolean active) {
        Theatre theatre = new Theatre();
        theatre.setId(id);
        theatre.setName("Teatro Vecchio");
        theatre.setSlug(slug);
        theatre.setActive(active);
        return theatre;
    }

    private RegisterRequest adminRequest(String email) {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(email);
        request.setPassword("password123");
        request.setFullName(" Anna Verdi ");
        return request;
    }

    @Test
    void createTheatreIsActiveByDefault() {
        when(theatreRepository.existsBySlug("teatro-nuovo")).thenReturn(false);
        when(theatreRepository.save(any(Theatre.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TheatreResponse response = service.createTheatre(theatreRequest("  Teatro Nuovo ", "teatro-nuovo", null));

        assertThat(response.isActive()).isTrue();
        assertThat(response.getName()).isEqualTo("Teatro Nuovo");
        assertThat(response.getSlug()).isEqualTo("teatro-nuovo");
    }

    @Test
    void createTheatreRejectsDuplicateSlug() {
        when(theatreRepository.existsBySlug("teatro-nuovo")).thenReturn(true);

        assertThatThrownBy(() -> service.createTheatre(theatreRequest("Teatro Nuovo", "teatro-nuovo", null)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(theatreRepository, never()).save(any());
    }

    @Test
    void updateTheatreKeepsActiveWhenNotProvided() {
        Theatre theatre = storedTheatre(1L, "teatro-vecchio", false);
        when(theatreRepository.findById(1L)).thenReturn(Optional.of(theatre));
        when(theatreRepository.existsBySlugAndIdNot("teatro-nuovo", 1L)).thenReturn(false);

        TheatreResponse response = service.updateTheatre(1L, theatreRequest("Teatro Nuovo", "teatro-nuovo", null));

        assertThat(response.getName()).isEqualTo("Teatro Nuovo");
        assertThat(response.getSlug()).isEqualTo("teatro-nuovo");
        assertThat(response.isActive()).isFalse();
    }

    @Test
    void updateTheatreRejectsSlugOfAnotherTheatre() {
        when(theatreRepository.findById(1L)).thenReturn(Optional.of(storedTheatre(1L, "teatro-vecchio", true)));
        when(theatreRepository.existsBySlugAndIdNot("altro-teatro", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.updateTheatre(1L, theatreRequest("Teatro", "altro-teatro", null)))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void updateTheatreReportsNotFound() {
        when(theatreRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateTheatre(99L, theatreRequest("Teatro", "teatro", null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deactivateTheatreKeepsTheRecord() {
        Theatre theatre = storedTheatre(1L, "teatro-vecchio", true);
        when(theatreRepository.findById(1L)).thenReturn(Optional.of(theatre));

        service.deactivateTheatre(1L);

        assertThat(theatre.isActive()).isFalse();
        verify(theatreRepository, never()).delete(any());
    }

    @Test
    void createTheatreAdminBindsTheAdminToTheTheatre() {
        Theatre theatre = storedTheatre(3L, "teatro-vecchio", true);
        when(theatreRepository.findById(3L)).thenReturn(Optional.of(theatre));
        when(userRepository.existsByEmail("anna@teatro.it")).thenReturn(false);
        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = service.createTheatreAdmin(3L, adminRequest(" Anna@Teatro.IT "));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser saved = captor.getValue();
        assertThat(saved.getRole()).isEqualTo(Role.THEATRE_ADMIN);
        assertThat(saved.getTheatre()).isSameAs(theatre);
        assertThat(saved.getEmail()).isEqualTo("anna@teatro.it");
        assertThat(saved.getFullName()).isEqualTo("Anna Verdi");
        assertThat(passwordEncoder.matches("password123", saved.getPasswordHash())).isTrue();
        assertThat(response.getTheatreId()).isEqualTo(3L);
        assertThat(response.getRole()).isEqualTo(Role.THEATRE_ADMIN);
    }

    @Test
    void createTheatreAdminRejectsUnknownTheatre() {
        when(theatreRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createTheatreAdmin(99L, adminRequest("anna@teatro.it")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void createTheatreAdminRejectsDuplicateEmail() {
        when(theatreRepository.findById(3L)).thenReturn(Optional.of(storedTheatre(3L, "teatro-vecchio", true)));
        when(userRepository.existsByEmail("anna@teatro.it")).thenReturn(true);

        assertThatThrownBy(() -> service.createTheatreAdmin(3L, adminRequest("anna@teatro.it")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }
}
