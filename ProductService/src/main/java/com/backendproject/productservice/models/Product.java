package com.backendproject.productservice.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

//@Getter
//@Setter

@Entity
public class Product extends BaseModel  { //product
    private String title;
    private Double price;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE})  //One product belongs to one category and one category has many products
    private Category category;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}

/*
   1             1
  Product ----- Category => M:1
   M             1
 */