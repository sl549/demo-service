package com.demo.inmar.exceptions;

public class SubCategoryNotFoundException extends RuntimeException {
    public SubCategoryNotFoundException(String locationId, String departmentId, String categoryId, String subcategoryId) {
        super("SubCategory not found, using locationId: " + locationId + " departmentId: " + departmentId + " categoryId: " + categoryId + " subcategoryId: " + subcategoryId);
    }
}
