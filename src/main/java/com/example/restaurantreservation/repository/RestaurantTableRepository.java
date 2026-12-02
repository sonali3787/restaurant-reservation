package com.example.restaurantreservation.repository;

import com.example.restaurantreservation.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    boolean existsByTableNumber(Integer tableNumber);
    List<RestaurantTable> findAllByOrderBySeatingCapacityAscTableNumberAsc();
}
