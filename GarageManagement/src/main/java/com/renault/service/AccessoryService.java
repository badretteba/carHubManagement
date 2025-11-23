package com.renault.service;

import com.renault.domain.Accessory;
import com.renault.repository.AccessoryRepository;
import com.renault.service.dto.AccessoryDTO;
import com.renault.service.mapper.AccessoryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.renault.domain.Accessory}.
 */
@Service
@Transactional
public class AccessoryService {

    private static final Logger LOG = LoggerFactory.getLogger(AccessoryService.class);

    private final AccessoryRepository accessoryRepository;

    private final AccessoryMapper accessoryMapper;

    public AccessoryService(AccessoryRepository accessoryRepository, AccessoryMapper accessoryMapper) {
        this.accessoryRepository = accessoryRepository;
        this.accessoryMapper = accessoryMapper;
    }

    /**
     * Save a accessory.
     *
     * @param accessoryDTO the entity to save.
     * @return the persisted entity.
     */
    public AccessoryDTO save(AccessoryDTO accessoryDTO) {
        LOG.debug("Request to save Accessory : {}", accessoryDTO);
        Accessory accessory = accessoryMapper.toEntity(accessoryDTO);
        accessory = accessoryRepository.save(accessory);
        return accessoryMapper.toDto(accessory);
    }

    /**
     * Update a accessory.
     *
     * @param accessoryDTO the entity to save.
     * @return the persisted entity.
     */
    public AccessoryDTO update(AccessoryDTO accessoryDTO) {
        LOG.debug("Request to update Accessory : {}", accessoryDTO);
        Accessory accessory = accessoryMapper.toEntity(accessoryDTO);
        accessory = accessoryRepository.save(accessory);
        return accessoryMapper.toDto(accessory);
    }

    /**
     * Partially update a accessory.
     *
     * @param accessoryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AccessoryDTO> partialUpdate(AccessoryDTO accessoryDTO) {
        LOG.debug("Request to partially update Accessory : {}", accessoryDTO);

        return accessoryRepository
            .findById(accessoryDTO.getId())
            .map(existingAccessory -> {
                accessoryMapper.partialUpdate(existingAccessory, accessoryDTO);

                return existingAccessory;
            })
            .map(accessoryRepository::save)
            .map(accessoryMapper::toDto);
    }

    /**
     * Get all the accessories.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<AccessoryDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Accessories");
        return accessoryRepository.findAll(pageable).map(accessoryMapper::toDto);
    }

    /**
     * Get one accessory by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AccessoryDTO> findOne(Long id) {
        LOG.debug("Request to get Accessory : {}", id);
        return accessoryRepository.findById(id).map(accessoryMapper::toDto);
    }

    /**
     * Delete the accessory by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Accessory : {}", id);
        accessoryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<AccessoryDTO> findByVehicleId(Long vehicleId, Pageable pageable) {
        LOG.debug("Request to get Accessories for Vehicle : {}", vehicleId);
        return accessoryRepository.findByVehicleId(vehicleId, pageable)
            .map(accessoryMapper::toDto);
    }
}
