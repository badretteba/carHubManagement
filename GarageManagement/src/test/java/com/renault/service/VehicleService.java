package com.renault.service;

import com.renault.domain.Vehicle;
import com.renault.repository.GarageRepository;
import com.renault.repository.VehicleRepository;
import com.renault.service.dto.VehicleDTO;
import com.renault.service.mapper.VehicleMapper;
import java.util.Optional;

import com.renault.service.publisher.VehicleEventPublisher;
import com.renault.web.rest.errors.BadRequestAlertException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.renault.domain.Vehicle}.
 */
@Service
@Transactional
public class VehicleService {

    private static final Logger LOG = LoggerFactory.getLogger(VehicleService.class);
    private static final int MAX_VEHICLES_PER_GARAGE = 50;

    private final VehicleRepository vehicleRepository;

    private final VehicleMapper vehicleMapper;

    private final GarageRepository garageRepository;

    private final VehicleEventPublisher vehicleEventPublisher;

    public VehicleService(VehicleRepository vehicleRepository, VehicleMapper vehicleMapper, GarageRepository garageRepository, VehicleEventPublisher vehicleEventPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
        this.garageRepository = garageRepository;
        this.vehicleEventPublisher = vehicleEventPublisher;
    }

    /**
     * Save a vehicle.
     *
     * @param vehicleDTO the entity to save.
     * @return the persisted entity.
     */
    public VehicleDTO save(VehicleDTO vehicleDTO) {
        LOG.debug("Request to save Vehicle : {}", vehicleDTO);
        if (vehicleDTO.getGarageId() != null) {
            garageRepository.findById(vehicleDTO.getGarageId()).ifPresent(garage -> {
                int currentVehicleCount = garage.getVehicles().size();
                if (currentVehicleCount >= MAX_VEHICLES_PER_GARAGE) {
                    throw new BadRequestAlertException(
                        "Garage has reached the maximum vehicle capacity of " + MAX_VEHICLES_PER_GARAGE,
                        "vehicleManagement",
                        "garagemaxcapacity"
                    );
                }
            });
        }
        Vehicle vehicle = vehicleMapper.toEntity(vehicleDTO);
        vehicle = vehicleRepository.save(vehicle);
        VehicleDTO savedVehicleDto = vehicleMapper.toDto(vehicle);
        vehicleEventPublisher.publishVehicleCreatedEvent(savedVehicleDto);
        return savedVehicleDto;
    }

    /**
     * Update a vehicle.
     *
     * @param vehicleDTO the entity to save.
     * @return the persisted entity.
     */
    public VehicleDTO update(VehicleDTO vehicleDTO) {
        LOG.debug("Request to update Vehicle : {}", vehicleDTO);
        Vehicle vehicle = vehicleMapper.toEntity(vehicleDTO);
        vehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toDto(vehicle);
    }

    /**
     * Partially update a vehicle.
     *
     * @param vehicleDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<VehicleDTO> partialUpdate(VehicleDTO vehicleDTO) {
        LOG.debug("Request to partially update Vehicle : {}", vehicleDTO);

        return vehicleRepository
            .findById(vehicleDTO.getId())
            .map(existingVehicle -> {
                vehicleMapper.partialUpdate(existingVehicle, vehicleDTO);

                return existingVehicle;
            })
            .map(vehicleRepository::save)
            .map(vehicleMapper::toDto);
    }

    /**
     * Get all the vehicles.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<VehicleDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Vehicles");
        return vehicleRepository.findAll(pageable).map(vehicleMapper::toDto);
    }

    /**
     * Get one vehicle by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<VehicleDTO> findOne(Long id) {
        LOG.debug("Request to get Vehicle : {}", id);
        return vehicleRepository.findById(id).map(vehicleMapper::toDto);
    }

    /**
     * Delete the vehicle by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Vehicle : {}", id);
        vehicleRepository.deleteById(id);
    }
}
