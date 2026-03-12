package com.legacy.inventory.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Order {
    private String id;
    private String customerName;
    private Date orderDate;
    private OrderStatus status;
    private List<OrderItem> items;
    private String notes;

    public Order() {
        this.orderDate = new Date();
        this.status = OrderStatus.NEW;
        this.items = new ArrayList<OrderItem>();
    }

    public Order(String id, String customerName, Date orderDate, String notes) {
        this.id = id;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.status = OrderStatus.NEW;
        this.items = new ArrayList<OrderItem>();
        this.notes = notes;
    }

    public void addItem(OrderItem item) {
        if (item != null) {
            this.items.add(item);
        }
    }

    public void removeItemByProductId(String productId) {
        if (productId == null) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            if (productId.equals(item.getProductId())) {
                items.remove(i);
                i--;
            }
        }
    }

    public double getTotalAmount() {
        double total = 0.0;
        for (int i = 0; i < items.size(); i++) {
            total += items.get(i).getLineTotal();
        }
        return total;
    }

    public int getTotalItemsCount() {
        int totalQuantity = 0;
        for (int i = 0; i < items.size(); i++) {
            totalQuantity += items.get(i).getQuantity();
        }
        return totalQuantity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order{");
        sb.append("id='").append(id).append("', ");
        sb.append("customerName='").append(customerName).append("', ");
        sb.append("orderDate=").append(orderDate).append(", ");
        sb.append("status=").append(status).append(", ");
        sb.append("notes='").append(notes).append("', ");
        sb.append("totalItems=").append(getTotalItemsCount()).append(", ");
        sb.append("totalAmount=").append(getTotalAmount());
        sb.append("}");
        return sb.toString();
    }
}
