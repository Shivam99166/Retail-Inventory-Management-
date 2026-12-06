package com.retailinventory.service;

import com.retailinventory.dto.report.DashboardReportResponse;
import com.retailinventory.dto.report.TransactionLogResponse;
import com.retailinventory.entity.StockTransaction;
import com.retailinventory.entity.enums.StockTransferStatus;
import com.retailinventory.repository.InventoryRepository;
import com.retailinventory.repository.OrderRepository;
import com.retailinventory.repository.ProductRepository;
import com.retailinventory.repository.PurchaseOrderRepository;
import com.retailinventory.repository.StockTransactionRepository;
import com.retailinventory.repository.StockTransferRepository;
import com.retailinventory.repository.WarehouseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final StockTransactionRepository transactionRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderRepository orderRepository;
    private final StockTransferRepository transferRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public ReportService(StockTransactionRepository transactionRepository,
                         ProductRepository productRepository,
                         WarehouseRepository warehouseRepository,
                         InventoryRepository inventoryRepository,
                         OrderRepository orderRepository,
                         StockTransferRepository transferRepository,
                         PurchaseOrderRepository purchaseOrderRepository) {
        this.transactionRepository = transactionRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.orderRepository = orderRepository;
        this.transferRepository = transferRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Transactional(readOnly = true)
    public DashboardReportResponse getDashboardSummary() {
        long startNanos = System.nanoTime();

        long totalProducts = productRepository.count();
        long totalWarehouses = warehouseRepository.count();
        long totalPurchaseOrders = purchaseOrderRepository.count();
        long pendingTransfers = transferRepository.countByStatus(StockTransferStatus.REQUESTED);

        Object[] invRow = unwrapSingleRow(inventoryRepository.getInventorySummaryMetrics());
        long lowStock = invRow != null && invRow[0] != null ? ((Number) invRow[0]).longValue() : 0L;
        long outOfStock = invRow != null && invRow[1] != null ? ((Number) invRow[1]).longValue() : 0L;
        long totalInventoryUnits = invRow != null && invRow[2] != null ? ((Number) invRow[2]).longValue() : 0L;

        Object[] orderRow = unwrapSingleRow(orderRepository.getOrderSummaryMetrics());
        long pendingOrders = orderRow != null && orderRow[0] != null ? ((Number) orderRow[0]).longValue() : 0L;
        BigDecimal totalRevenue = orderRow != null && orderRow[1] != null
                ? (orderRow[1] instanceof BigDecimal bd ? bd : new BigDecimal(orderRow[1].toString()))
                : BigDecimal.ZERO;

        List<DashboardReportResponse.CategoryStockSummary> categoryInventory = inventoryRepository.getStockByCategory()
                .stream()
                .map(row -> new DashboardReportResponse.CategoryStockSummary(
                        row[0] != null ? row[0].toString() : "Uncategorised",
                        row[1] != null ? ((Number) row[1]).longValue() : 0L
                ))
                .collect(Collectors.toList());

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
        log.info("Dashboard summary computed in {} ms", elapsedMs);

        return new DashboardReportResponse(
                totalProducts,
                totalWarehouses,
                lowStock,
                outOfStock,
                pendingOrders,
                pendingTransfers,
                totalRevenue,
                totalInventoryUnits,
                totalPurchaseOrders,
                categoryInventory
        );
    }

    @Transactional(readOnly = true)
    public List<TransactionLogResponse> getAllTransactions() {
        return transactionRepository.findAllWithDetails().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Object[] unwrapSingleRow(Object[] raw) {
        if (raw == null) {
            return null;
        }
        if (raw.length == 1 && raw[0] instanceof Object[] nested) {
            return nested;
        }
        return raw;
    }

    private TransactionLogResponse mapToResponse(StockTransaction tx) {
        return new TransactionLogResponse(
                tx.getId(),
                tx.getProduct().getId(),
                tx.getProduct().getName(),
                tx.getProduct().getSku(),
                tx.getWarehouse().getId(),
                tx.getWarehouse().getName(),
                tx.getQuantity(),
                tx.getType().name(),
                tx.getReference(),
                tx.getTransactionDate()
        );
    }
}
