package com.example.RestoSync.repository;

import com.example.RestoSync.model.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<TableEntity, Long> {

    Optional<TableEntity> findByTableNumberAndBranchCode(Integer tableNumber, String branchCode);

    List<TableEntity> findByBranchCodeOrderByTableNumberAsc(String branchCode);

    List<TableEntity> findByBranchCodeAndReservedFalseOrderByTableNumberAsc(String branchCode);
}
