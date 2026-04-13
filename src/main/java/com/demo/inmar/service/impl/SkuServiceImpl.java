package com.demo.inmar.service.impl;

import com.demo.inmar.models.dto.SkuDTO;
import com.demo.inmar.models.entity.SkuEntity;
import com.demo.inmar.repository.SkuRepository;
import com.demo.inmar.service.SkuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class SkuServiceImpl implements SkuService {

    private final SkuRepository skuRepository;

    public SkuServiceImpl(SkuRepository skuRepository) {
        this.skuRepository = skuRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkuDTO> listSkuBySubCategoryId(String subCategoryId, Integer page, Integer limit) {
        try {
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<SkuEntity> skuEntities = skuRepository.findBySubcategory_SubcategoryId(subCategoryId, pageable);

            return skuEntities.getContent()
                    .stream()
                    .map(skuEntity -> SkuDTO.builder()
                            .skuId(String.valueOf(skuEntity.getSkuId()))
                            .skuName(skuEntity.getSkuName())
                            .skuDescription(skuEntity.getSkuDesc())
                            .locationId(skuEntity.getLocation().getLocationId())
                            .departmentId(skuEntity.getDepartment().getDepartmentId())
                            .categoryId(skuEntity.getCategory().getCategoryId())
                            .subCategoryId(skuEntity.getSubcategory().getSubcategoryId())
                            .build())
                    .toList();

        } catch (Exception e) {
            log.error("Unable to fetch sku records for categoryId: {}, page: {}, limit: {}", subCategoryId, page, limit);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkuDTO> listSkuByMetaData(String locationId, String departmentId, String categoryId, String subcategoryId) {
        log.debug("Fetch sku records for locationId: {}, departmentId: {}, categoryId: {}, subcategoryId: {}", locationId, departmentId, categoryId, subcategoryId);

        List<SkuEntity> skuEntities = skuRepository.findByLocation_LocationIdAndDepartment_DepartmentIdAndCategory_CategoryIdAndSubcategory_SubcategoryId(locationId, departmentId, categoryId, subcategoryId);

        return skuEntities.stream()
                .map(skuEntity -> SkuDTO.builder()
                        .skuId(String.valueOf(skuEntity.getSkuId()))
                        .skuName(skuEntity.getSkuName())
                        .skuDescription(skuEntity.getSkuDesc())
                        .locationId(skuEntity.getLocation().getLocationId())
                        .departmentId(skuEntity.getDepartment().getDepartmentId())
                        .categoryId(skuEntity.getCategory().getCategoryId())
                        .subCategoryId(skuEntity.getSubcategory().getSubcategoryId())
                        .build())
                .toList();
    }
}
