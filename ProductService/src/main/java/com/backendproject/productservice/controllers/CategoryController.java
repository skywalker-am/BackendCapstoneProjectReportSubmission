package com.backendproject.productservice.controllers;

import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Category;
import com.backendproject.productservice.models.Product;
import com.backendproject.productservice.services.CategoryService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/categories")

public class CategoryController {

    private CategoryService categoryService;

    public CategoryController(@Qualifier("selfCategoryService") CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable("id") Long id) throws CategoryNotFoundException {

        ResponseEntity<Category> responseEntity = new ResponseEntity<>(
                categoryService.getSingleCategory(id),
                HttpStatus.OK
        );

        return responseEntity;
    }

    @GetMapping()
    public List<Category> getAllCategories() {
        return categoryService.getAllCategories();
    }

    //Delete request
    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable("id")  Long id) {
        categoryService.deleteCategory(id);
    }


    //patch request -> http://localhost:8080/products/1
    @PatchMapping("/{id}")
    public Category updateCategory(@PathVariable("id") Long id, @RequestBody Category category) throws CategoryNotFoundException {
        return categoryService.updateCategory(id, category);
    }

    @PutMapping("/{id}")
    public Category replaceCategory(@PathVariable("id") Long id, @RequestBody Category category) throws CategoryNotFoundException{
        return categoryService.replaceCategory(id, category);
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

    @PostMapping
    public Category addNewCategory(@RequestBody Category category) {
        return categoryService.createCategory(category);
    }



}
