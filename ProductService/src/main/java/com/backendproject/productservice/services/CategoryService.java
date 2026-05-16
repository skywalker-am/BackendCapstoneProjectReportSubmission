package com.backendproject.productservice.services;

import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    Category getSingleCategory(Long id) throws CategoryNotFoundException;
    List<Category> getAllCategories();
    Category updateCategory(Long id, Category category);
    Category replaceCategory(Long id, Category category);
    void deleteCategory(Long id);
    Category createCategory(Category category);
}
