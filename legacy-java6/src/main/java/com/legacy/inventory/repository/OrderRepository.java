package com.legacy.inventory.repository;

import com.legacy.inventory.model.Order;
import com.legacy.inventory.model.OrderStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class OrderRepository {
    private List<Order> orders;

    public OrderRepository() {
        this.orders = new ArrayList<Order>();
    }

    public void save(Order order) {
        if (order == null || order.getId() == null) {
            return;
        }
        Order existing = findById(order.getId());
        if (existing == null) {
            orders.add(order);
        } else {
            existing.setCustomerName(order.getCustomerName());
            existing.setOrderDate(order.getOrderDate());
            existing.setStatus(order.getStatus());
            existing.setItems(order.getItems());
            existing.setNotes(order.getNotes());
        }
    }

    public Order findById(String orderId) {
        if (orderId == null) {
            return null;
        }
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (orderId.equals(order.getId())) {
                return order;
            }
        }
        return null;
    }

    public List<Order> findAll() {
        List<Order> copy = new ArrayList<Order>(orders);
        Collections.sort(copy, new Comparator<Order>() {
            public int compare(Order a, Order b) {
                Date da = a.getOrderDate();
                Date db = b.getOrderDate();
                if (da == null && db == null) {
                    return 0;
                }
                if (da == null) {
                    return -1;
                }
                if (db == null) {
                    return 1;
                }
                return da.compareTo(db);
            }
        });
        return copy;
    }

    public List<Order> findByStatus(OrderStatus status) {
        List<Order> result = new ArrayList<Order>();
        if (status == null) {
            return result;
        }
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (status.equals(order.getStatus())) {
                result.add(order);
            }
        }
        return result;
    }

    public List<Order> findByCustomer(String customerName) {
        List<Order> result = new ArrayList<Order>();
        if (customerName == null) {
            return result;
        }
        String normalized = customerName.toLowerCase();
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (order.getCustomerName() != null && order.getCustomerName().toLowerCase().indexOf(normalized) >= 0) {
                result.add(order);
            }
        }
        return result;
    }

    public boolean deleteById(String orderId) {
        if (orderId == null) {
            return false;
        }
        for (int i = 0; i < orders.size(); i++) {
            if (orderId.equals(orders.get(i).getId())) {
                orders.remove(i);
                return true;
            }
        }
        return false;
    }

    public int count() {
        return orders.size();
    }
}
