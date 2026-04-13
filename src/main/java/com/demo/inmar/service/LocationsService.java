package com.demo.inmar.service;

import com.demo.inmar.models.Location;
import com.demo.inmar.models.dto.LocationDTO;

import java.util.List;

public interface LocationsService {

    LocationDTO createLocation(Location location);

    LocationDTO getLocation(String locationId);

    LocationDTO updateLocation(String locationId, Location location);

    void deleteLocation(String locationId);

    List<LocationDTO> listLocations(Integer page, Integer limit);

}
