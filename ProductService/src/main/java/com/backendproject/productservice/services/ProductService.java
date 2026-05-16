package com.backendproject.productservice.services;

import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Product;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {
    Product getSingleProduct(Long id) throws ProductNotFoundException;

    //List<Product> getAllProducts();
    Page<Product> getAllProducts(int pageNumber, int pageSize);


    Product updateProduct(Long id, Product product) throws ProductNotFoundException, CategoryNotFoundException;

    Product addNewProduct(Product product);

    void deleteProduct(Long productId);

    Product replaceProduct(Long id, Product product) throws ProductNotFoundException, CategoryNotFoundException;
}
