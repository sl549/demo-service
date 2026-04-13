package com.demo.inmar.utils;

import java.util.UUID;

public class ServiceUtils {

    public static String guidGenerator() {
        return UUID.randomUUID().toString().substring(0, 20);
    }
}
