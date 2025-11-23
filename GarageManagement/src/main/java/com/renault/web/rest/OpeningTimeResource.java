package com.renault.web.rest;

import com.renault.repository.OpeningTimeRepository;
import com.renault.service.OpeningTimeService;
import com.renault.service.dto.OpeningTimeDTO;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.renault.domain.OpeningTime}.
 */
@RestController
@RequestMapping("/api/opening-times")
public class OpeningTimeResource {

    private static final Logger LOG = LoggerFactory.getLogger(OpeningTimeResource.class);

    private static final String ENTITY_NAME = "carHubManagementApiOpeningTime";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final OpeningTimeService openingTimeService;

    private final OpeningTimeRepository openingTimeRepository;

    public OpeningTimeResource(OpeningTimeService openingTimeService, OpeningTimeRepository openingTimeRepository) {
        this.openingTimeService = openingTimeService;
        this.openingTimeRepository = openingTimeRepository;
    }

    /**
     * {@code POST  /opening-times} : Create a new openingTime.
     *
     * @param openingTimeDTO the openingTimeDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new openingTimeDTO, or with status {@code 400 (Bad Request)} if the openingTime has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<OpeningTimeDTO> createOpeningTime(@Valid @RequestBody OpeningTimeDTO openingTimeDTO) throws URISyntaxException {
        LOG.debug("REST request to save OpeningTime : {}", openingTimeDTO);
        if (openingTimeDTO.getId() != null) {
            throw new BadRequestAlertException("A new openingTime cannot already have an ID", ENTITY_NAME, "idexists");
        }
        openingTimeDTO = openingTimeService.save(openingTimeDTO);
        return ResponseEntity.created(new URI("/api/opening-times/" + openingTimeDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, openingTimeDTO.getId().toString()))
            .body(openingTimeDTO);
    }

    /**
     * {@code PUT  /opening-times/:id} : Updates an existing openingTime.
     *
     * @param id the id of the openingTimeDTO to save.
     * @param openingTimeDTO the openingTimeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated openingTimeDTO,
     * or with status {@code 400 (Bad Request)} if the openingTimeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the openingTimeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<OpeningTimeDTO> updateOpeningTime(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody OpeningTimeDTO openingTimeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update OpeningTime : {}, {}", id, openingTimeDTO);
        if (openingTimeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, openingTimeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!openingTimeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        openingTimeDTO = openingTimeService.update(openingTimeDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, openingTimeDTO.getId().toString()))
            .body(openingTimeDTO);
    }

    /**
     * {@code PATCH  /opening-times/:id} : Partial updates given fields of an existing openingTime, field will ignore if it is null
     *
     * @param id the id of the openingTimeDTO to save.
     * @param openingTimeDTO the openingTimeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated openingTimeDTO,
     * or with status {@code 400 (Bad Request)} if the openingTimeDTO is not valid,
     * or with status {@code 404 (Not Found)} if the openingTimeDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the openingTimeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<OpeningTimeDTO> partialUpdateOpeningTime(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody OpeningTimeDTO openingTimeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update OpeningTime partially : {}, {}", id, openingTimeDTO);
        if (openingTimeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, openingTimeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!openingTimeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<OpeningTimeDTO> result = openingTimeService.partialUpdate(openingTimeDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, openingTimeDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /opening-times} : get all the openingTimes.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of openingTimes in body.
     */
    @GetMapping("")
    public List<OpeningTimeDTO> getAllOpeningTimes() {
        LOG.debug("REST request to get all OpeningTimes");
        return openingTimeService.findAll();
    }

    /**
     * {@code GET  /opening-times/:id} : get the "id" openingTime.
     *
     * @param id the id of the openingTimeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the openingTimeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OpeningTimeDTO> getOpeningTime(@PathVariable("id") Long id) {
        LOG.debug("REST request to get OpeningTime : {}", id);
        Optional<OpeningTimeDTO> openingTimeDTO = openingTimeService.findOne(id);
        return ResponseUtil.wrapOrNotFound(openingTimeDTO);
    }

    /**
     * {@code DELETE  /opening-times/:id} : delete the "id" openingTime.
     *
     * @param id the id of the openingTimeDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOpeningTime(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete OpeningTime : {}", id);
        openingTimeService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
