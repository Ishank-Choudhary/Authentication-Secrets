package com.legacy.inventory.service;

import com.legacy.inventory.model.Product;
import com.legacy.inventory.repository.ProductRepository;
import com.legacy.inventory.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(String sku, String name, String description, String category, double unitPrice) {
        validateProductData(sku, name, category, unitPrice);

        Product bySku = productRepository.findBySku(sku);
        if (bySku != null) {
            throw new IllegalArgumentException("A product with the same SKU already exists: " + sku);
        }

        Product product = new Product();
        product.setId(IdGenerator.nextId("PRD"));
        product.setSku(sku);
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setUnitPrice(unitPrice);
        product.setActive(true);

        productRepository.save(product);
        return product;
    }

    public Product updateProduct(String productId, String sku, String name, String description, String category, double unitPrice, boolean active) {
        validateProductData(sku, name, category, unitPrice);

        Product existing = getProductById(productId);
        Product duplicateBySku = productRepository.findBySku(sku);
        if (duplicateBySku != null && !duplicateBySku.getId().equals(existing.getId())) {
            throw new IllegalArgumentException("Another product already uses SKU: " + sku);
        }

        existing.setSku(sku);
        existing.setName(name);
        existing.setDescription(description);
        existing.setCategory(category);
        existing.setUnitPrice(unitPrice);
        existing.setActive(active);

        productRepository.save(existing);
        return existing;
    }

    public Product getProductById(String productId) {
        Product p = productRepository.findById(productId);
        if (p == null) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }
        return p;
    }

    public Product getProductBySku(String sku) {
        Product p = productRepository.findBySku(sku);
        if (p == null) {
            throw new IllegalArgumentException("Product not found with SKU: " + sku);
        }
        return p;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.trim().length() == 0) {
            return new ArrayList<Product>();
        }
        return productRepository.findByCategory(category);
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().length() == 0) {
            return new ArrayList<Product>();
        }
        return productRepository.searchByName(query);
    }

    public boolean deactivateProduct(String productId) {
        Product existing = getProductById(productId);
        existing.setActive(false);
        productRepository.save(existing);
        return true;
    }

    public boolean removeProduct(String productId) {
        return productRepository.deleteById(productId);
    }

    public int countProducts() {
        return productRepository.count();
    }

    private void validateProductData(String sku, String name, String category, double unitPrice) {
        if (sku == null || sku.trim().length() == 0) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (name == null || name.trim().length() == 0) {
            throw new IllegalArgumentException("Name is required");
        }
        if (category == null || category.trim().length() == 0) {
            throw new IllegalArgumentException("Category is required");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
    }
}
