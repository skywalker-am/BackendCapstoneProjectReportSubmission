package com.backendproject.productservice;

import com.backendproject.productservice.controllers.ProductController;
import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Category;
import com.backendproject.productservice.models.Product;
import com.backendproject.productservice.projections.ProductWithIdAndTitle;
import com.backendproject.productservice.repositories.CategoryRepository;
import com.backendproject.productservice.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ProductServiceApplicationTests {

   @Autowired
   private ProductRepository productRepository;

//    @Autowired
//    private CategoryRepository categoryRepository;

    @Autowired
    private ProductController productController;
//
//    @Test
//    void contextLoads() {
//    }
//
//    @Test
//    @Transactional
//    void testDBQueries() {
//
////        List<ProductWithIdAndTitle>  productWithIdAndTitles = productRepository.randomSearchMethod(4L);
////
////        for (ProductWithIdAndTitle product : productWithIdAndTitles){
////            System.out.println(product.getId() + " " + product.getTitle());
////        }
//
//
//        //System.out.println(product.getId() + " " + product.getTitle());
//
//        Optional<Product> product = productRepository.findById(1L);
//        Optional<Category> category = categoryRepository.findById(4L);
//
//        if (product.isPresent()) {
//            System.out.println("Product ID: " + product.get().getId());
//        } else {
//            System.out.println("Product not found");
//        }
//
//        if (category.isPresent()) {
//            System.out.println("Category ID: " + category.get().getId());
//            List<Product> products = new ArrayList<>();
//            products.addAll(category.get().getProducts());
//        } else {
//            System.out.println("Category not found");
//        }
//
//
//
//        System.out.println("Debug");
//    }
    @Test
    public void testAddition(){
//        //Test Case - A method which is used to test functionality of application
//
//        //3A framework - A1- Arrange, A2- Act, A3- Assert
//
//        //A1- Arrange
//        int a = 2;
//        int b = 3;
//        int expected = 5;
//
//        //A2- Act
//        int actual = a + b;
//
//        //A3- Assert
//        //assert (expected == 7);
//        //assertEquals(expected, 7);
//        //assertEquals(expected, 7, "The addition result is incorrect");
//
//        assertTimeout(Duration.ofMillis(1000), () -> productRepository.findById(1L));
//        assertTimeout(Duration.ofMillis(500), () -> productController.getProductById(1L));
//
//        //Write a TC to check if a function is throwing an exception or not
//        assertThrows(
//                ProductNotFoundException.class,
//                () -> productController.getProductById(-1L)
//        );
//




    }
}
