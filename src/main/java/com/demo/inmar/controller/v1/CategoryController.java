package com.demo.inmar.controller.v1;

import com.demo.inmar.apis.CategoriesApi;
import com.demo.inmar.models.Category;
import com.demo.inmar.models.ListCategories200Response;
import com.demo.inmar.models.dto.CategoryDTO;
import com.demo.inmar.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class CategoryController implements CategoriesApi {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public ResponseEntity<Category> createCategory(String locationId, String departmentId, Category category) {
        log.info("createCategory-INIT: locationId: {}, departmentId: {}, payload: {}", locationId, departmentId, category);
        CategoryDTO categoryDTO = categoryService.createCategory(locationId, departmentId, category);
        Category response = new Category()
                .id(categoryDTO.getCategoryId())
                .code(categoryDTO.getCategoryCode())
                .description(categoryDTO.getCategoryDescription());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Void> deleteCategory(String locationId, String departmentId, String categoryId) {
        log.info("deleteCategory-INIT: locationId: {}, departmentId: {}, categoryId: {}", locationId, departmentId, categoryId);
        categoryService.deleteCategory(locationId, departmentId, categoryId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Override
    public ResponseEntity<Category> getCategory(String locationId, String departmentId, String categoryId) {
        log.info("getCategory-INIT: locationId: {}, departmentId: {}, categoryId: {}", locationId, departmentId, categoryId);
        CategoryDTO categoryDTO = categoryService.getCategory(locationId, departmentId, categoryId);
        Category response = new Category()
                .id(categoryDTO.getCategoryId())
                .code(categoryDTO.getCategoryCode())
                .description(categoryDTO.getCategoryDescription());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ListCategories200Response> listCategories(String locationId, String departmentId, Integer page, Integer limit) {
        log.info("listCategories-INIT: locationId: {}, departmentId: {}, page: {}, limit: {}", locationId, departmentId, page, limit);
        List<CategoryDTO> categoryDTOS = categoryService.listCategories(locationId, departmentId, page, limit);
        List<Category> categories = categoryDTOS.stream()
                .map(dto -> new Category()
                        .id(dto.getCategoryId())
                        .code(dto.getCategoryCode())
                        .description(dto.getCategoryDescription()))
                .toList();
        ListCategories200Response response = new ListCategories200Response()
                .data(categories)
                .page(page)
                .limit(limit);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Category> updateCategory(String locationId, String departmentId, String categoryId, Category category) {
        log.info("updateCategory-INIT: locationId: {}, departmentId: {}, categoryId: {}, updatePayload: {}", locationId, departmentId, categoryId, category);
        CategoryDTO categoryDTO = categoryService.updateCategory(locationId, departmentId, categoryId, category);
        Category response = new Category()
                .id(categoryDTO.getCategoryId())
                .code(categoryDTO.getCategoryCode())
                .description(categoryDTO.getCategoryDescription());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
