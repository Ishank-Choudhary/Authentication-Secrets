package com.legacy.inventory.repository;

import com.legacy.inventory.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProductRepository {
    private List<Product> products;

    public ProductRepository() {
        this.products = new ArrayList<Product>();
    }

    public void save(Product product) {
        if (product == null || product.getId() == null) {
            return;
        }
        Product existing = findById(product.getId());
        if (existing == null) {
            products.add(product);
        } else {
            update(existing, product);
        }
    }

    public Product findById(String id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (id.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }

    public Product findBySku(String sku) {
        if (sku == null) {
            return null;
        }
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (sku.equalsIgnoreCase(p.getSku())) {
                return p;
            }
        }
        return null;
    }

    public List<Product> findAll() {
        List<Product> copy = new ArrayList<Product>(products);
        Collections.sort(copy, new Comparator<Product>() {
            public int compare(Product a, Product b) {
                if (a.getName() == null && b.getName() == null) {
                    return 0;
                }
                if (a.getName() == null) {
                    return -1;
                }
                if (b.getName() == null) {
                    return 1;
                }
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return copy;
    }

    public List<Product> findByCategory(String category) {
        List<Product> result = new ArrayList<Product>();
        if (category == null) {
            return result;
        }
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (category.equalsIgnoreCase(p.getCategory())) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Product> searchByName(String query) {
        List<Product> result = new ArrayList<Product>();
        if (query == null) {
            return result;
        }
        String normalized = query.toLowerCase();
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (p.getName() != null && p.getName().toLowerCase().indexOf(normalized) >= 0) {
                result.add(p);
            }
        }
        return result;
    }

    public boolean deleteById(String id) {
        if (id == null) {
            return false;
        }
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            if (id.equals(p.getId())) {
                products.remove(i);
                return true;
            }
        }
        return false;
    }

    public int count() {
        return products.size();
    }

    private void update(Product target, Product source) {
        target.setSku(source.getSku());
        target.setName(source.getName());
        target.setDescription(source.getDescription());
        target.setCategory(source.getCategory());
        target.setUnitPrice(source.getUnitPrice());
        target.setActive(source.isActive());
    }
}
