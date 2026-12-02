package com.example.restaurantreservation.service;

import com.example.restaurantreservation.config.ReservationProperties;
import com.example.restaurantreservation.dto.CreateReservationRequest;
import com.example.restaurantreservation.dto.ReservationResponse;
import com.example.restaurantreservation.entity.Location;
import com.example.restaurantreservation.entity.RestaurantTable;
import com.example.restaurantreservation.exception.BadRequestException;
import com.example.restaurantreservation.exception.ConflictException;
import com.example.restaurantreservation.repository.ReservationRepository;
import com.example.restaurantreservation.repository.RestaurantTableRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock ReservationRepository reservationRepository;
    @Mock RestaurantTableRepository tableRepository;
    private ReservationService service;
    private RestaurantTable table2;
    private RestaurantTable table4;

    @BeforeEach
    void setUp() {
        ReservationProperties properties = new ReservationProperties();
        properties.setSlots(List.of(
                LocalTime.of(19, 0),
                LocalTime.of(20, 0)
        ));
        properties.setCancellationMinutesBeforeSlot(120);

        service = new ReservationService(
                reservationRepository,
                tableRepository,
                properties);

        table2 = new RestaurantTable(1, 2, Location.INDOOR);
        table2.setId(1L);

        table4 = new RestaurantTable(2, 4, Location.OUTDOOR);
        table4.setId(2L);
    }
    @Test
    void smartAssignmentShouldChooseSmallestSuitableTable() {
        LocalDate date = LocalDate.now().plusDays(1);
        when(tableRepository.findAllByOrderBySeatingCapacityAscTableNumberAsc()).thenReturn(List.of(table2, table4));
        when(reservationRepository.existsByTableIdAndReservationDateAndStartTimeAndStatus(any(), any(), any(), any())).thenReturn(false);
        when(reservationRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CreateReservationRequest request = new CreateReservationRequest(null, date, LocalTime.of(19, 0), 2,
                "Sonali", "9999999999", null, "Window seat");
        ReservationResponse response = service.book(request);
        assertEquals(1, response.tableNumber());
        assertEquals(2, response.tableCapacity());
    }

    @Test
    void shouldRejectGuestCountAboveExplicitTableCapacity() {
        LocalDate date = LocalDate.now().plusDays(1);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table2));
        CreateReservationRequest request = new CreateReservationRequest(1L, date, LocalTime.of(19, 0), 4,
                "Sonali", "9999999999", null, null);
        assertThrows(BadRequestException.class, () -> service.book(request));
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void shouldRejectDoubleBooking() {
        LocalDate date = LocalDate.now().plusDays(1);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table2));
        when(reservationRepository.existsByTableIdAndReservationDateAndStartTimeAndStatus(
                eq(1L), eq(date), eq(LocalTime.of(19, 0)), any())).thenReturn(true);
        CreateReservationRequest request = new CreateReservationRequest(1L, date, LocalTime.of(19, 0), 2,
                "Sonali", "9999999999", null, null);
        assertThrows(ConflictException.class, () -> service.book(request));
    }
}
