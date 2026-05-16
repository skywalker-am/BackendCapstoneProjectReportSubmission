package com.backendproject.productservice.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.List;

//@Getter
//@Setter

@Entity
public class Category extends BaseModel{

    @Column(nullable = false)
    private String name;
    private String description;
    //One category has many products and one product belongs to one category
//    @OneToMany(mappedBy = "category", cascade = CascadeType.REMOVE)
    //private List<Product> products;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

//    public List<Product> getProducts() {
//        return products;
//    }

//    public void setProducts(List<Product> products) {
//        this.products = products;
//    }
}

/*
   1             M
   category ----- Product  => M:1
   1            1
*/