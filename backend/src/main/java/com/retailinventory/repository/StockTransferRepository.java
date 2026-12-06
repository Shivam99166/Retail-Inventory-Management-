package com.retailinventory.repository;

import com.retailinventory.entity.StockTransfer;
import com.retailinventory.entity.enums.StockTransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {
    long countByStatus(StockTransferStatus status);

    @Query("SELECT DISTINCT st FROM StockTransfer st JOIN FETCH st.sourceWarehouse JOIN FETCH st.destinationWarehouse LEFT JOIN FETCH st.items i LEFT JOIN FETCH i.product ORDER BY st.requestDate DESC")
    List<StockTransfer> findAllWithDetails();
}
