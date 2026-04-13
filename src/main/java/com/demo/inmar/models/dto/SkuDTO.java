package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SkuDTO {

    private String skuId;
    private String skuName;
    private String skuDescription;
    private String locationId;
    private String departmentId;
    private String categoryId;
    private String subCategoryId;
}
