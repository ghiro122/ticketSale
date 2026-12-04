package com.demo.ticketSale.test;

import com.demo.ticketSale.dto.mapper.HallMapper;
import com.demo.ticketSale.dto.mapper.SeatMapper;
import com.demo.ticketSale.dto.request.GenerateSeatsRequest;
import com.demo.ticketSale.dto.request.HallRequest;
import com.demo.ticketSale.dto.request.UpdateSeatsRequest;
import com.demo.ticketSale.dto.response.HallResponse;
import com.demo.ticketSale.dto.response.HallSeatResponse;
import com.demo.ticketSale.entity.Hall;
import com.demo.ticketSale.entity.Seat;
import com.demo.ticketSale.entity.Theatre;
import com.demo.ticketSale.entity.enums.Role;
import com.demo.ticketSale.exception.BusinessRuleException;
import com.demo.ticketSale.exception.DuplicateResourceException;
import com.demo.ticketSale.exception.ForbiddenOperationException;
import com.demo.ticketSale.exception.ResourceNotFoundException;
import com.demo.ticketSale.repository.HallRepo;
import com.demo.ticketSale.repository.PerformanceRepo;
import com.demo.ticketSale.repository.SeatRepo;
import com.demo.ticketSale.repository.TheatreRepo;
import com.demo.ticketSale.security.AuthenticatedUser;
import com.demo.ticketSale.security.TheatreAccessGuard;
import com.demo.ticketSale.service.impl.HallServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HallServiceImplTest {

    private static final Long THEATRE_ID = 10L;
    private static final Long HALL_ID = 5L;

    @Mock
    private HallRepo hallRepository;

    @Mock
    private SeatRepo seatRepository;

    @Mock
    private PerformanceRepo performanceRepository;

    @Mock
    private TheatreRepo theatreRepository;

    private final AuthenticatedUser admin = new AuthenticatedUser(1L, Role.THEATRE_ADMIN, THEATRE_ID);

    private HallServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new HallServiceImpl(hallRepository, seatRepository, performanceRepository,
                theatreRepository, new TheatreAccessGuard(), new HallMapper(), new SeatMapper());
    }

    private Theatre theatre() {
        Theatre theatre = new Theatre();
        theatre.setId(THEATRE_ID);
        return theatre;
    }

    private Hall storedHall() {
        Hall hall = new Hall();
        hall.setId(HALL_ID);
        hall.setName("Sala Vecchia");
        hall.setTheatre(theatre());
        return hall;
    }

    private Seat seat(Long id, String row, int number) {
        Seat seat = new Seat();
        seat.setId(id);
        seat.setHall(storedHall());
        seat.setRowLabel(row);
        seat.setSeatNumber(number);
        return seat;
    }

    private HallRequest hallRequest(String name) {
        HallRequest request = new HallRequest();
        request.setName(name);
        return request;
    }

    private UpdateSeatsRequest updateRequest(List<Long> ids, Boolean accessible, Boolean enabled) {
        UpdateSeatsRequest request = new UpdateSeatsRequest();
        request.setSeatIds(ids);
        request.setAccessible(accessible);
        request.setEnabled(enabled);
        return request;
    }

    @Test
    void createHallBindsTheHallToTheAdminTheatre() {
        when(hallRepository.existsByTheatreIdAndName(THEATRE_ID, "Sala Grande")).thenReturn(false);
        when(theatreRepository.getReferenceById(THEATRE_ID)).thenReturn(theatre());
        when(hallRepository.save(any(Hall.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HallResponse response = service.createHall(admin, hallRequest("  Sala Grande "));

        assertThat(response.getName()).isEqualTo("Sala Grande");
        assertThat(response.getTheatreId()).isEqualTo(THEATRE_ID);
    }

    @Test
    void createHallRejectsDuplicateNameInTheSameTheatre() {
        when(hallRepository.existsByTheatreIdAndName(THEATRE_ID, "Sala Grande")).thenReturn(true);

        assertThatThrownBy(() -> service.createHall(admin, hallRequest("Sala Grande")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(hallRepository, never()).save(any());
    }

    @Test
    void usersWhoAreNotTheatreAdminsAreRejected() {
        AuthenticatedUser user = new AuthenticatedUser(2L, Role.USER, null);
        AuthenticatedUser adminWithoutTheatre = new AuthenticatedUser(3L, Role.THEATRE_ADMIN, null);

        assertThatThrownBy(() -> service.listHalls(user)).isInstanceOf(ForbiddenOperationException.class);
        assertThatThrownBy(() -> service.listHalls(adminWithoutTheatre))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void hallOfAnotherTheatreIsReportedAsNotFound() {
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getHall(admin, HALL_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateHallRejectsNameUsedByAnotherHall() {
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(storedHall()));
        when(hallRepository.existsByTheatreIdAndNameAndIdNot(THEATRE_ID, "Sala Grande", HALL_ID))
                .thenReturn(true);

        assertThatThrownBy(() -> service.updateHall(admin, HALL_ID, hallRequest("Sala Grande")))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void deleteHallIsRefusedWhenItHasPerformances() {
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(storedHall()));
        when(performanceRepository.existsByHallId(HALL_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteHall(admin, HALL_ID))
                .isInstanceOf(BusinessRuleException.class);
        verify(hallRepository, never()).delete(any());
    }

    @Test
    void deleteHallRemovesSeatsAndHall() {
        Hall hall = storedHall();
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(hall));
        when(performanceRepository.existsByHallId(HALL_ID)).thenReturn(false);

        service.deleteHall(admin, HALL_ID);

        verify(seatRepository).deleteByHallId(HALL_ID);
        verify(hallRepository).delete(hall);
    }

    @Test
    @SuppressWarnings("unchecked")
    void generateSeatsCreatesTheFullGrid() {
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(storedHall()));
        when(seatRepository.existsByHallId(HALL_ID)).thenReturn(false);
        when(seatRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        GenerateSeatsRequest request = new GenerateSeatsRequest();
        request.setRows(2);
        request.setSeatsPerRow(3);

        List<HallSeatResponse> response = service.generateSeats(admin, HALL_ID, request);

        ArgumentCaptor<List<Seat>> captor = ArgumentCaptor.forClass(List.class);
        verify(seatRepository).saveAll(captor.capture());
        assertThat(captor.getValue())
                .extracting(Seat::getRowLabel, Seat::getSeatNumber)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("A", 1),
                        org.assertj.core.groups.Tuple.tuple("A", 2),
                        org.assertj.core.groups.Tuple.tuple("A", 3),
                        org.assertj.core.groups.Tuple.tuple("B", 1),
                        org.assertj.core.groups.Tuple.tuple("B", 2),
                        org.assertj.core.groups.Tuple.tuple("B", 3));
        assertThat(captor.getValue()).allMatch(seat -> seat.isEnabled() && !seat.isAccessible());
        assertThat(response).hasSize(6);
    }

    @Test
    void generateSeatsIsRefusedWhenTheHallAlreadyHasSeats() {
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(storedHall()));
        when(seatRepository.existsByHallId(HALL_ID)).thenReturn(true);
        GenerateSeatsRequest request = new GenerateSeatsRequest();
        request.setRows(1);
        request.setSeatsPerRow(1);

        assertThatThrownBy(() -> service.generateSeats(admin, HALL_ID, request))
                .isInstanceOf(BusinessRuleException.class);
        verify(seatRepository, never()).saveAll(any());
    }

    @Test
    void updateSeatsChangesOnlyTheFlagsThatWereProvided() {
        Seat first = seat(1L, "A", 1);
        Seat second = seat(2L, "A", 2);
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(storedHall()));
        when(seatRepository.findByIdInAndHallId(Set.of(1L, 2L), HALL_ID)).thenReturn(List.of(second, first));

        List<HallSeatResponse> response = service.updateSeats(admin, HALL_ID,
                updateRequest(List.of(1L, 2L, 2L), true, null));

        assertThat(first.isAccessible()).isTrue();
        assertThat(second.isAccessible()).isTrue();
        assertThat(first.isEnabled()).isTrue();
        assertThat(response).extracting(HallSeatResponse::getNumber).containsExactly(1, 2);
    }

    @Test
    void updateSeatsRejectsSeatsThatDoNotBelongToTheHall() {
        when(hallRepository.findByIdAndTheatreId(HALL_ID, THEATRE_ID)).thenReturn(Optional.of(storedHall()));
        when(seatRepository.findByIdInAndHallId(Set.of(1L, 99L), HALL_ID)).thenReturn(List.of(seat(1L, "A", 1)));

        assertThatThrownBy(() -> service.updateSeats(admin, HALL_ID, updateRequest(List.of(1L, 99L), null, false)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateSeatsRequiresAtLeastOneFlag() {
        assertThatThrownBy(() -> service.updateSeats(admin, HALL_ID, updateRequest(List.of(1L), null, null)))
                .isInstanceOf(BusinessRuleException.class);
    }
}
