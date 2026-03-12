package com.legacy.inventory.model;

import java.util.Date;

/**
 * Represents a product in the inventory catalog.
 */
public class Product {
    private String id;
    private String sku;
    private String name;
    private String description;
    private String category;
    private double unitPrice;
    private boolean active;
    private Date createdDate;
    private Date updatedDate;

    public Product() {
        this.active = true;
        this.createdDate = new Date();
        this.updatedDate = new Date();
    }

    public Product(String id, String sku, String name, String description, String category, double unitPrice) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.category = category;
        this.unitPrice = unitPrice;
        this.active = true;
        this.createdDate = new Date();
        this.updatedDate = new Date();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        touch();
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
        touch();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        touch();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        touch();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
        touch();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        touch();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        touch();
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    public void touch() {
        this.updatedDate = new Date();
    }

    public String toShortString() {
        return "[" + id + "] " + sku + " - " + name + " ($" + unitPrice + ")";
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Product{");
        sb.append("id='\"").append(id).append("\'");
        sb.append(", sku='\"").append(sku).append("\'");
        sb.append(", name='\"").append(name).append("\'");
        sb.append(", description='\"").append(description).append("\'");
        sb.append(", category='\"").append(category).append("\'");
        sb.append(", unitPrice=").append(unitPrice);
        sb.append(", active=").append(active);
        sb.append(", createdDate=").append(createdDate);
        sb.append(", updatedDate=").append(updatedDate);
        sb.append('}');
        return sb.toString();
    }
}
