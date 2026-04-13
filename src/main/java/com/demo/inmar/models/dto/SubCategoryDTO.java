package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubCategoryDTO {

    private String subCategoryId;
    private String subCategoryCode;
    private String subCategoryDescription;

    // Category reference only
    private String categoryId;

}
