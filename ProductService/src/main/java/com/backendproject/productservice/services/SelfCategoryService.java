package com.backendproject.productservice.services;

import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.models.Category;
import com.backendproject.productservice.repositories.CategoryRepository;
import com.backendproject.productservice.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("selfCategoryService")
public class SelfCategoryService implements CategoryService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public SelfCategoryService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category getSingleCategory(Long id) throws CategoryNotFoundException {

        Optional<Category> categoryOptional = categoryRepository.findById(id);

        if (categoryOptional.isEmpty()) {
            throw new CategoryNotFoundException("Category with id " + id + " not found in DB", id);
        }

        return categoryOptional.get();

    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category updateCategory(Long id, Category category) {
        return null;
    }

    @Override
    public Category replaceCategory(Long id, Category category) {
        return null;
    }

    @Override
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    @Override
    public Category createCategory(Category category) {
        return null;
    }
}
