package com.legacy.inventory.repository;

import com.legacy.inventory.model.InventoryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class InventoryRepository {
    private List<InventoryItem> inventoryItems;

    public InventoryRepository() {
        this.inventoryItems = new ArrayList<InventoryItem>();
    }

    public void save(InventoryItem item) {
        if (item == null || item.getProductId() == null) {
            return;
        }
        InventoryItem existing = findByProductId(item.getProductId());
        if (existing == null) {
            inventoryItems.add(item);
        } else {
            existing.setQuantityOnHand(item.getQuantityOnHand());
            existing.setReorderLevel(item.getReorderLevel());
            existing.setReorderQuantity(item.getReorderQuantity());
            existing.setLocationCode(item.getLocationCode());
        }
    }

    public InventoryItem findByProductId(String productId) {
        if (productId == null) {
            return null;
        }
        for (int i = 0; i < inventoryItems.size(); i++) {
            InventoryItem item = inventoryItems.get(i);
            if (productId.equals(item.getProductId())) {
                return item;
            }
        }
        return null;
    }

    public List<InventoryItem> findAll() {
        List<InventoryItem> copy = new ArrayList<InventoryItem>(inventoryItems);
        Collections.sort(copy, new Comparator<InventoryItem>() {
            public int compare(InventoryItem a, InventoryItem b) {
                if (a.getProductId() == null && b.getProductId() == null) {
                    return 0;
                }
                if (a.getProductId() == null) {
                    return -1;
                }
                if (b.getProductId() == null) {
                    return 1;
                }
                return a.getProductId().compareToIgnoreCase(b.getProductId());
            }
        });
        return copy;
    }

    public List<InventoryItem> findLowStockItems() {
        List<InventoryItem> lowStock = new ArrayList<InventoryItem>();
        for (int i = 0; i < inventoryItems.size(); i++) {
            InventoryItem item = inventoryItems.get(i);
            if (item.needsReorder()) {
                lowStock.add(item);
            }
        }
        return lowStock;
    }

    public boolean deleteByProductId(String productId) {
        if (productId == null) {
            return false;
        }
        for (int i = 0; i < inventoryItems.size(); i++) {
            if (productId.equals(inventoryItems.get(i).getProductId())) {
                inventoryItems.remove(i);
                return true;
            }
        }
        return false;
    }

    public int count() {
        return inventoryItems.size();
    }
}
