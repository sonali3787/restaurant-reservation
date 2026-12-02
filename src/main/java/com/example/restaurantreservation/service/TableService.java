package com.example.restaurantreservation.service;

import com.example.restaurantreservation.dto.CreateTableRequest;
import com.example.restaurantreservation.dto.TableResponse;
import com.example.restaurantreservation.entity.RestaurantTable;
import com.example.restaurantreservation.exception.ConflictException;
import com.example.restaurantreservation.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class TableService {
    private final RestaurantTableRepository tableRepository;

    public TableService(RestaurantTableRepository tableRepository) { this.tableRepository = tableRepository; }

    public TableResponse create(CreateTableRequest request) {
        if (tableRepository.existsByTableNumber(request.tableNumber())) {
            throw new ConflictException("Table number already exists: " + request.tableNumber());
        }
        RestaurantTable table = tableRepository.save(new RestaurantTable(
                request.tableNumber(), request.seatingCapacity(), request.location()));
        return toResponse(table);
    }

    @Transactional(readOnly = true)
    public List<TableResponse> findAll() {
        return tableRepository.findAllByOrderBySeatingCapacityAscTableNumberAsc().stream()
                .map(this::toResponse).toList();
    }

    public TableResponse toResponse(RestaurantTable table) {
        return new TableResponse(table.getId(), table.getTableNumber(), table.getSeatingCapacity(), table.getLocation());
    }
}
