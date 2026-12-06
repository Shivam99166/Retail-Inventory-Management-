package com.retailinventory.service;

import com.retailinventory.dto.report.DashboardReportResponse;
import com.retailinventory.entity.enums.StockTransferStatus;
import com.retailinventory.repository.InventoryRepository;
import com.retailinventory.repository.OrderRepository;
import com.retailinventory.repository.ProductRepository;
import com.retailinventory.repository.PurchaseOrderRepository;
import com.retailinventory.repository.StockTransactionRepository;
import com.retailinventory.repository.StockTransferRepository;
import com.retailinventory.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private StockTransactionRepository transactionRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private WarehouseRepository warehouseRepository;
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private StockTransferRepository transferRepository;
    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(
                transactionRepository,
                productRepository,
                warehouseRepository,
                inventoryRepository,
                orderRepository,
                transferRepository,
                purchaseOrderRepository
        );
    }

    @Test
    void getDashboardSummaryUsesAggregateQueriesWithoutFullTableScans() {
        when(productRepository.count()).thenReturn(8L);
        when(warehouseRepository.count()).thenReturn(2L);
        when(purchaseOrderRepository.count()).thenReturn(5L);
        when(transferRepository.countByStatus(StockTransferStatus.REQUESTED)).thenReturn(1L);
        when(inventoryRepository.getInventorySummaryMetrics()).thenReturn(new Object[]{2L, 1L, 475L});
        when(orderRepository.getOrderSummaryMetrics()).thenReturn(new Object[]{3L, new BigDecimal("1249.50")});
        when(inventoryRepository.getStockByCategory()).thenReturn(Arrays.asList(
                new Object[]{"Electronics", 220L},
                new Object[]{"Home & Kitchen", 210L},
                new Object[]{"Furniture", 45L}
        ));

        DashboardReportResponse summary = reportService.getDashboardSummary();

        assertEquals(8L, summary.getTotalProducts());
        assertEquals(2L, summary.getTotalWarehouses());
        assertEquals(5L, summary.getTotalPurchaseOrders());
        assertEquals(1L, summary.getPendingTransfers());
        assertEquals(2L, summary.getLowStockItems());
        assertEquals(1L, summary.getOutOfStockItems());
        assertEquals(475L, summary.getTotalInventoryUnits());
        assertEquals(3L, summary.getPendingOrders());
        assertEquals(new BigDecimal("1249.50"), summary.getTotalRevenue());
        assertEquals(3, summary.getCategoryInventory().size());
        assertEquals("Electronics", summary.getCategoryInventory().get(0).getName());

        verify(inventoryRepository, never()).findAll();
        verify(orderRepository, never()).findAll();
        verify(transferRepository, never()).findAll();
    }
}
