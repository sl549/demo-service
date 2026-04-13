package com.demo.inmar.exceptions;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(String locationId, String departmentId, String categoryId) {
        super("Category not found, using locationId: " + locationId + " departmentId: " + departmentId + " categoryId: " + categoryId);
    }
}
