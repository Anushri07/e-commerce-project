package com.ecommerce.InventoryService.service;

import com.ecommerce.InventoryService.entity.Product;
import com.ecommerce.InventoryService.exceptions.ProductNotFoundException;
import com.ecommerce.InventoryService.repositry.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Create or Update Product
    public Product saveProduct(Product product) {
        product.setUpdatedAt(LocalDateTime.now());
        if (product.getCreatedAt() == null) {
            product.setCreatedAt(LocalDateTime.now());
        }
        return productRepository.save(product);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Optional<Product> getProductById(String productId) {
        return productRepository.findById(productId);
    }

    // Update product details
    @Transactional
    public Product updateProduct(String productId, Product updatedProduct) {
        return productRepository.findById(productId)
                .map(existing -> {
                    existing.setName(updatedProduct.getName());
                    existing.setDescription(updatedProduct.getDescription());
                    existing.setPrice(updatedProduct.getPrice());
                    existing.setCurrency(updatedProduct.getCurrency());
                    existing.setStockQuantity(updatedProduct.getStockQuantity());
                    existing.setStatus(updatedProduct.getStatus());
                    existing.setCategory(updatedProduct.getCategory());
                    existing.setUpdatedAt(LocalDateTime.now());
                    return productRepository.save(existing);
                }).orElseThrow(() -> new ProductNotFoundException("Invalid product ID"));
    }

    // Delete product
    @Transactional
    public void deleteProduct(String productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found");
        }
        productRepository.deleteById(productId);
    }
    @Transactional
    public void releaseStock(String productId, int quantity) {
        System.out.println("DB Update: Refunding payment for order ");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
    }

}
