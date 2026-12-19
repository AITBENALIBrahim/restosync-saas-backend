package com.example.RestoSync.repository;

import com.example.RestoSync.dto.TopProductDTO;
import com.example.RestoSync.model.PosOrder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PosOrderRepository extends JpaRepository<PosOrder, Long> {
    @Query("SELECT new com.example.RestoSync.dto.TopProductDTO(" +
            "i.productName, SUM(i.quantity), SUM(i.quantity * i.price)) " +
            "FROM PosOrder o JOIN o.items i " +
            "WHERE o.branchCode = :branchCode AND o.status = 'PAID' " +
            "GROUP BY i.productName " +
            "ORDER BY SUM(i.quantity) DESC")
    List<TopProductDTO> findTopSellingProductsByBranch(
            @Param("branchCode") String branchCode,
            Pageable pageable);

    List<PosOrder> findByBranchCodeOrderByCreatedAtDesc(String branchCode);

    List<PosOrder> findByBranchCodeAndStatusIn(String branchCode, List<String> statuses);
}
