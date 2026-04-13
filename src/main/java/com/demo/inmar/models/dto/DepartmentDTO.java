package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DepartmentDTO {

    private String departmentId;
    private String departmentCode;
    private String departmentDescription;

    private String locationId;
}
