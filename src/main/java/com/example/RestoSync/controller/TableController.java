package com.example.RestoSync.controller;

import com.example.RestoSync.model.TableEntity;
import com.example.RestoSync.service.TableService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {
    private final TableService tableService;

    public TableController(TableService tablesService) {
        this.tableService = tablesService;
    }

    @GetMapping
    public ResponseEntity<List<TableEntity>> getAllTables() {
        return ResponseEntity.ok(tableService.getAllBranchTables());
    }

    @GetMapping("/available")
    public ResponseEntity<List<TableEntity>> getAvailableTables() {
        return ResponseEntity.ok(tableService.getAvailableTables());
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<TableEntity> addTable(
            @RequestParam Integer tableNumber,
            @RequestParam(defaultValue = "4") int capacity) {
        return ResponseEntity.ok(tableService.createTable(tableNumber, capacity));
    }

    @PostMapping("/{tableNumber}/reserve")
    public ResponseEntity<TableEntity> reserveTable(@PathVariable Integer tableNumber) {
        return ResponseEntity.ok(tableService.reserveTable(tableNumber));
    }

    @PostMapping("/{tableNumber}/release")
    public ResponseEntity<TableEntity> releaseTable(@PathVariable Integer tableNumber) {
        return ResponseEntity.ok(tableService.releaseTable(tableNumber));
    }
}
