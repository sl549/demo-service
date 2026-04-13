package com.demo.inmar.controller.v1;

import com.demo.inmar.apis.SkuApi;
import com.demo.inmar.models.ListSkuUsingSubCategory200Response;
import com.demo.inmar.models.ListSkuUsingSubCategoryDetails200Response;
import com.demo.inmar.models.SkuMetaData;
import com.demo.inmar.models.dto.SkuDTO;
import com.demo.inmar.service.SkuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class SkuController implements SkuApi {

    private final SkuService skuService;

    public SkuController(SkuService skuService) {
        this.skuService = skuService;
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
}
