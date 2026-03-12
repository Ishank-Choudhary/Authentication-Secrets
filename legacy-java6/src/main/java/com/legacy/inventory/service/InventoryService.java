package com.legacy.inventory.service;

import com.legacy.inventory.model.InventoryItem;
import com.legacy.inventory.model.Product;
import com.legacy.inventory.repository.InventoryRepository;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProductService productService;

    public InventoryService(InventoryRepository inventoryRepository, ProductService productService) {
        this.inventoryRepository = inventoryRepository;
        this.productService = productService;
    }

    public InventoryItem initializeInventory(String productId, int quantityOnHand, int reorderLevel, int reorderQuantity, String locationCode) {
        Product product = productService.getProductById(productId);
        if (!product.isActive()) {
            throw new IllegalArgumentException("Cannot create inventory for inactive product: " + productId);
        }
        if (quantityOnHand < 0 || reorderLevel < 0 || reorderQuantity <= 0) {
            throw new IllegalArgumentException("Invalid inventory values");
        }

        InventoryItem existing = inventoryRepository.findByProductId(productId);
        if (existing != null) {
            throw new IllegalArgumentException("Inventory item already exists for product: " + productId);
        }

        InventoryItem item = new InventoryItem(productId, quantityOnHand, reorderLevel, reorderQuantity, locationCode);
        inventoryRepository.save(item);
        return item;
    }

    public InventoryItem getInventoryByProductId(String productId) {
        InventoryItem item = inventoryRepository.findByProductId(productId);
        if (item == null) {
            throw new IllegalArgumentException("Inventory not found for product: " + productId);
        }
        return item;
    }

    public List<InventoryItem> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public List<InventoryItem> getLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }

    public InventoryItem restock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive");
        }
        InventoryItem item = getInventoryByProductId(productId);
        item.increaseStock(quantity);
        inventoryRepository.save(item);
        return item;
    }

    public InventoryItem consumeStock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        InventoryItem item = getInventoryByProductId(productId);
        boolean success = item.decreaseStock(quantity);
        if (!success) {
            throw new IllegalStateException("Insufficient stock for product " + productId + ". Requested=" + quantity + ", available=" + item.getQuantityOnHand());
        }
        inventoryRepository.save(item);
        return item;
    }

    public boolean hasSufficientStock(String productId, int requiredQuantity) {
        if (requiredQuantity <= 0) {
            return false;
        }
        InventoryItem item = inventoryRepository.findByProductId(productId);
        return item != null && item.getQuantityOnHand() >= requiredQuantity;
    }

    public boolean removeInventory(String productId) {
        return inventoryRepository.deleteByProductId(productId);
    }

    public int countItems() {
        return inventoryRepository.count();
    }

    public List<String> validateStockForOrder(List<String> productIds, List<Integer> quantities) {
        List<String> errors = new ArrayList<String>();
        if (productIds == null || quantities == null || productIds.size() != quantities.size()) {
            errors.add("Order validation lists are invalid.");
            return errors;
        }

        for (int i = 0; i < productIds.size(); i++) {
            String productId = productIds.get(i);
            Integer qtyObj = quantities.get(i);
            int qty = qtyObj == null ? 0 : qtyObj.intValue();

            InventoryItem item = inventoryRepository.findByProductId(productId);
            if (item == null) {
                errors.add("No inventory record found for product " + productId);
            } else if (qty <= 0) {
                errors.add("Invalid quantity for product " + productId);
            } else if (item.getQuantityOnHand() < qty) {
                errors.add("Insufficient stock for product " + productId + " (available=" + item.getQuantityOnHand() + ", required=" + qty + ")");
            }
        }

        return errors;
    }
}
