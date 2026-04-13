package com.demo.inmar.service.impl;

import com.demo.inmar.exceptions.LocationNotFoundException;
import com.demo.inmar.models.Location;
import com.demo.inmar.models.dto.LocationDTO;
import com.demo.inmar.models.entity.LocationEntity;
import com.demo.inmar.repository.LocationRepository;
import com.demo.inmar.service.LocationsService;
import com.demo.inmar.utils.ServiceUtils;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class LocationsServiceImpl implements LocationsService {

    private final LocationRepository locationRepository;

    public LocationsServiceImpl(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }


    @Override
    public LocationDTO createLocation(Location location) {
        log.debug("Attempt to make database entry for location: {}", location);
        LocationEntity toSaveEntity = new LocationEntity();
        toSaveEntity.setLocationId(ServiceUtils.guidGenerator());
        toSaveEntity.setLocationCode(location.getCode());
        toSaveEntity.setLocationDescription(location.getDescription());

        LocationEntity savedEntity = locationRepository.save(toSaveEntity);
        return LocationDTO.builder()
                .locationId(savedEntity.getLocationId())
                .locationCode(savedEntity.getLocationCode())
                .locationDescription(savedEntity.getLocationDescription())
                .locationCreatedBy(savedEntity.getCreatedBy())
                .build();
    }

    @Override
    public void deleteLocation(String locationId) {
        log.debug("Attempt to delete location using locationId: {}", locationId);
        Optional<LocationEntity> location = locationRepository.findByLocationId(locationId);
        location.ifPresentOrElse(locationEntity -> locationRepository.deleteByLocationId(locationId), () -> {
            throw new LocationNotFoundException(locationId);
        });

    }

    @Override
    public LocationDTO getLocation(String locationId) {
        log.debug("Attempt to get location using locationId: {}", locationId);

        return locationRepository.findByLocationId(locationId)
                .map(entity -> LocationDTO.builder()
                        .locationId(entity.getLocationId())
                        .locationCode(entity.getLocationCode())
                        .locationDescription(entity.getLocationDescription())
                        .build())
                .orElseThrow(() -> new LocationNotFoundException(locationId));
    }

    @Override
    public List<LocationDTO> listLocations(Integer page, Integer limit) {
        try {
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<LocationEntity> locationEntities = locationRepository.findAll(pageable);

            return locationEntities.getContent()
                    .stream()
                    .map(locationEntity -> LocationDTO.builder()
                            .locationId(locationEntity.getLocationId())
                            .locationCode(locationEntity.getLocationCode())
                            .locationDescription(locationEntity.getLocationDescription())
                            .build())
                    .toList();

        } catch (Exception e) {
            log.error("Unable to fetch location records for page: {}, limit: {}", page, limit);
            throw e;
        }
    }

    @Override
    @Transactional
    public LocationDTO updateLocation(String locationId, Location location) {
        log.debug("Attempt to update locationId: {} with location: {}", locationId, location);

        LocationEntity existingRecord = locationRepository.findByLocationId(locationId)
                .orElseThrow(() -> new LocationNotFoundException(locationId));

        existingRecord.setLocationCode(location.getCode());
        existingRecord.setLocationDescription(location.getDescription());
        existingRecord.setUpdatedDateTime(new Date());

        return LocationDTO.builder()
                .locationId(existingRecord.getLocationId())
                .locationCode(existingRecord.getLocationCode())
                .locationDescription(existingRecord.getLocationDescription())
                .build();
    }
}
