package com.demo.inmar.service;

import com.demo.inmar.models.Subcategory;
import com.demo.inmar.models.dto.SubCategoryDTO;

import java.util.List;

public interface SubCategoryService {

    SubCategoryDTO createSubCategory(String locationId, String departmentId, String categoryId, Subcategory subcategory);

    SubCategoryDTO getSubCategory(String locationId, String departmentId, String categoryId, String subcategoryId);

    SubCategoryDTO updateSubCategory(String locationId, String departmentId, String categoryId, String subcategoryId, Subcategory subcategory);

    void deleteSubCategory(String locationId, String departmentId, String categoryId, String subcategoryId);

    List<SubCategoryDTO> listSubCategories(String locationId, String departmentId, String categoryId, Integer page, Integer limit);

}
