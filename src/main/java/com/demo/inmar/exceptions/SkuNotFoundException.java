package com.demo.inmar.exceptions;

public class SkuNotFoundException extends RuntimeException {
    public SkuNotFoundException(String categoryId) {
        super("Sku not found for categoryId: " + categoryId);
    }
}
