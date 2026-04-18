package com.demo.inmar.service;

import com.demo.inmar.models.ListSkuUsingSubCategory200Response;

public interface SkuEnhancedService {
    ListSkuUsingSubCategory200Response listSkuValuesUsingMetaData(String location, String department, String category);
}
