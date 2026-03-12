package com.legacy.inventory.service;

import com.legacy.inventory.model.InventoryItem;
import com.legacy.inventory.model.Order;
import com.legacy.inventory.model.OrderItem;
import com.legacy.inventory.model.OrderStatus;
import com.legacy.inventory.model.Product;
import com.legacy.inventory.util.DateUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    public ReportService(ProductService productService, InventoryService inventoryService, OrderService orderService) {
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
    }

    public String buildInventorySummaryReport() {
        StringBuilder sb = new StringBuilder();
        List<Product> products = productService.getAllProducts();

        sb.append("INVENTORY SUMMARY REPORT\n");
        sb.append("Generated at: ").append(DateUtil.formatDate(new Date(), "yyyy-MM-dd HH:mm:ss")).append("\n");
        sb.append("Total products: ").append(products.size()).append("\n");
        sb.append("------------------------------------------------------------\n");

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            InventoryItem item;
            try {
                item = inventoryService.getInventoryByProductId(p.getId());
            } catch (Exception e) {
                item = null;
            }

            sb.append(p.getId()).append(" | ")
                    .append(p.getSku()).append(" | ")
                    .append(p.getName()).append(" | ")
                    .append("$").append(p.getUnitPrice()).append(" | ");

            if (item == null) {
                sb.append("No inventory record\n");
            } else {
                sb.append("QOH=").append(item.getQuantityOnHand())
                        .append(", ReorderLevel=").append(item.getReorderLevel())
                        .append(", NeedsReorder=").append(item.needsReorder())
                        .append("\n");
            }
        }

        return sb.toString();
    }

    public String buildLowStockReport() {
        StringBuilder sb = new StringBuilder();
        List<InventoryItem> lowStock = inventoryService.getLowStockItems();

        sb.append("LOW STOCK REPORT\n");
        sb.append("Generated at: ").append(DateUtil.formatDate(new Date(), "yyyy-MM-dd HH:mm:ss")).append("\n");
        sb.append("Items needing reorder: ").append(lowStock.size()).append("\n");
        sb.append("------------------------------------------------------------\n");

        for (int i = 0; i < lowStock.size(); i++) {
            InventoryItem item = lowStock.get(i);
            Product product = null;
            try {
                product = productService.getProductById(item.getProductId());
            } catch (Exception e) {
                // ignore missing product
            }

            if (product != null) {
                sb.append(product.getName()).append(" (").append(product.getSku()).append(")");
            } else {
                sb.append("Product ").append(item.getProductId());
            }

            sb.append(" -> QOH=").append(item.getQuantityOnHand())
                    .append(", ReorderLevel=").append(item.getReorderLevel())
                    .append(", SuggestedReorderQty=").append(item.getReorderQuantity())
                    .append("\n");
        }

        return sb.toString();
    }

    public String buildSalesReport(Date start, Date end) {
        StringBuilder sb = new StringBuilder();
        List<Order> orders = orderService.getOrdersBetween(start, end);

        int totalOrders = 0;
        int totalUnits = 0;
        double grossSales = 0.0;
        double shippedSales = 0.0;

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            totalOrders++;
            totalUnits += order.getTotalItemsCount();
            grossSales += order.getTotalAmount();
            if (order.getStatus() == OrderStatus.SHIPPED) {
                shippedSales += order.getTotalAmount();
            }
        }

        sb.append("SALES REPORT\n");
        sb.append("Period: ").append(DateUtil.formatDate(start)).append(" to ").append(DateUtil.formatDate(end)).append("\n");
        sb.append("Generated at: ").append(DateUtil.formatDate(new Date(), "yyyy-MM-dd HH:mm:ss")).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Orders in period: ").append(totalOrders).append("\n");
        sb.append("Units ordered: ").append(totalUnits).append("\n");
        sb.append("Gross order value: $").append(round(grossSales)).append("\n");
        sb.append("Revenue from shipped orders: $").append(round(shippedSales)).append("\n");

        Map<String, Double> salesByProduct = new HashMap<String, Double>();
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            List<OrderItem> items = order.getItems();
            for (int j = 0; j < items.size(); j++) {
                OrderItem it = items.get(j);
                Double current = salesByProduct.get(it.getProductId());
                if (current == null) {
                    current = Double.valueOf(0.0);
                }
                current = Double.valueOf(current.doubleValue() + it.getLineTotal());
                salesByProduct.put(it.getProductId(), current);
            }
        }

        List<Map.Entry<String, Double>> ranking = new ArrayList<Map.Entry<String, Double>>(salesByProduct.entrySet());
        Collections.sort(ranking, new Comparator<Map.Entry<String, Double>>() {
            public int compare(Map.Entry<String, Double> a, Map.Entry<String, Double> b) {
                return b.getValue().compareTo(a.getValue());
            }
        });

        sb.append("\nTop products by sales value:\n");
        if (ranking.isEmpty()) {
            sb.append("No sales data available for selected period.\n");
        } else {
            for (int i = 0; i < ranking.size(); i++) {
                Map.Entry<String, Double> entry = ranking.get(i);
                Product p;
                try {
                    p = productService.getProductById(entry.getKey());
                    sb.append(i + 1).append(". ").append(p.getName());
                } catch (Exception e) {
                    sb.append(i + 1).append(". Product ").append(entry.getKey());
                }
                sb.append(" - $").append(round(entry.getValue().doubleValue())).append("\n");
            }
        }

        return sb.toString();
    }

    public String buildOrderPipelineReport() {
        StringBuilder sb = new StringBuilder();
        List<Order> all = orderService.getAllOrders();

        int newCount = 0;
        int confirmedCount = 0;
        int shippedCount = 0;
        int cancelledCount = 0;

        for (int i = 0; i < all.size(); i++) {
            OrderStatus st = all.get(i).getStatus();
            if (st == OrderStatus.NEW) {
                newCount++;
            } else if (st == OrderStatus.CONFIRMED) {
                confirmedCount++;
            } else if (st == OrderStatus.SHIPPED) {
                shippedCount++;
            } else if (st == OrderStatus.CANCELLED) {
                cancelledCount++;
            }
        }

        sb.append("ORDER PIPELINE REPORT\n");
        sb.append("Generated at: ").append(DateUtil.formatDate(new Date(), "yyyy-MM-dd HH:mm:ss")).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("NEW orders: ").append(newCount).append("\n");
        sb.append("CONFIRMED orders: ").append(confirmedCount).append("\n");
        sb.append("SHIPPED orders: ").append(shippedCount).append("\n");
        sb.append("CANCELLED orders: ").append(cancelledCount).append("\n");
        sb.append("Total: ").append(all.size()).append("\n");

        return sb.toString();
    }

    private double round(double value) {
        long scaled = Math.round(value * 100.0);
        return scaled / 100.0;
    }
}
