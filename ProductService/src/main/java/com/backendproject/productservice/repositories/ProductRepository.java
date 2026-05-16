package com.backendproject.productservice.repositories;

import com.backendproject.productservice.models.Product;
import com.backendproject.productservice.projections.ProductWithIdAndTitle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Override
    Optional<Product> findById(Long id);

    @Override
    void deleteById(Long id);

    //HQL
    @Query("select p.id as id, p.title as title from Product p where p.id = :id")
    List<ProductWithIdAndTitle> randomSearchMethod(Long id);

    //SQL
    @Query(value = "select p.id as id, p.title as title from product p where p.id = :id", nativeQuery = true)
    List<ProductWithIdAndTitle> randomSearchMethod2(Long id);

    @Override
    Page<Product> findAll(Pageable pageable);
}
