package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DepartmentDetailDTO {

    private String departmentId;
    private String departmentCode;
    private String departmentDescription;

    private String locationId;
    private List<CategoryDetailDTO> categories;
}
