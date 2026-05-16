package com.backendproject.productservice.controllers;

import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Product;
import com.backendproject.productservice.services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
class ProductControllerTest {
    // Assuming ProductController is the class you want to test

    @Autowired
    private ProductController productController;

    @MockBean
    private ProductService productService;

    @Test
    void testGetProductByIdPositiveCase() throws ProductNotFoundException {
        //A1- Arrange
        Product expectedProduct = new Product();
        expectedProduct.setTitle("Test Product 1");
        expectedProduct.setPrice(10000.0);
        when(productService.getSingleProduct(1L)).
                thenReturn(expectedProduct);

        // Assuming you have a product with ID 1 in your database
        Long productId = 1L; // Replace with an actual product ID that exists in your test database

        // A2- Act
        Product actualProduct = productController.getProductById(productId).getBody();

        // A3- Assert
        assertEquals(expectedProduct, actualProduct);
    }

    @Test
    void testGetProductByIdNegativeCase() throws ProductNotFoundException {
        // A1- Arrange
        Long productId = -1L; // Assuming this ID does not exist in your test database
        when(productService.getSingleProduct(productId)).
                thenThrow(ProductNotFoundException.class);

        // A2 & A3 - Act & Assert
        assertThrows(
                ProductNotFoundException.class,
                () -> {productController.getProductById(1L);}
        );
    }

    @Test
    public void testGetProductByIdTimeout() throws ProductNotFoundException {
        //A1- Arrange
        Product expectedProduct = new Product();
        expectedProduct.setTitle("Test Product 1");
        expectedProduct.setPrice(10000.0);
        when(productService.getSingleProduct(1L)).
                thenReturn(expectedProduct);

        // Assuming you have a product with ID 1 in your database
        Long productId = 1L; // Replace with an actual product ID that exists in your test database

        // A2 & A3 - Act & Assert
        assertTimeout(
                Duration.ofMillis(25),
                () -> {productController.getProductById(1L);}
        );
    }

    @Test
    void getAllProducts() {
    }

    @Test
    void deleteProduct() {
    }

    @Test
    void updateProduct() {
    }

    @Test
    void replaceProduct() {
    }

    @Test
    void addNewProduct() {
    }
}