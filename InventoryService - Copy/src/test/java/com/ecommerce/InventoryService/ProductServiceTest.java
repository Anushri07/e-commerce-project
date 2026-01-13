package com.ecommerce.InventoryService;



import com.ecommerce.InventoryService.entity.Product;
import com.ecommerce.InventoryService.exceptions.ProductNotFoundException;
import com.ecommerce.InventoryService.repositry.ProductRepository;
import com.ecommerce.InventoryService.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.verify;

import static jdk.internal.classfile.impl.verifier.VerifierImpl.verify;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
//import.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void testSaveProduct() {
        Product product = new Product();
        product.setProductId("P1");
        product.setName("Test Product");

        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product savedProduct = productService.saveProduct(product);

        assertNotNull(savedProduct);
        assertEquals("P1", savedProduct.getProductId());
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void testGetAllProducts() {
        Product p1 = new Product();
        Product p2 = new Product();
        when(productRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testGetProductById_Found() {
        Product product = new Product();
        product.setProductId("P1");
        when(productRepository.findById("P1")).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById("P1");

        assertTrue(result.isPresent());
        assertEquals("P1", result.get().getProductId());
    }

    @Test
    void testGetProductById_NotFound() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById("P999");

        assertFalse(result.isPresent());
    }

    @Test
    void testUpdateProduct_Success() {
        Product existing = new Product();
        existing.setProductId("P1");
        Product updated = new Product();
        updated.setName("Updated Name");

        when(productRepository.findById("P1")).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenReturn(existing);

        Product result = productService.updateProduct("P1", updated);

        assertEquals("Updated Name", result.getName());
        verify(productRepository, times(1)).save(existing);
    }

    @Test
    void testUpdateProduct_NotFound() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.updateProduct("P999", new Product()));
    }

    @Test
    void testDeleteProduct_Success() {
        when(productRepository.existsById("P1")).thenReturn(true);

        productService.deleteProduct("P1");

        verify(productRepository, times(1)).deleteById("P1");
    }

    @Test
    void testDeleteProduct_NotFound() {
        when(productRepository.existsById("P999")).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct("P999"));
    }

    @Test
    void testReleaseStock() {
        Product product = new Product();
        product.setProductId("P1");
        product.setStockQuantity(10);

        when(productRepository.findById("P1")).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        productService.releaseStock("P1", 5);

        assertEquals(15, product.getStockQuantity());
        verify(productRepository, times(1)).save(product);
    }
}

