package com.backendproject.productservice.services;

import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Category;
import com.backendproject.productservice.models.Product;
import com.backendproject.productservice.repositories.CategoryRepository;
import com.backendproject.productservice.repositories.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service("selfProductService")
public class SelfProductService implements ProductService {
    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;


    public SelfProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Product getSingleProduct(Long id) throws ProductNotFoundException {
        //This service function make a call to DB and get the product by id -----Wrong Approach
        //We will make a call to DB in the repository layer
        //        Product product = new Product();
        //        product.setId(1L);
        //        product.setTitle("Product 1");
        //        product.setPrice(100.0);

        Optional<Product> productOptional = productRepository.findById(id);

        if(productOptional.isEmpty()){
            throw new ProductNotFoundException("Product with id "+id+" not found in DB", id);
        }

        return productOptional.get();
     }

//    @Override
//    public List<Product> getAllProducts() {
//        return productRepository.findAll();
//    }

    @Override
    public Page<Product> getAllProducts(int pageNumber, int pageSize){
        Sort sort = Sort.by("title").ascending().and(Sort.by("price").descending());
        return productRepository.findAll(PageRequest.of(pageNumber, pageSize, sort));
    }

    @Override
    public Product updateProduct(Long id, Product product) throws ProductNotFoundException, CategoryNotFoundException {
        Optional<Product> productOptional = productRepository.findById(id);

        if(productOptional.isEmpty()){
            throw new ProductNotFoundException("Product with id "+id+" not found in DB", id);
        }

        Product productInDb = productOptional.get();

        if(product.getTitle() != null){
            productInDb.setTitle(product.getTitle());
        }

        if (product.getPrice() != null){
            productInDb.setPrice(product.getPrice());
        }

        return productRepository.save(productInDb);
    }

    @Override
    public Product replaceProduct(Long id, Product product) throws ProductNotFoundException, CategoryNotFoundException {
        Optional<Product> productOptional = productRepository.findById(id);

        if(productOptional.isEmpty()){
            throw new ProductNotFoundException("Product with id "+id+" not found in DB", id);
        }

        //Product productInDb = productOptional.get();

        Product productForDB = new Product();

        productForDB.setId(id);

        if(product.getTitle() != null){
            productForDB.setTitle(product.getTitle());
        }

        if (product.getPrice() != null){
            productForDB.setPrice(product.getPrice());
        }

//        if(product.getCategory() != null){
//            Category category = product.getCategory();
//
//            if(category.getId() == null){
//                // We need to create a new Category object in the DB first.
//                 category  = categoryRepository.save(category);
//            }else{
//                Optional<Category> categoryOptional = categoryRepository.findById(category.getId());
//
//                if(categoryOptional.isEmpty()){
//                    throw new CategoryNotFoundException("Category with id "+category.getId()+" not found in DB", category.getId());
//                }
//            }
//
//
//            productForDB.setCategory(category);
//        }

        return productRepository.save(productForDB);
    }

    @Override
    public Product addNewProduct(Product product) {
        Category category = product.getCategory();

//        if(category.getId() == null){
//            // We need to create a new Category object in the DB first.
//            category = categoryRepository.save(category);
//            product.setCategory(category);
//        }

        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long productId) {
        productRepository.deleteById(productId);
    }

}
