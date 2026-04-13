package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryDTO {
    private String categoryId;
    private String categoryCode;
    private String categoryDescription;

    // Dept references only
    private String departmentId;
}
