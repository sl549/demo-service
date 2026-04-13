package com.demo.inmar.exceptions;

public class DepartmentNotFoundException extends RuntimeException {
    public DepartmentNotFoundException(String locationId, String departmentId) {
        super("Department not found, using locationId: " + locationId + " departmentId:" + departmentId);
    }
}