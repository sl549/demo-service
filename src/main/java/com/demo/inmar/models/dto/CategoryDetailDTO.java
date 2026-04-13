package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CategoryDetailDTO {

    private String categoryId;
    private String categoryCode;
    private String categoryDescription;

    private String departmentId;
    private List<SubCategoryDTO> subCategories;


}
