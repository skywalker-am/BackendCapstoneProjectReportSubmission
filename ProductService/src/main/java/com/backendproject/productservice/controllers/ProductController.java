package com.backendproject.productservice.controllers;

import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Product;
import com.backendproject.productservice.services.ProductService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/products")
public class ProductController {
    private ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") Long id) throws ProductNotFoundException {

        //      throw new RuntimeException("Something went wrong");
        //       ResponseEntity<Product> responseEntity = null;

        //        try {
        //            responseEntity = new ResponseEntity<>(
        //                    productService.getSingleProduct(id),
        //                    HttpStatus.OK
        //            );
        //        } catch (RuntimeException e) {
        //            responseEntity = new ResponseEntity<>(
        //                    HttpStatus.BAD_REQUEST
        //            );
        //        }

        ResponseEntity<Product> responseEntity = new ResponseEntity<>(
                productService.getSingleProduct(id),
                HttpStatus.OK
        );


        return responseEntity;
    }

//    @GetMapping()
//    public List<Product> getAllProducts() {
//        return productService.getAllProducts();
//    }
//    public List<Product> getAllProducts() {
//        return productService.getAllProducts();
//    }

    // http://localhost:8080/products
    @GetMapping()
    public Page<Product> getAllProducts(@RequestParam("pageNumber") int pageNumber, @RequestParam("pageSize") int pageSize) {
        return productService.getAllProducts(pageNumber, pageSize);
    }


    //Delete request
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable("id")  Long productId) {
        productService.deleteProduct(productId);
    }



    //patch request -> http://localhost:8080/products/1
    @PatchMapping("/{id}")
    public Product updateProduct(@PathVariable("id") Long id, @RequestBody Product product) throws ProductNotFoundException, CategoryNotFoundException {
        return productService.updateProduct(id, product);
    }

    @PutMapping("/{id}")
    public Product replaceProduct(@PathVariable("id") Long id, @RequestBody Product product) throws CategoryNotFoundException, ProductNotFoundException {
        return productService.replaceProduct(id, product);
    }

//    @ExceptionHandler(ArithmeticException.class)
//    public ResponseEntity<String> handleArithmeticException() {
//        ResponseEntity<String> response = new ResponseEntity<>(
//                "ArithmeticException has happened, Inside the controller",
//                HttpStatus.BAD_REQUEST
//        );
//
//        return response;
//    }

    @PostMapping()
    public Product addNewProduct(@RequestBody Product product) {
        return productService.addNewProduct(product);
    }



}
