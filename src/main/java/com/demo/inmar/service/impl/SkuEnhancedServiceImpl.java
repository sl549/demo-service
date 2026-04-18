package com.demo.inmar.service.impl;

import com.demo.inmar.models.ListSkuUsingSubCategory200Response;
import com.demo.inmar.models.SkuMetaData;
import com.demo.inmar.models.entity.SkuEnhanced;
import com.demo.inmar.repository.SkuEnhancedRepo;
import com.demo.inmar.service.SkuEnhancedService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkuEnhancedServiceImpl implements SkuEnhancedService {

    private final SkuEnhancedRepo skuEnhancedRepo;

    public SkuEnhancedServiceImpl(SkuEnhancedRepo skuEnhancedRepo) {
        this.skuEnhancedRepo = skuEnhancedRepo;
    }

    @Override
    public ListSkuUsingSubCategory200Response listSkuValuesUsingMetaData(String location, String department, String category) {

        ListSkuUsingSubCategory200Response response = null;

        List<SkuEnhanced> dbRecords = skuEnhancedRepo.findAllBylocationAndDepartment(location, department);
        List<SkuEnhanced> dbRecordsAll = skuEnhancedRepo.findAllByLocation(location);

        //http://localhost:8080/api/v1/skus/summary?location=Center&department=Food

        // 1. Location is passed, if department (opt) is passed in return filtered
        // 2. dept is not only frozen

        /*
        Deli and Foodservice
Floral
Deli and Foodservice
Frozen
Grocery
GM
GM
GM
Seafood
Seafood
Seafood
Seafood
Bakery
Deli and Foodservice
Floral
Deli and Foodservice
Frozen
Frozen
Frozen
Frozen
Frozen
Frozen
Frozen
Dairy
Dairy
Dairy
         */

        List<SkuMetaData> onlyLocation = dbRecordsAll.stream()
                .filter(record -> record.getDepartment().toLowerCase().contains(department.toLowerCase()))
                .map(record -> {
                    SkuMetaData resData = new SkuMetaData();
                    resData.setLocation(record.getLocation());
                    resData.setDepartment(record.getDepartment());
                    return resData;
                }).toList();


//        List<SkuMetaData> metaData = dbRecords
//                .stream().map(record -> {
//                    SkuMetaData resData = new SkuMetaData();
//                    resData.setLocation(record.getLocation());
//                    resData.setDepartment(record.getDepartment());
//                    return resData;
//                }).toList().stream().filter()


//        List<SkuMetaData> metaData = new ArrayList<>();
//        dbRecords.forEach(dbRecord -> {
//            SkuMetaData metaData1 = new SkuMetaData();
//            metaData1.setLocation(dbRecord.getLocation());
//            metaData1.setDepartment(dbRecord.getDepartment());
//            metaData.add(metaData1);
//        });

        response = new ListSkuUsingSubCategory200Response();
        response.setData(onlyLocation);

        return response;

    }
}
