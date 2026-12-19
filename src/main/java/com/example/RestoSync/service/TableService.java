package com.example.RestoSync.service;

import com.example.RestoSync.model.TableEntity;
import com.example.RestoSync.multitenancy.TenantContext;
import com.example.RestoSync.repository.TableRepository;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TableService {
    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    public List<TableEntity> getAllBranchTables() {
        String currentBranch = TenantContext.getCurrentBranch();
        return tableRepository.findByBranchCodeOrderByTableNumberAsc(currentBranch);
    }

    public List<TableEntity> getAvailableTables() {
        String currentBranch = TenantContext.getCurrentBranch();
        return tableRepository.findByBranchCodeAndReservedFalseOrderByTableNumberAsc(currentBranch);
    }

    @Transactional
    public TableEntity createTable(Integer tableNumber, int capacity) {
        String currentBranch = TenantContext.getCurrentBranch();
        if (tableRepository.findByTableNumberAndBranchCode(tableNumber, currentBranch).isPresent()) {
            throw new IllegalArgumentException("Table " + tableNumber + " already exists in branch " + currentBranch);
        }

        TableEntity table = new TableEntity();
        table.setTableNumber(tableNumber);
        table.setCapacity(capacity > 0 ? capacity : 4);
        table.setReserved(false);
        table.setBranchCode(currentBranch);

        return tableRepository.save(table);
    }

    @Transactional
    @Bulkhead(name = "tableReservationBulkhead", fallbackMethod = "reservationFallback")
    public TableEntity reserveTable(Integer tableNumber) {
        String currentBranch = TenantContext.getCurrentBranch();
        try {
            TableEntity table = tableRepository.findByTableNumberAndBranchCode(tableNumber, currentBranch)
                    .orElseGet(() -> {
                        TableEntity newTable = new TableEntity();
                        newTable.setTableNumber(tableNumber);
                        newTable.setCapacity(4);
                        newTable.setReserved(false);
                        newTable.setBranchCode(currentBranch);
                        return tableRepository.save(newTable);
                    });

            if (table.isReserved()) {
                throw new IllegalStateException("⚠Sorry! Table number " + tableNumber + " is currently reserved.");
            }

            table.setReserved(true);
            TableEntity savedTable = tableRepository.saveAndFlush(table);

            System.out.println("[Tables - " + currentBranch + "] Table #" + tableNumber + " has been reserved.");
            return savedTable;

        } catch (ObjectOptimisticLockingFailureException e) {
            throw new IllegalStateException("Table number " + tableNumber + " was just reserved by another server at the same moment!");
        }
    }

    @Transactional
    public TableEntity releaseTable(Integer tableNumber) {
        String currentBranch = TenantContext.getCurrentBranch();
        TableEntity table = tableRepository.findByTableNumberAndBranchCode(tableNumber, currentBranch)
                .orElseThrow(() -> new RuntimeException("Table number " + tableNumber + " does not exist in this branch!"));

        table.setReserved(false);
        TableEntity freedTable = tableRepository.save(table);

        System.out.println("[Tables - " + currentBranch + "] Table #" + tableNumber + " has been released and is now available.");
        return freedTable;
    }

    // Resilience4j fallback function for high-load scenarios involving reservations
    public TableEntity reservationFallback(Integer tableNumber, Throwable t) {
        if (t instanceof IllegalStateException) {
            throw (IllegalStateException) t;
        }
        throw new RuntimeException("The server is currently overwhelmed with reservation requests; please try again in a few seconds for table: " + tableNumber);
    }
}
