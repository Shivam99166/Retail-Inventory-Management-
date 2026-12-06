package com.retailinventory.repository;

import com.retailinventory.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    @Query("SELECT st FROM StockTransaction st JOIN FETCH st.product JOIN FETCH st.warehouse ORDER BY st.transactionDate DESC")
    List<StockTransaction> findAllWithDetails();
}
