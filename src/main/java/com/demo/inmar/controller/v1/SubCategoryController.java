package com.demo.inmar.controller.v1;

import com.demo.inmar.apis.SubcategoriesApi;
import com.demo.inmar.models.ListSubcategories200Response;
import com.demo.inmar.models.Subcategory;
import com.demo.inmar.models.dto.SubCategoryDTO;
import com.demo.inmar.service.SubCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class SubCategoryController implements SubcategoriesApi {

    private final SubCategoryService subCategoryService;

    public SubCategoryController(SubCategoryService subCategoryService) {
        this.subCategoryService = subCategoryService;
    }

    @Override
    public ResponseEntity<Subcategory> createSubcategory(String locationId, String departmentId, String categoryId, Subcategory subcategory) {
        log.info("createSubcategory-INIT: locationId: {}, departmentId: {}, categoryId: {}, payload: {}", locationId, departmentId, categoryId, subcategory);
        SubCategoryDTO subCategoryDTO = subCategoryService.createSubCategory(locationId, departmentId, categoryId, subcategory);
        Subcategory response = new Subcategory()
                .id(subCategoryDTO.getSubCategoryId())
                .code(subCategoryDTO.getSubCategoryCode())
                .description(subCategoryDTO.getSubCategoryDescription());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Void> deleteSubcategory(String locationId, String departmentId, String categoryId, String subcategoryId) {
        log.info("deleteSubcategory-INIT: locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);
        subCategoryService.deleteSubCategory(locationId, departmentId, categoryId, subcategoryId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Override
    public ResponseEntity<Subcategory> getSubcategory(String locationId, String departmentId, String categoryId, String subcategoryId) {
        log.info("getSubcategory-INIT: locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);
        SubCategoryDTO subCategoryDTO = subCategoryService.getSubCategory(locationId, departmentId, categoryId, subcategoryId);
        Subcategory response = new Subcategory()
                .id(subCategoryDTO.getSubCategoryId())
                .code(subCategoryDTO.getSubCategoryCode())
                .description(subCategoryDTO.getSubCategoryDescription());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ListSubcategories200Response> listSubcategories(String locationId, String departmentId, String categoryId, Integer page, Integer limit) {
        log.info("listSubcategories-INIT: locationId: {}, departmentId: {}, categoryId: {}, page: {}, limit: {}", locationId, departmentId, categoryId, page, limit);
        List<SubCategoryDTO> subCategoryDTOS = subCategoryService.listSubCategories(locationId, departmentId, categoryId, page, limit);
        List<Subcategory> subcategories = subCategoryDTOS.stream()
                .map(dto -> new Subcategory()
                        .id(dto.getSubCategoryId())
                        .code(dto.getSubCategoryCode())
                        .description(dto.getSubCategoryDescription()))
                .toList();
        ListSubcategories200Response response = new ListSubcategories200Response()
                .data(subcategories)
                .page(page)
                .limit(limit);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Subcategory> updateSubcategory(String locationId, String departmentId, String categoryId, String subcategoryId, Subcategory subcategory) {
        log.info("updateSubcategory-INIT: locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}, updatePayload: {}", locationId, departmentId, categoryId, subcategoryId, subcategory);
        SubCategoryDTO subCategoryDTO = subCategoryService.updateSubCategory(locationId, departmentId, categoryId, subcategoryId, subcategory);
        Subcategory response = new Subcategory()
                .id(subCategoryDTO.getSubCategoryId())
                .code(subCategoryDTO.getSubCategoryCode())
                .description(subCategoryDTO.getSubCategoryDescription());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
