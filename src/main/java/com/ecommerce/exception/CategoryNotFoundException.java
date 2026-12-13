package com.ecommerce.exception;

import com.ecommerce.entity.Category;

public class CategoryNotFoundException extends RuntimeException{
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
