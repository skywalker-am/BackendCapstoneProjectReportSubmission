package com.backendproject.productservice.services;

import com.backendproject.productservice.dtos.FakeStoreProductDto;
import com.backendproject.productservice.exceptions.CategoryNotFoundException;
import com.backendproject.productservice.exceptions.ProductNotFoundException;
import com.backendproject.productservice.models.Category;
import com.backendproject.productservice.models.Product;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpMessageConverterExtractor;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service("fakeStoreProductService")
@Primary
public class FakeStoreProductService implements ProductService {

    private final RestTemplate restTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    public FakeStoreProductService(RestTemplate restTemplate, RedisTemplate<String, Object> redisTemplate) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Product getSingleProduct(Long productId) throws ProductNotFoundException {
        //First check in the REDIS if the product with the given id is present or not.
        Product productInRedis = (Product) redisTemplate.opsForHash().get("PRODUCTS", "PRODUCT_" + productId);

        //Cache HIT
        if (productInRedis != null) {
            return productInRedis;
        }

        //Cache MISS
        FakeStoreProductDto fakeStoreProductDto = restTemplate.getForObject(
                "https://fakestoreapi.com/products/" + productId,
                FakeStoreProductDto.class
        );

        if(fakeStoreProductDto == null) {
            throw new ProductNotFoundException("Product with id " + productId + " not found", productId);
        }

        //Convert FakeStoreProductDto into Product.
        Product product = convertFakeStoreProductToProduct(fakeStoreProductDto);

        //Store the product in Redis
        redisTemplate.opsForHash().put("PRODUCTS","PRODUCT_" + productId, product);

        return product;

    }

//    @Override
//    public List<Product> getAllProducts() {
//        FakeStoreProductDto[] fakeStoreProductDtos = restTemplate.getForObject(
//                "https://fakestoreapi.com/products",
//                FakeStoreProductDto[].class
//        );
//
//        //Convert List of FakeStoreProductDto into List of Product.
//        List<Product> products = new ArrayList<>();
//
//        for(FakeStoreProductDto fakeStoreProductDto : fakeStoreProductDtos) {
//            products.add(convertFakeStoreProductToProduct(fakeStoreProductDto));
//        }
//
//        return products;
//    }

    @Override
    public Page<Product> getAllProducts(int pageNumber, int pageSize) {
        FakeStoreProductDto[] fakeStoreProductDtos = restTemplate.getForObject(
                "https://fakestoreapi.com/products",
                FakeStoreProductDto[].class
        );

        //Convert List of FakeStoreProductDto into List of Product.
        List<Product> products = new ArrayList<>();

        for(FakeStoreProductDto fakeStoreProductDto : fakeStoreProductDtos) {
            products.add(convertFakeStoreProductToProduct(fakeStoreProductDto));
        }

       Sort sort = Sort.by("id").ascending();

        return new PageImpl<>(
            products.subList(
                Math.min((pageNumber) * pageSize, products.size()),
                Math.min((pageNumber + 1) * pageSize, products.size())
            ),
            PageRequest.of(pageNumber, pageSize, sort),
            products.size()
        );
        //products, PageRequest.of(pageNumber, pageSize), products.size());
    }

    //Partial Update l
    @Override
    public Product updateProduct(Long id, Product product) {
        //PATCH request
        RequestCallback requestCallback = restTemplate.httpEntityCallback(product, FakeStoreProductDto.class);
        HttpMessageConverterExtractor<FakeStoreProductDto> responseExtractor = new HttpMessageConverterExtractor<>(FakeStoreProductDto.class, restTemplate.getMessageConverters());
        FakeStoreProductDto fakeStoreProductDto = restTemplate.execute("https://fakestoreapi.com/products/" + id, HttpMethod.PATCH, requestCallback, responseExtractor);


        if (fakeStoreProductDto == null){
            return product;
        }

        return convertFakeStoreProductToProduct(fakeStoreProductDto);
    }

    @Override
    public Product addNewProduct(Product product) {
        return null;
    }

    @Override
    public void deleteProduct(Long productId) {
        return;
    }

    @Override
    public Product replaceProduct(Long id, Product product) throws ProductNotFoundException, CategoryNotFoundException {
        return null;
    }

    private Product convertFakeStoreProductToProduct(FakeStoreProductDto fakeStoreProductDto) {
        Product product = new Product();
        product.setId(fakeStoreProductDto.getId());
        product.setTitle(fakeStoreProductDto.getTitle());
        product.setPrice(Double.valueOf(fakeStoreProductDto.getPrice()));

        Category category = new Category();
        category.setDescription(fakeStoreProductDto.getCategory());
        product.setCategory(category);
        return product;
    }
}
