package com.demo.inmar.service;

import com.demo.inmar.models.Category;
import com.demo.inmar.models.dto.CategoryDTO;

import java.util.List;

public interface CategoryService {

    CategoryDTO createCategory(String locationId, String departmentId, Category category);

    CategoryDTO getCategory(String locationId, String departmentId, String categoryId);

    CategoryDTO updateCategory(String locationId, String departmentId, String categoryId, Category category);

    void deleteCategory(String locationId, String departmentId, String categoryId);

    List<CategoryDTO> listCategories(String locationId, String departmentId, Integer page, Integer limit);

}
