package com.retailinventory.repository;

import com.retailinventory.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.customer c LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE c.email = :email ORDER BY o.orderDate DESC")
    List<Order> findByCustomerEmailWithDetails(@Param("email") String email);

    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.customer LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product ORDER BY o.orderDate DESC")
    List<Order> findAllWithDetails();

    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.customer LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT COUNT(CASE WHEN o.status = com.retailinventory.entity.enums.OrderStatus.PENDING THEN 1 END), " +
           "COALESCE(SUM(CASE WHEN o.status NOT IN (com.retailinventory.entity.enums.OrderStatus.PENDING, com.retailinventory.entity.enums.OrderStatus.CANCELLED) THEN o.totalAmount ELSE 0 END), 0) " +
           "FROM Order o")
    Object[] getOrderSummaryMetrics();
}
