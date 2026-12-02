package com.example.restaurantreservation.repository;

import com.example.restaurantreservation.entity.Reservation;
import com.example.restaurantreservation.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByTableIdAndReservationDateAndStartTimeAndStatus(Long tableId, LocalDate reservationDate,
                                                                    LocalTime startTime, ReservationStatus status);
    List<Reservation> findByReservationDateAndStartTimeAndStatus(LocalDate reservationDate, LocalTime startTime,
                                                                  ReservationStatus status);
}
