package com.legacy.inventory.model;

import java.util.Date;

/**
 * Captures inventory details for a product.
 */
public class InventoryItem {
    private String productId;
    private int quantityOnHand;
    private int reorderLevel;
    private int reorderQuantity;
    private String locationCode;
    private Date lastStockUpdate;

    public InventoryItem() {
        this.lastStockUpdate = new Date();
    }

    public InventoryItem(String productId, int quantityOnHand, int reorderLevel, int reorderQuantity, String locationCode) {
        this.productId = productId;
        this.quantityOnHand = quantityOnHand;
        this.reorderLevel = reorderLevel;
        this.reorderQuantity = reorderQuantity;
        this.locationCode = locationCode;
        this.lastStockUpdate = new Date();
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
        touch();
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
        touch();
    }

    public int getReorderQuantity() {
        return reorderQuantity;
    }

    public void setReorderQuantity(int reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
        touch();
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
        touch();
    }

    public Date getLastStockUpdate() {
        return lastStockUpdate;
    }

    public void setLastStockUpdate(Date lastStockUpdate) {
        this.lastStockUpdate = lastStockUpdate;
    }

    public boolean needsReorder() {
        return quantityOnHand <= reorderLevel;
    }

    public void increaseStock(int quantity) {
        if (quantity > 0) {
            this.quantityOnHand += quantity;
            touch();
        }
    }

    public boolean decreaseStock(int quantity) {
        if (quantity <= 0) {
            return false;
        }
        if (quantity > this.quantityOnHand) {
            return false;
        }
        this.quantityOnHand -= quantity;
        touch();
        return true;
    }

    private void touch() {
        this.lastStockUpdate = new Date();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("InventoryItem{");
        sb.append("productId='").append(productId).append("', ");
        sb.append("quantityOnHand=").append(quantityOnHand).append(", ");
        sb.append("reorderLevel=").append(reorderLevel).append(", ");
        sb.append("reorderQuantity=").append(reorderQuantity).append(", ");
        sb.append("locationCode='").append(locationCode).append("', ");
        sb.append("lastStockUpdate=").append(lastStockUpdate);
        sb.append("}");
        return sb.toString();
    }
}
