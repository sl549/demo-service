package com.demo.inmar.service;

import com.demo.inmar.models.dto.SkuDTO;

import java.util.List;

public interface SkuService {

    List<SkuDTO> listSkuBySubCategoryId(String subCategoryId, Integer page, Integer limit);

    List<SkuDTO> listSkuByMetaData(String locationId, String departmentId, String categoryId, String subcategoryId);

}
