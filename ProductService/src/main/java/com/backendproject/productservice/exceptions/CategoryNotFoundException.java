package com.backendproject.productservice.exceptions;

import lombok.Getter;

//@Getter
public class CategoryNotFoundException extends Exception{
    private Long id;

    public CategoryNotFoundException() {
        super();
    }

    public CategoryNotFoundException(String message) {
        super(message);
    }

    public CategoryNotFoundException(String message, Long id) {
        super(message);
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
