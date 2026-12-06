package com.retailinventory.config;

import com.retailinventory.entity.Category;
import com.retailinventory.entity.Inventory;
import com.retailinventory.entity.Product;
import com.retailinventory.entity.Supplier;
import com.retailinventory.entity.Warehouse;
import com.retailinventory.repository.CategoryRepository;
import com.retailinventory.repository.InventoryRepository;
import com.retailinventory.repository.ProductRepository;
import com.retailinventory.repository.SupplierRepository;
import com.retailinventory.repository.WarehouseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public DataInitializer(CategoryRepository categoryRepository,
                           WarehouseRepository warehouseRepository,
                           SupplierRepository supplierRepository,
                           ProductRepository productRepository,
                           InventoryRepository inventoryRepository) {
        this.categoryRepository = categoryRepository;
        this.warehouseRepository = warehouseRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Categories (batch-load once instead of repeated findAll() calls)
        Map<String, Category> categoryByName = new HashMap<>();
        for (Category c : categoryRepository.findAll()) {
            if (c.getName() != null) {
                categoryByName.put(c.getName().toLowerCase(), c);
            }
        }
        Category electronics = getOrCreateCategory(categoryByName, "Electronics", "Electronic gadgets and accessories");
        Category furniture = getOrCreateCategory(categoryByName, "Furniture", "Home and office furniture");
        Category homeKitchen = getOrCreateCategory(categoryByName, "Home & Kitchen", "Everyday home essentials and kitchenware");

        // 2. Warehouses (batch-load once)
        Map<String, Warehouse> warehouseByCode = new HashMap<>();
        for (Warehouse w : warehouseRepository.findAll()) {
            if (w.getCode() != null) {
                warehouseByCode.put(w.getCode().toLowerCase(), w);
            }
        }
        Warehouse wh1 = getOrCreateWarehouse(warehouseByCode, "NY-CEN", "Central Distribution Center", "New York, NY", "Sarah Jenkins", 50000);
        Warehouse wh2 = getOrCreateWarehouse(warehouseByCode, "CA-WST", "West Coast Hub", "Los Angeles, CA", "Michael Chang", 35000);

        // 3. Suppliers
        if (supplierRepository.count() == 0) {
            Supplier sup1 = new Supplier();
            sup1.setName("TechTronics Global");
            sup1.setContactPerson("David Chen");
            sup1.setEmail("sales@techtronics.com");
            sup1.setPhone("1-800-555-0199");
            sup1.setLeadTime(14);
            sup1.setActive(true);
            supplierRepository.save(sup1);

            Supplier sup2 = new Supplier();
            sup2.setName("OfficeFurnish Inc.");
            sup2.setContactPerson("Maria Garcia");
            sup2.setEmail("orders@officefurnish.net");
            sup2.setPhone("1-888-555-0244");
            sup2.setLeadTime(30);
            sup2.setActive(true);
            supplierRepository.save(sup2);
        }

        // 4. Products & Inventory (batch-load existing products and stocked product IDs once)
        Map<String, Product> productBySku = new HashMap<>();
        for (Product p : productRepository.findAll()) {
            if (p.getSku() != null) {
                productBySku.put(p.getSku(), p);
            }
        }
        Set<Long> stockedProductIds = new HashSet<>(inventoryRepository.findAllProductIdsWithInventory());

        seedProductIfMissing(productBySku, stockedProductIds, "Wireless Noise-Cancelling Headphones", "AUDIO-HP-001",
                "High-quality wireless headphones with active noise cancellation.",
                new BigDecimal("199.99"), 10, electronics, wh1, 50, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&q=80");

        seedProductIfMissing(productBySku, stockedProductIds, "Ergonomic Office Chair", "FURN-CH-002",
                "Adjustable ergonomic mesh chair with lumbar support.",
                new BigDecimal("249.50"), 5, furniture, wh1, 25, "https://images.unsplash.com/photo-1505843490538-5133c6c7d0e1?w=800&q=80");

        seedProductIfMissing(productBySku, stockedProductIds, "Mechanical Keyboard (Blue Switches)", "TECH-KB-003",
                "Tactile mechanical keyboard featuring customizable RGB backlighting.",
                new BigDecimal("129.99"), 15, electronics, wh2, 40, "https://images.unsplash.com/photo-1595225476474-87563907a212?w=800&q=80");

        seedProductIfMissing(productBySku, stockedProductIds, "Stainless Steel Water Bottle 32oz", "HOME-WB-004",
                "Double-wall vacuum insulated water bottle keeps drinks cold.",
                new BigDecimal("24.99"), 20, homeKitchen, wh1, 150, "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=800&q=80");

        seedProductIfMissing(productBySku, stockedProductIds, "Ultra HD 4K Monitor 27\"", "TECH-MN-005",
                "Stunning 4K resolution monitor with IPS panel and 99% sRGB.",
                new BigDecimal("349.00"), 10, electronics, wh2, 30, "/images/4k_monitor.jpg");

        seedProductIfMissing(productBySku, stockedProductIds, "Smart Home Speaker", "TECH-SP-006",
                "Voice-controlled smart speaker with rich sound and built-in assistant.",
                new BigDecimal("89.99"), 20, electronics, wh1, 100, "/images/smart_speaker.jpg");

        seedProductIfMissing(productBySku, stockedProductIds, "Coffee Maker Machine", "HOME-CM-007",
                "Programmable drip coffee maker with 12-cup capacity and thermal carafe.",
                new BigDecimal("120.00"), 15, homeKitchen, wh2, 60, "/images/coffee_maker.jpg");

        seedProductIfMissing(productBySku, stockedProductIds, "Modern Minimalist Desk", "FURN-DK-008",
                "Sleek wooden desk with metal frame, perfect for home office.",
                new BigDecimal("180.00"), 10, furniture, wh1, 20, "https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=800&q=80");
    }

    private Category getOrCreateCategory(Map<String, Category> existing, String name, String description) {
        Category found = existing.get(name.toLowerCase());
        if (found != null) {
            return found;
        }
        Category cat = new Category();
        cat.setName(name);
        cat.setDescription(description);
        Category saved = categoryRepository.save(cat);
        existing.put(name.toLowerCase(), saved);
        return saved;
    }

    private Warehouse getOrCreateWarehouse(Map<String, Warehouse> existing, String code, String name,
                                           String location, String manager, int capacity) {
        Warehouse found = existing.get(code.toLowerCase());
        if (found != null) {
            return found;
        }
        Warehouse w = new Warehouse();
        w.setCode(code);
        w.setName(name);
        w.setLocation(location);
        w.setManager(manager);
        w.setCapacity(capacity);
        w.setActive(true);
        Warehouse saved = warehouseRepository.save(w);
        existing.put(code.toLowerCase(), saved);
        return saved;
    }

    private void seedProductIfMissing(Map<String, Product> existingProducts, Set<Long> stockedProductIds,
                                      String name, String sku, String desc, BigDecimal price,
                                      int reorderLevel, Category cat, Warehouse wh, int stock, String imageUrl) {
        Product existing = existingProducts.get(sku);
        Product savedProduct;
        if (existing == null) {
            Product product = new Product();
            product.setName(name);
            product.setSku(sku);
            product.setDescription(desc);
            product.setPrice(price);
            product.setReorderLevel(reorderLevel);
            product.setImageUrl(imageUrl);
            product.setActive(true);
            product.setCategory(cat);
            savedProduct = productRepository.save(product);
            existingProducts.put(sku, savedProduct);
        } else {
            savedProduct = existing;
        }

        if (!stockedProductIds.contains(savedProduct.getId())) {
            Inventory inv = new Inventory();
            inv.setProduct(savedProduct);
            inv.setWarehouse(wh);
            inv.setAvailableStock(stock);
            inventoryRepository.save(inv);
            stockedProductIds.add(savedProduct.getId());
        }
    }
}
