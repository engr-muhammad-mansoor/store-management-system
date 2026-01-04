package com.example.ams.data.products_data;



public class ProductItemNotFoundException extends RuntimeException {
    public ProductItemNotFoundException(String message) {
        super(message);
    }
}
