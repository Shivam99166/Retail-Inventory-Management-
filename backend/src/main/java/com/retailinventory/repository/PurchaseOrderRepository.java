package com.retailinventory.repository;

import com.retailinventory.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @Query("SELECT DISTINCT po FROM PurchaseOrder po JOIN FETCH po.supplier JOIN FETCH po.destinationWarehouse LEFT JOIN FETCH po.items i LEFT JOIN FETCH i.product ORDER BY po.orderDate DESC")
    List<PurchaseOrder> findAllWithDetails();

    @Query("SELECT DISTINCT po FROM PurchaseOrder po JOIN FETCH po.supplier JOIN FETCH po.destinationWarehouse LEFT JOIN FETCH po.items i LEFT JOIN FETCH i.product WHERE po.id = :id")
    Optional<PurchaseOrder> findByIdWithDetails(@Param("id") Long id);
}
