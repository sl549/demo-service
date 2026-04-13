package com.demo.inmar.exceptions;

public class LocationNotFoundException extends RuntimeException {
    public LocationNotFoundException(String locationId) {
        super("Location not found: " + locationId);
    }
}