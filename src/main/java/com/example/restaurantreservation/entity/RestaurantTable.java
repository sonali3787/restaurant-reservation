package com.example.restaurantreservation.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "restaurant_tables", uniqueConstraints = {
        @UniqueConstraint(name = "uk_table_number", columnNames = "table_number")
})
public class RestaurantTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_number", nullable = false, unique = true)
    private Integer tableNumber;

    @Column(nullable = false)
    private Integer seatingCapacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Location location;

    protected RestaurantTable() {}

    public RestaurantTable(Integer tableNumber, Integer seatingCapacity, Location location) {
        this.tableNumber = tableNumber;
        this.seatingCapacity = seatingCapacity;
        this.location = location;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getId() { return id; }
    public Integer getTableNumber() { return tableNumber; }
    public Integer getSeatingCapacity() { return seatingCapacity; }
    public Location getLocation() { return location; }
}
