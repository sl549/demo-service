package com.demo.inmar.controller.v1;

import com.demo.inmar.apis.LocationsApi;
import com.demo.inmar.models.ListLocations200Response;
import com.demo.inmar.models.Location;
import com.demo.inmar.models.dto.LocationDTO;
import com.demo.inmar.service.LocationsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;


import java.util.List;

@Slf4j
@RestController
public class LocationsController implements LocationsApi {

    private final LocationsService locationsService;

    public LocationsController(LocationsService locationsService) {
        this.locationsService = locationsService;
    }


    @Override
    public ResponseEntity<Location> createLocation(Location location) {
        log.info("createLocation-INIT: payload: {}", location);
        LocationDTO locationDTO = locationsService.createLocation(location);
        Location response = new Location()
                .code(locationDTO.getLocationCode())
                .id(locationDTO.getLocationId())
                .description(locationDTO.getLocationDescription());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Void> deleteLocation(String locationId) {
        log.info("deleteLocation-INIT: locationId: {}", locationId);
        locationsService.deleteLocation(locationId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Override
    public ResponseEntity<Location> getLocation(String locationId) {
        log.info("getLocation-INIT: locationId: {}", locationId);
        LocationDTO locationDTO = locationsService.getLocation(locationId);
        Location location = new Location()
                .code(locationDTO.getLocationCode())
                .description(locationDTO.getLocationDescription());
        return new ResponseEntity<>(location, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ListLocations200Response> listLocations(Integer page, Integer limit) {
        log.info("listLocations-INIT: page: {}, limit: {}", page, limit);
        List<LocationDTO> locationDTOS = locationsService.listLocations(page, limit);
        List<Location> locations = locationDTOS.stream()
                .map(dto -> new Location()
                        .id(dto.getLocationId())
                        .code(dto.getLocationCode())
                        .description(dto.getLocationDescription()))
                .toList();
        ListLocations200Response response = new ListLocations200Response()
                .data(locations)
                .page(page)
                .limit(limit);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<Location> updateLocation(String locationId, Location location) {
        log.info("updateLocation-INIT: locationId: {}", locationId);
        LocationDTO updatedLocation = locationsService.updateLocation(locationId, location);
        Location response = new Location()
                .code(updatedLocation.getLocationCode())
                .id(updatedLocation.getLocationId())
                .description(updatedLocation.getLocationDescription());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
