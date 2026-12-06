package com.retailinventory.dto.report;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DashboardReportResponse {
    private long totalProducts;
    private long totalWarehouses;
    private long lowStockItems;
    private long outOfStockItems;
    private long pendingOrders;
    private long pendingTransfers;
    private BigDecimal totalRevenue;
    private long totalInventoryUnits;
    private long totalPurchaseOrders;
    private List<CategoryStockSummary> categoryInventory = Collections.emptyList();

    public DashboardReportResponse(long totalProducts, long totalWarehouses, long lowStockItems,
                                   long outOfStockItems, long pendingOrders, long pendingTransfers,
                                   BigDecimal totalRevenue) {
        this(totalProducts, totalWarehouses, lowStockItems, outOfStockItems,
             pendingOrders, pendingTransfers, totalRevenue, 0L, 0L, Collections.emptyList());
    }

    public DashboardReportResponse(long totalProducts, long totalWarehouses, long lowStockItems,
                                   long outOfStockItems, long pendingOrders, long pendingTransfers,
                                   BigDecimal totalRevenue, long totalInventoryUnits, long totalPurchaseOrders,
                                   List<CategoryStockSummary> categoryInventory) {
        this.totalProducts = totalProducts;
        this.totalWarehouses = totalWarehouses;
        this.lowStockItems = lowStockItems;
        this.outOfStockItems = outOfStockItems;
        this.pendingOrders = pendingOrders;
        this.pendingTransfers = pendingTransfers;
        this.totalRevenue = totalRevenue;
        this.totalInventoryUnits = totalInventoryUnits;
        this.totalPurchaseOrders = totalPurchaseOrders;
        this.categoryInventory = categoryInventory != null ? categoryInventory : Collections.emptyList();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class CategoryStockSummary {
        private String name;
        private long value;

        public CategoryStockSummary(String name, long value) {
            this.name = name;
            this.value = value;
        }
    }
}
