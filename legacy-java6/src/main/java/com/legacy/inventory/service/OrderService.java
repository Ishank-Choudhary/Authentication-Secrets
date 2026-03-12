package com.legacy.inventory.service;

import com.legacy.inventory.model.Order;
import com.legacy.inventory.model.OrderItem;
import com.legacy.inventory.model.OrderStatus;
import com.legacy.inventory.model.Product;
import com.legacy.inventory.repository.OrderRepository;
import com.legacy.inventory.util.IdGenerator;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final InventoryService inventoryService;

    public OrderService(OrderRepository orderRepository, ProductService productService, InventoryService inventoryService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    public Order createOrder(String customerName, String notes, List<String> productIds, List<Integer> quantities) {
        if (customerName == null || customerName.trim().length() == 0) {
            throw new IllegalArgumentException("Customer name is required");
        }

        validateOrderLines(productIds, quantities);

        List<String> stockErrors = inventoryService.validateStockForOrder(productIds, quantities);
        if (!stockErrors.isEmpty()) {
            throw new IllegalStateException(joinErrors(stockErrors));
        }

        Order order = new Order();
        order.setId(IdGenerator.nextId("ORD"));
        order.setCustomerName(customerName);
        order.setOrderDate(new Date());
        order.setStatus(OrderStatus.NEW);
        order.setNotes(notes);

        for (int i = 0; i < productIds.size(); i++) {
            String productId = productIds.get(i);
            int qty = quantities.get(i).intValue();
            Product product = productService.getProductById(productId);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setQuantity(qty);
            item.setUnitPrice(product.getUnitPrice());
            order.addItem(item);
        }

        orderRepository.save(order);
        return order;
    }

    public Order confirmOrder(String orderId) {
        Order order = getOrderById(orderId);
        if (order.getStatus() != OrderStatus.NEW) {
            throw new IllegalStateException("Only NEW orders can be confirmed");
        }

        List<OrderItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            inventoryService.consumeStock(item.getProductId(), item.getQuantity());
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        return order;
    }

    public Order shipOrder(String orderId) {
        Order order = getOrderById(orderId);
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED orders can be shipped");
        }
        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);
        return order;
    }

    public Order cancelOrder(String orderId, boolean restock) {
        Order order = getOrderById(orderId);
        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new IllegalStateException("Shipped orders cannot be cancelled");
        }

        if (restock && order.getStatus() == OrderStatus.CONFIRMED) {
            List<OrderItem> items = order.getItems();
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                inventoryService.restock(item.getProductId(), item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        return order;
    }

    public Order getOrderById(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersByCustomer(String customer) {
        return orderRepository.findByCustomer(customer);
    }

    public boolean removeOrder(String orderId) {
        return orderRepository.deleteById(orderId);
    }

    public double getTotalRevenueFromShippedOrders() {
        double total = 0.0;
        List<Order> orders = orderRepository.findByStatus(OrderStatus.SHIPPED);
        for (int i = 0; i < orders.size(); i++) {
            total += orders.get(i).getTotalAmount();
        }
        return total;
    }

    public int countOrders() {
        return orderRepository.count();
    }

    private void validateOrderLines(List<String> productIds, List<Integer> quantities) {
        if (productIds == null || quantities == null || productIds.size() == 0 || productIds.size() != quantities.size()) {
            throw new IllegalArgumentException("Order lines are invalid");
        }
        for (int i = 0; i < productIds.size(); i++) {
            String productId = productIds.get(i);
            Integer qty = quantities.get(i);
            if (productId == null || productId.trim().length() == 0) {
                throw new IllegalArgumentException("Product ID cannot be blank");
            }
            if (qty == null || qty.intValue() <= 0) {
                throw new IllegalArgumentException("Quantity must be > 0 for product " + productId);
            }
        }
    }

    private String joinErrors(List<String> errors) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errors.size(); i++) {
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(errors.get(i));
        }
        return sb.toString();
    }

    public List<Order> getOrdersBetween(Date start, Date end) {
        List<Order> result = new ArrayList<Order>();
        List<Order> allOrders = orderRepository.findAll();
        long startMs = start == null ? Long.MIN_VALUE : start.getTime();
        long endMs = end == null ? Long.MAX_VALUE : end.getTime();

        for (int i = 0; i < allOrders.size(); i++) {
            Order order = allOrders.get(i);
            Date date = order.getOrderDate();
            if (date != null) {
                long time = date.getTime();
                if (time >= startMs && time <= endMs) {
                    result.add(order);
                }
            }
        }

        return result;
    }
}
