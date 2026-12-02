package com.example.restaurantreservation.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_active_table_slot", columnNames = {"table_id", "reservation_date", "start_time", "status"})
})
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private Integer guestCount;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 30)
    private String customerPhone;

    @Column(length = 255)
    private String customerEmail;

    @Column(length = 1000)
    private String specialRequest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    protected Reservation() {}

    public Reservation(RestaurantTable table, LocalDate reservationDate, LocalTime startTime,
                        Integer guestCount, String customerName, String customerPhone,
                        String customerEmail, String specialRequest) {
        this.table = table;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.guestCount = guestCount;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerEmail = customerEmail;
        this.specialRequest = specialRequest;
        this.status = ReservationStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public RestaurantTable getTable() { return table; }
    public LocalDate getReservationDate() { return reservationDate; }
    public LocalTime getStartTime() { return startTime; }
    public Integer getGuestCount() { return guestCount; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public String getCustomerEmail() { return customerEmail; }
    public String getSpecialRequest() { return specialRequest; }
    public ReservationStatus getStatus() { return status; }
    public void cancel() { this.status = ReservationStatus.CANCELLED; }
}
