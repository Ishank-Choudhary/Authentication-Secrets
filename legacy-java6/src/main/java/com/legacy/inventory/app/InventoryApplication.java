package com.legacy.inventory.app;

import com.legacy.inventory.model.InventoryItem;
import com.legacy.inventory.model.Order;
import com.legacy.inventory.model.OrderStatus;
import com.legacy.inventory.model.Product;
import com.legacy.inventory.repository.InventoryRepository;
import com.legacy.inventory.repository.OrderRepository;
import com.legacy.inventory.repository.ProductRepository;
import com.legacy.inventory.service.InventoryService;
import com.legacy.inventory.service.OrderService;
import com.legacy.inventory.service.ProductService;
import com.legacy.inventory.service.ReportService;
import com.legacy.inventory.util.ConsoleHelper;
import com.legacy.inventory.util.DateUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class InventoryApplication {
    private final ConsoleHelper console;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final ReportService reportService;

    public InventoryApplication() {
        ProductRepository productRepository = new ProductRepository();
        InventoryRepository inventoryRepository = new InventoryRepository();
        OrderRepository orderRepository = new OrderRepository();

        this.productService = new ProductService(productRepository);
        this.inventoryService = new InventoryService(inventoryRepository, productService);
        this.orderService = new OrderService(orderRepository, productService, inventoryService);
        this.reportService = new ReportService(productService, inventoryService, orderService);
        this.console = new ConsoleHelper();

        seedSampleData();
    }

    public static void main(String[] args) {
        InventoryApplication app = new InventoryApplication();
        app.run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = console.readInt("Select menu option");

            try {
                switch (choice) {
                    case 1:
                        handleProductMenu();
                        break;
                    case 2:
                        handleInventoryMenu();
                        break;
                    case 3:
                        handleOrderMenu();
                        break;
                    case 4:
                        handleReportsMenu();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        console.printLine("Invalid option. Please try again.");
                }
            } catch (RuntimeException e) {
                console.printLine("Error: " + e.getMessage());
            }
        }

        console.printLine("Exiting Inventory Application. Goodbye!");
        console.close();
    }

    private void showMainMenu() {
        console.printHeader("Legacy Inventory Management System (Java 6)");
        console.printLine("1. Product Management");
        console.printLine("2. Inventory Management");
        console.printLine("3. Order Management");
        console.printLine("4. Reports");
        console.printLine("0. Exit");
    }

    private void handleProductMenu() {
        boolean back = false;
        while (!back) {
            console.printHeader("Product Management");
            console.printLine("1. Create Product");
            console.printLine("2. List Products");
            console.printLine("3. Search Products");
            console.printLine("4. Update Product");
            console.printLine("5. Deactivate Product");
            console.printLine("0. Back");

            int choice = console.readInt("Choose option");
            switch (choice) {
                case 1:
                    createProductFlow();
                    break;
                case 2:
                    listProductsFlow();
                    break;
                case 3:
                    searchProductsFlow();
                    break;
                case 4:
                    updateProductFlow();
                    break;
                case 5:
                    deactivateProductFlow();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    console.printLine("Invalid option.");
            }
        }
    }

    private void handleInventoryMenu() {
        boolean back = false;
        while (!back) {
            console.printHeader("Inventory Management");
            console.printLine("1. Initialize Inventory for Product");
            console.printLine("2. List Inventory");
            console.printLine("3. Restock Product");
            console.printLine("4. Consume Stock");
            console.printLine("5. View Low Stock Items");
            console.printLine("0. Back");

            int choice = console.readInt("Choose option");
            switch (choice) {
                case 1:
                    initializeInventoryFlow();
                    break;
                case 2:
                    listInventoryFlow();
                    break;
                case 3:
                    restockFlow();
                    break;
                case 4:
                    consumeFlow();
                    break;
                case 5:
                    lowStockFlow();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    console.printLine("Invalid option.");
            }
        }
    }

    private void handleOrderMenu() {
        boolean back = false;
        while (!back) {
            console.printHeader("Order Management");
            console.printLine("1. Create Order");
            console.printLine("2. List Orders");
            console.printLine("3. Confirm Order");
            console.printLine("4. Ship Order");
            console.printLine("5. Cancel Order");
            console.printLine("0. Back");

            int choice = console.readInt("Choose option");
            switch (choice) {
                case 1:
                    createOrderFlow();
                    break;
                case 2:
                    listOrdersFlow();
                    break;
                case 3:
                    confirmOrderFlow();
                    break;
                case 4:
                    shipOrderFlow();
                    break;
                case 5:
                    cancelOrderFlow();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    console.printLine("Invalid option.");
            }
        }
    }

    private void handleReportsMenu() {
        boolean back = false;
        while (!back) {
            console.printHeader("Reports");
            console.printLine("1. Inventory Summary Report");
            console.printLine("2. Low Stock Report");
            console.printLine("3. Sales Report (Date Range)");
            console.printLine("4. Order Pipeline Report");
            console.printLine("0. Back");

            int choice = console.readInt("Choose option");
            switch (choice) {
                case 1:
                    console.printLine(reportService.buildInventorySummaryReport());
                    break;
                case 2:
                    console.printLine(reportService.buildLowStockReport());
                    break;
                case 3:
                    salesReportFlow();
                    break;
                case 4:
                    console.printLine(reportService.buildOrderPipelineReport());
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    console.printLine("Invalid option.");
            }
        }
    }

    private void createProductFlow() {
        console.printHeader("Create Product");
        String sku = console.readString("SKU");
        String name = console.readString("Name");
        String description = console.readString("Description");
        String category = console.readString("Category");
        double unitPrice = console.readDouble("Unit Price");

        Product product = productService.createProduct(sku, name, description, category, unitPrice);
        console.printLine("Created product: " + product.toShortString());
    }

    private void listProductsFlow() {
        console.printHeader("Product List");
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            console.printLine("No products found.");
            return;
        }

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            console.printLine((i + 1) + ". " + p.toString());
        }
    }

    private void searchProductsFlow() {
        console.printHeader("Search Products");
        String query = console.readString("Enter name keyword");
        List<Product> products = productService.searchProducts(query);

        if (products.isEmpty()) {
            console.printLine("No matching products.");
            return;
        }

        for (int i = 0; i < products.size(); i++) {
            console.printLine((i + 1) + ". " + products.get(i).toString());
        }
    }

    private void updateProductFlow() {
        console.printHeader("Update Product");
        String productId = console.readString("Product ID");
        String sku = console.readString("SKU");
        String name = console.readString("Name");
        String description = console.readString("Description");
        String category = console.readString("Category");
        double unitPrice = console.readDouble("Unit Price");
        boolean active = console.readYesNo("Is Active");

        Product product = productService.updateProduct(productId, sku, name, description, category, unitPrice, active);
        console.printLine("Updated product: " + product.toShortString());
    }

    private void deactivateProductFlow() {
        console.printHeader("Deactivate Product");
        String productId = console.readString("Product ID");
        productService.deactivateProduct(productId);
        console.printLine("Product deactivated.");
    }

    private void initializeInventoryFlow() {
        console.printHeader("Initialize Inventory");
        String productId = console.readString("Product ID");
        int quantity = console.readInt("Quantity on hand");
        int reorderLevel = console.readInt("Reorder level");
        int reorderQty = console.readInt("Reorder quantity");
        String location = console.readString("Location code");

        InventoryItem item = inventoryService.initializeInventory(productId, quantity, reorderLevel, reorderQty, location);
        console.printLine("Inventory initialized: " + item.toString());
    }

    private void listInventoryFlow() {
        console.printHeader("Inventory List");
        List<InventoryItem> items = inventoryService.getAllInventory();
        if (items.isEmpty()) {
            console.printLine("No inventory records found.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            InventoryItem item = items.get(i);
            Product p;
            try {
                p = productService.getProductById(item.getProductId());
                console.printLine((i + 1) + ". " + p.getName() + " -> " + item.toString());
            } catch (Exception e) {
                console.printLine((i + 1) + ". Product " + item.getProductId() + " -> " + item.toString());
            }
        }
    }

    private void restockFlow() {
        console.printHeader("Restock Product");
        String productId = console.readString("Product ID");
        int qty = console.readInt("Restock quantity");

        InventoryItem item = inventoryService.restock(productId, qty);
        console.printLine("Restock successful. New stock: " + item.getQuantityOnHand());
    }

    private void consumeFlow() {
        console.printHeader("Consume Stock");
        String productId = console.readString("Product ID");
        int qty = console.readInt("Quantity to consume");

        InventoryItem item = inventoryService.consumeStock(productId, qty);
        console.printLine("Stock consumption successful. New stock: " + item.getQuantityOnHand());
    }

    private void lowStockFlow() {
        console.printHeader("Low Stock Items");
        List<InventoryItem> items = inventoryService.getLowStockItems();
        if (items.isEmpty()) {
            console.printLine("No low stock items.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            InventoryItem item = items.get(i);
            console.printLine((i + 1) + ". " + item.toString());
        }
    }

    private void createOrderFlow() {
        console.printHeader("Create Order");
        String customer = console.readString("Customer name");
        String notes = console.readString("Notes");

        List<String> productIds = new ArrayList<String>();
        List<Integer> quantities = new ArrayList<Integer>();

        boolean addMore = true;
        while (addMore) {
            String productId = console.readString("Product ID");
            int qty = console.readInt("Quantity");
            productIds.add(productId);
            quantities.add(Integer.valueOf(qty));
            addMore = console.readYesNo("Add another item");
        }

        Order order = orderService.createOrder(customer, notes, productIds, quantities);
        console.printLine("Order created: " + order.toString());
    }

    private void listOrdersFlow() {
        console.printHeader("Order List");
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            console.printLine("No orders found.");
            return;
        }

        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            console.printLine((i + 1) + ". " + o.toString());
        }
    }

    private void confirmOrderFlow() {
        console.printHeader("Confirm Order");
        String orderId = console.readString("Order ID");
        Order order = orderService.confirmOrder(orderId);
        console.printLine("Order confirmed. Status: " + order.getStatus());
    }

    private void shipOrderFlow() {
        console.printHeader("Ship Order");
        String orderId = console.readString("Order ID");
        Order order = orderService.shipOrder(orderId);
        console.printLine("Order shipped. Status: " + order.getStatus());
    }

    private void cancelOrderFlow() {
        console.printHeader("Cancel Order");
        String orderId = console.readString("Order ID");
        boolean restock = console.readYesNo("Restock inventory if already confirmed");
        Order order = orderService.cancelOrder(orderId, restock);
        console.printLine("Order cancelled. Status: " + order.getStatus());
    }

    private void salesReportFlow() {
        console.printHeader("Sales Report Input");
        String startText = console.readString("Start date (yyyy-MM-dd)");
        String endText = console.readString("End date (yyyy-MM-dd)");

        Date start = DateUtil.parseDate(startText);
        Date end = DateUtil.parseDate(endText);

        if (start == null || end == null) {
            console.printLine("Invalid date format.");
            return;
        }

        console.printLine(reportService.buildSalesReport(start, end));
    }

    private void seedSampleData() {
        Product p1 = productService.createProduct("SKU-100", "Keyboard", "Mechanical keyboard", "Peripherals", 85.50);
        Product p2 = productService.createProduct("SKU-101", "Mouse", "Wireless mouse", "Peripherals", 22.75);
        Product p3 = productService.createProduct("SKU-200", "Monitor", "24 inch monitor", "Displays", 179.99);

        inventoryService.initializeInventory(p1.getId(), 35, 10, 25, "A-01");
        inventoryService.initializeInventory(p2.getId(), 12, 15, 40, "A-02");
        inventoryService.initializeInventory(p3.getId(), 8, 5, 15, "B-10");

        List<String> ids = new ArrayList<String>();
        ids.add(p1.getId());
        ids.add(p2.getId());
        List<Integer> qty = new ArrayList<Integer>();
        qty.add(Integer.valueOf(2));
        qty.add(Integer.valueOf(3));

        Order sample = orderService.createOrder("Sample Customer", "Initial sample order", ids, qty);
        orderService.confirmOrder(sample.getId());

        List<Order> orders = orderService.getOrdersByStatus(OrderStatus.CONFIRMED);
        if (!orders.isEmpty()) {
            orderService.shipOrder(orders.get(0).getId());
        }
    }
}
