package com.example.restaurantreservation.controller;

import com.example.restaurantreservation.dto.*;
import com.example.restaurantreservation.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {
    private final TableService tableService;
    public TableController(TableService tableService) { this.tableService = tableService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse create(@Valid @RequestBody CreateTableRequest request) { return tableService.create(request); }

    @GetMapping
    public List<TableResponse> findAll() { return tableService.findAll(); }
}
