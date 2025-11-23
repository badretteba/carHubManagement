package com.renault.web.rest;

import com.renault.repository.GarageRepository;
import com.renault.service.GarageService;
import com.renault.service.dto.GarageDTO;
import com.renault.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.renault.domain.Garage}.
 */
@RestController
@RequestMapping("/api/garages")
public class GarageResource {

    private static final Logger LOG = LoggerFactory.getLogger(GarageResource.class);

    private static final String ENTITY_NAME = "carHubManagementApiGarage";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GarageService garageService;

    private final GarageRepository garageRepository;

    public GarageResource(GarageService garageService, GarageRepository garageRepository) {
        this.garageService = garageService;
        this.garageRepository = garageRepository;
    }

    /**
     * {@code POST  /garages} : Create a new garage.
     *
     * @param garageDTO the garageDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new garageDTO, or with status {@code 400 (Bad Request)} if the garage has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<GarageDTO> createGarage(@Valid @RequestBody GarageDTO garageDTO) throws URISyntaxException {
        LOG.debug("REST request to save Garage : {}", garageDTO);
        if (garageDTO.getId() != null) {
            throw new BadRequestAlertException("A new garage cannot already have an ID", ENTITY_NAME, "idexists");
        }
        garageDTO = garageService.save(garageDTO);
        return ResponseEntity.created(new URI("/api/garages/" + garageDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, garageDTO.getId().toString()))
            .body(garageDTO);
    }

    /**
     * {@code PUT  /garages/:id} : Updates an existing garage.
     *
     * @param id the id of the garageDTO to save.
     * @param garageDTO the garageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated garageDTO,
     * or with status {@code 400 (Bad Request)} if the garageDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the garageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GarageDTO> updateGarage(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GarageDTO garageDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Garage : {}, {}", id, garageDTO);
        if (garageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, garageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!garageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        garageDTO = garageService.update(garageDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, garageDTO.getId().toString()))
            .body(garageDTO);
    }

    /**
     * {@code PATCH  /garages/:id} : Partial updates given fields of an existing garage, field will ignore if it is null
     *
     * @param id the id of the garageDTO to save.
     * @param garageDTO the garageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated garageDTO,
     * or with status {@code 400 (Bad Request)} if the garageDTO is not valid,
     * or with status {@code 404 (Not Found)} if the garageDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the garageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GarageDTO> partialUpdateGarage(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GarageDTO garageDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Garage partially : {}, {}", id, garageDTO);
        if (garageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, garageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!garageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GarageDTO> result = garageService.partialUpdate(garageDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, garageDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /garages} : get all the garages.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of garages in body.
     */
    @GetMapping("")
    public ResponseEntity<List<GarageDTO>> getAllGarages(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of Garages");
        Page<GarageDTO> page = garageService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /garages/:id} : get the "id" garage.
     *
     * @param id the id of the garageDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the garageDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GarageDTO> getGarage(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Garage : {}", id);
        Optional<GarageDTO> garageDTO = garageService.findOne(id);
        return ResponseUtil.wrapOrNotFound(garageDTO);
    }

    /**
     * {@code DELETE  /garages/:id} : delete the "id" garage.
     *
     * @param id the id of the garageDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGarage(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Garage : {}", id);
        garageService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<GarageDTO>> searchGarages(
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) String accessoryName) {
        LOG.debug("REST request to search Garages with brand: {} and accessoryName: {}", brand, accessoryName);
        List<GarageDTO> garages = garageService.searchGarages(brand, accessoryName);
        return ResponseEntity.ok().body(garages);
    }
}
