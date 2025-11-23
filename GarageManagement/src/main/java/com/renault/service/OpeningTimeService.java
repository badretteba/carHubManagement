package com.renault.service;

import com.renault.domain.OpeningTime;
import com.renault.repository.OpeningTimeRepository;
import com.renault.service.dto.OpeningTimeDTO;
import com.renault.service.mapper.OpeningTimeMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.renault.domain.OpeningTime}.
 */
@Service
@Transactional
public class OpeningTimeService {

    private static final Logger LOG = LoggerFactory.getLogger(OpeningTimeService.class);

    private final OpeningTimeRepository openingTimeRepository;

    private final OpeningTimeMapper openingTimeMapper;

    public OpeningTimeService(OpeningTimeRepository openingTimeRepository, OpeningTimeMapper openingTimeMapper) {
        this.openingTimeRepository = openingTimeRepository;
        this.openingTimeMapper = openingTimeMapper;
    }

    /**
     * Save a openingTime.
     *
     * @param openingTimeDTO the entity to save.
     * @return the persisted entity.
     */
    public OpeningTimeDTO save(OpeningTimeDTO openingTimeDTO) {
        LOG.debug("Request to save OpeningTime : {}", openingTimeDTO);
        OpeningTime openingTime = openingTimeMapper.toEntity(openingTimeDTO);
        openingTime = openingTimeRepository.save(openingTime);
        return openingTimeMapper.toDto(openingTime);
    }

    /**
     * Update a openingTime.
     *
     * @param openingTimeDTO the entity to save.
     * @return the persisted entity.
     */
    public OpeningTimeDTO update(OpeningTimeDTO openingTimeDTO) {
        LOG.debug("Request to update OpeningTime : {}", openingTimeDTO);
        OpeningTime openingTime = openingTimeMapper.toEntity(openingTimeDTO);
        openingTime = openingTimeRepository.save(openingTime);
        return openingTimeMapper.toDto(openingTime);
    }

    /**
     * Partially update a openingTime.
     *
     * @param openingTimeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OpeningTimeDTO> partialUpdate(OpeningTimeDTO openingTimeDTO) {
        LOG.debug("Request to partially update OpeningTime : {}", openingTimeDTO);

        return openingTimeRepository
            .findById(openingTimeDTO.getId())
            .map(existingOpeningTime -> {
                openingTimeMapper.partialUpdate(existingOpeningTime, openingTimeDTO);

                return existingOpeningTime;
            })
            .map(openingTimeRepository::save)
            .map(openingTimeMapper::toDto);
    }

    /**
     * Get all the openingTimes.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<OpeningTimeDTO> findAll() {
        LOG.debug("Request to get all OpeningTimes");
        return openingTimeRepository.findAll().stream().map(openingTimeMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one openingTime by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OpeningTimeDTO> findOne(Long id) {
        LOG.debug("Request to get OpeningTime : {}", id);
        return openingTimeRepository.findById(id).map(openingTimeMapper::toDto);
    }

    /**
     * Delete the openingTime by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete OpeningTime : {}", id);
        openingTimeRepository.deleteById(id);
    }
}
