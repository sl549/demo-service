package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SkuDetailDTO {

    private String skuId;
    private String skuName;
    private String skuDescription;
    private LocationDTO locationDTO;
    private DepartmentDTO departmentDTO;
    private CategoryDTO categoryDTO;
    private SubCategoryDTO subCategoryDTO;

}
