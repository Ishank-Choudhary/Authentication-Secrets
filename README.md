# legacy-inventory-java-upgrade

This repository contains a legacy Inventory Management System implementation in Java 6 style and a placeholder for a Java 8 modernization.

## Repository Structure

```text
legacy-inventory-java-upgrade
 ├── legacy-java6
 │   └── src/main/java/com/legacy/inventory/
 │       ├── model
 │       ├── repository
 │       ├── service
 │       ├── util
 │       └── app
 │
 ├── upgraded-java8
 │   └── src/main/java/com/legacy/inventory/
 │       ├── model
 │       ├── repository
 │       ├── service
 │       ├── util
 │       └── app
 │
 └── README.md
```

## legacy-java6 features

- Product management (create, update, deactivate, list/search).
- Inventory stock tracking (initialize stock, restock, consume, low stock lookup).
- Order management (create, confirm, ship, cancel).
- Reports (inventory summary, low stock, sales, order pipeline).
- Console-based menu application (`InventoryApplication`).

## Notes

- `legacy-java6` intentionally uses Java 6 style conventions:
  - `java.util.Date`
  - anonymous `Comparator` classes
  - manual loops
  - no Streams, no Lambdas, no `Optional`
- `upgraded-java8` is currently left empty for future modernization.
