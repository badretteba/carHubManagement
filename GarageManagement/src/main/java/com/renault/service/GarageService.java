package com.renault.service;

import com.renault.domain.Garage;
import com.renault.repository.GarageRepository;
import com.renault.service.dto.GarageDTO;
import com.renault.service.dto.OpeningTimeDTO;
import com.renault.service.mapper.GarageMapper;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.renault.domain.Garage}.
 */
@Service
@Transactional
public class GarageService {

    private static final Logger LOG = LoggerFactory.getLogger(GarageService.class);

    private final GarageRepository garageRepository;

    private final GarageMapper garageMapper;

    private final OpeningTimeService openingTimeService;

    public GarageService(GarageRepository garageRepository, GarageMapper garageMapper, OpeningTimeService openingTimeService) {
        this.garageRepository = garageRepository;
        this.garageMapper = garageMapper;
        this.openingTimeService = openingTimeService;
    }

    /**
     * Save a garage.
     *
     * @param garageDTO the entity to save.
     * @return the persisted entity.
     */
    public GarageDTO save(GarageDTO garageDTO) {
        LOG.debug("Request to save Garage : {}", garageDTO);
        Garage garage = garageMapper.toEntity(garageDTO);
        garage = garageRepository.save(garage);
        if (garageDTO.getOpeningTimes() != null) {
            for (OpeningTimeDTO ot : garageDTO.getOpeningTimes()) {
                ot.setGarageId(garage.getId());
                openingTimeService.save(ot);
            }
        }

        return garageMapper.toDto(garage);
    }

    /**
     * Update a garage.
     *
     * @param garageDTO the entity to save.
     * @return the persisted entity.
     */
    public GarageDTO update(GarageDTO garageDTO) {
        LOG.debug("Request to update Garage : {}", garageDTO);
        Garage garage = garageMapper.toEntity(garageDTO);
        garage = garageRepository.save(garage);
        return garageMapper.toDto(garage);
    }

    /**
     * Partially update a garage.
     *
     * @param garageDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GarageDTO> partialUpdate(GarageDTO garageDTO) {
        LOG.debug("Request to partially update Garage : {}", garageDTO);

        return garageRepository
            .findById(garageDTO.getId())
            .map(existingGarage -> {
                garageMapper.partialUpdate(existingGarage, garageDTO);

                return existingGarage;
            })
            .map(garageRepository::save)
            .map(garageMapper::toDto);
    }

    /**
     * Get all the garages.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GarageDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Garages");
        return garageRepository.findAll(pageable).map(garageMapper::toDto);
    }

    /**
     * Get one garage by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GarageDTO> findOne(Long id) {
        LOG.debug("Request to get Garage : {}", id);
        return garageRepository.findById(id).map(garageMapper::toDto);
    }

    /**
     * Delete the garage by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Garage : {}", id);
        garageRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<GarageDTO> searchGarages(String brand, String accessoryName) {
        LOG.debug("Request to search Garages by brand: {} and accessoryName: {}", brand, accessoryName);
        return garageRepository.searchGarages(brand, accessoryName)
            .stream()
            .map(garageMapper::toDto)
            .toList();
    }

}
