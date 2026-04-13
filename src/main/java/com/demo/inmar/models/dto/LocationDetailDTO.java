package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class LocationDetailDTO {

    private String locationId;
    private String locationCode;
    private String locationDescription;

    private List<DepartmentDetailDTO> departments;
}
