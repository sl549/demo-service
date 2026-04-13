package com.demo.inmar.models.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationDTO {

    private String locationId;
    private String locationCode;
    private String locationDescription;
    private String locationCreatedBy;
    private String locationUpdatedBy;
}
