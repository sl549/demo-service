package com.demo.inmar.controller.v1;

import com.demo.inmar.apis.SkuApi;
import com.demo.inmar.models.ListSkuUsingSubCategory200Response;
import com.demo.inmar.models.ListSkuUsingSubCategoryDetails200Response;
import com.demo.inmar.models.SkuMetaData;
import com.demo.inmar.models.dto.SkuDTO;
import com.demo.inmar.service.SkuEnhancedService;
import com.demo.inmar.service.SkuService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class SkuController implements SkuApi {

    private final SkuService skuService;
    private final SkuEnhancedService skuEnhancedService;

    public SkuController(SkuService skuService, SkuEnhancedService skuEnhancedService) {
        this.skuService = skuService;
        this.skuEnhancedService = skuEnhancedService;
    }

    @Override
    public ResponseEntity<ListSkuUsingSubCategory200Response> listSkuUsingSubCategory(String subcategoryId, Integer page, Integer limit) {
        log.info("listSkuUsingSubCategory-INIT: subcategoryId: {}, page: {}, limit: {}", subcategoryId, page, limit);
        List<SkuDTO> skuDTOS = skuService.listSkuBySubCategoryId(subcategoryId, page, limit);
        List<SkuMetaData> skuMetaDataList = skuDTOS.stream()
                .map(dto -> new SkuMetaData()
                        .sku(Long.valueOf(dto.getSkuId()))
                        .name(dto.getSkuName())
                        .location(dto.getLocationId())
                        .department(dto.getDepartmentId())
                        .category(dto.getCategoryId())
                        .subCategory(dto.getSubCategoryId()))
                .toList();
        ListSkuUsingSubCategory200Response response = new ListSkuUsingSubCategory200Response()
                .data(skuMetaDataList)
                .page(page)
                .limit(limit);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ListSkuUsingSubCategoryDetails200Response> listSkuUsingSubCategoryDetails(String categoryId, Integer page, Integer limit) {
        return new ResponseEntity<>(HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    public ResponseEntity<ListSkuUsingSubCategory200Response> listSkuUsingSubCategoryUsingMetaData(String locationId, String departmentId, String categoryId, String subcategoryId) {
        log.info("listSkuUsingSubCategoryUsingMetaData-INIT: locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);
        List<SkuDTO> skuDTOS = skuService.listSkuByMetaData(locationId, departmentId, categoryId, subcategoryId);
        List<SkuMetaData> skuMetaDataList = skuDTOS.stream()
                .map(dto -> new SkuMetaData()
                        .sku(Long.valueOf(dto.getSkuId()))
                        .name(dto.getSkuName())
                        .location(dto.getLocationId())
                        .department(dto.getDepartmentId())
                        .category(dto.getCategoryId())
                        .subCategory(dto.getSubCategoryId()))
                .toList();
        ListSkuUsingSubCategory200Response response = new ListSkuUsingSubCategory200Response()
                .data(skuMetaDataList);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ListSkuUsingSubCategoryDetails200Response> listSkuUsingSubCategoryUsingMetaDataDetails(String locationId, String departmentId, String categoryId, String subcategoryId) {
        return new ResponseEntity<>(HttpStatus.NOT_IMPLEMENTED);
    }


    //GET /api/v1/skus/summary?location=Center&department=Frozen&groupBy=category

    @GetMapping("/api/v1/skus/summary")
    public ResponseEntity<ListSkuUsingSubCategory200Response> listSkuValuesUsingMetaData(@Parameter(name = "location", in = ParameterIn.QUERY) String location,
                                                                                         @Parameter(name = "department", in = ParameterIn.QUERY)  String department,
                                                                                         @Parameter(name = "groupBy", in = ParameterIn.QUERY)  String category) {
        log.info("listSkuValuesUsingMetaData-INIT: Lies sku vaues");
        try {
            ListSkuUsingSubCategory200Response response = skuEnhancedService.listSkuValuesUsingMetaData(location, department, category);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error while processing");

            ListSkuUsingSubCategory200Response errorRsponse = new ListSkuUsingSubCategory200Response();
            return new ResponseEntity<>(errorRsponse, HttpStatus.BAD_REQUEST);
        }

    }
}
