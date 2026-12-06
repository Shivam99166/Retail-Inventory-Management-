package com.retailinventory.repository;

import com.retailinventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @Query("SELECT i FROM Inventory i JOIN FETCH i.product p LEFT JOIN FETCH p.category JOIN FETCH i.warehouse")
    List<Inventory> findAllWithDetails();

    @Query("SELECT i FROM Inventory i JOIN FETCH i.product p LEFT JOIN FETCH p.category JOIN FETCH i.warehouse WHERE i.availableStock > 0 AND i.availableStock <= p.reorderLevel")
    List<Inventory> findLowStockWithDetails();

    @Query("SELECT i FROM Inventory i JOIN FETCH i.product p LEFT JOIN FETCH p.category JOIN FETCH i.warehouse WHERE i.availableStock <= 0")
    List<Inventory> findOutOfStockWithDetails();

    @Query("SELECT COALESCE(SUM(i.availableStock), 0) FROM Inventory i WHERE i.product.id = :productId")
    Integer sumAvailableStockByProductId(@Param("productId") Long productId);

    @Query("SELECT i FROM Inventory i JOIN FETCH i.warehouse WHERE i.product.id = :productId AND i.availableStock > 0 ORDER BY i.id ASC")
    List<Inventory> findAvailableByProductIdWithWarehouse(@Param("productId") Long productId);

    @Query("SELECT i FROM Inventory i JOIN FETCH i.warehouse WHERE i.product.id = :productId ORDER BY i.id ASC")
    List<Inventory> findByProductIdWithWarehouse(@Param("productId") Long productId);

    @Query("SELECT COUNT(CASE WHEN i.availableStock > 0 AND i.availableStock <= i.product.reorderLevel THEN 1 END), " +
           "COUNT(CASE WHEN i.availableStock <= 0 THEN 1 END), " +
           "COALESCE(SUM(i.availableStock), 0) FROM Inventory i")
    Object[] getInventorySummaryMetrics();

    @Query("SELECT COALESCE(c.name, 'Uncategorised'), COALESCE(SUM(i.availableStock), 0) " +
           "FROM Inventory i JOIN i.product p LEFT JOIN p.category c " +
           "GROUP BY c.name ORDER BY COALESCE(SUM(i.availableStock), 0) DESC")
    List<Object[]> getStockByCategory();

    @Query("SELECT i.product.id FROM Inventory i")
    List<Long> findAllProductIdsWithInventory();
}
