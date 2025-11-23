package com.renault.web.rest;

import com.renault.repository.AccessoryRepository;
import com.renault.service.AccessoryService;
import com.renault.service.dto.AccessoryDTO;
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
import org.springdoc.core.annotations.ParameterObject;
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
 * REST controller for managing {@link com.renault.domain.Accessory}.
 */
@RestController
@RequestMapping("/api/accessories")
public class AccessoryResource {

    private static final Logger LOG = LoggerFactory.getLogger(AccessoryResource.class);

    private static final String ENTITY_NAME = "carHubManagementApiAccessory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AccessoryService accessoryService;

    private final AccessoryRepository accessoryRepository;

    public AccessoryResource(AccessoryService accessoryService, AccessoryRepository accessoryRepository) {
        this.accessoryService = accessoryService;
        this.accessoryRepository = accessoryRepository;
    }

    /**
     * {@code POST  /accessories} : Create a new accessory.
     *
     * @param accessoryDTO the accessoryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new accessoryDTO, or with status {@code 400 (Bad Request)} if the accessory has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AccessoryDTO> createAccessory(@Valid @RequestBody AccessoryDTO accessoryDTO) throws URISyntaxException {
        LOG.debug("REST request to save Accessory : {}", accessoryDTO);
        if (accessoryDTO.getId() != null) {
            throw new BadRequestAlertException("A new accessory cannot already have an ID", ENTITY_NAME, "idexists");
        }
        accessoryDTO = accessoryService.save(accessoryDTO);
        return ResponseEntity.created(new URI("/api/accessories/" + accessoryDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, accessoryDTO.getId().toString()))
            .body(accessoryDTO);
    }

    /**
     * {@code PUT  /accessories/:id} : Updates an existing accessory.
     *
     * @param id the id of the accessoryDTO to save.
     * @param accessoryDTO the accessoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated accessoryDTO,
     * or with status {@code 400 (Bad Request)} if the accessoryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the accessoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AccessoryDTO> updateAccessory(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AccessoryDTO accessoryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Accessory : {}, {}", id, accessoryDTO);
        if (accessoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, accessoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!accessoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        accessoryDTO = accessoryService.update(accessoryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, accessoryDTO.getId().toString()))
            .body(accessoryDTO);
    }

    /**
     * {@code PATCH  /accessories/:id} : Partial updates given fields of an existing accessory, field will ignore if it is null
     *
     * @param id the id of the accessoryDTO to save.
     * @param accessoryDTO the accessoryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated accessoryDTO,
     * or with status {@code 400 (Bad Request)} if the accessoryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the accessoryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the accessoryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AccessoryDTO> partialUpdateAccessory(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AccessoryDTO accessoryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Accessory partially : {}, {}", id, accessoryDTO);
        if (accessoryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, accessoryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!accessoryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AccessoryDTO> result = accessoryService.partialUpdate(accessoryDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, accessoryDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /accessories} : get all the accessories.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of accessories in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AccessoryDTO>> getAllAccessories(@RequestParam(required = false) Long vehicleId,@ParameterObject Pageable pageable) {

        Page<AccessoryDTO> page;

        if (vehicleId != null) {
            LOG.debug("REST request to get Accessories for Vehicle : {}", vehicleId);
            page = accessoryService.findByVehicleId(vehicleId, pageable);
        } else {
            LOG.debug("REST request to get all Accessories");
            page = accessoryService.findAll(pageable);
        }

        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(
            ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /accessories/:id} : get the "id" accessory.
     *
     * @param id the id of the accessoryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the accessoryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccessoryDTO> getAccessory(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Accessory : {}", id);
        Optional<AccessoryDTO> accessoryDTO = accessoryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(accessoryDTO);
    }

    /**
     * {@code DELETE  /accessories/:id} : delete the "id" accessory.
     *
     * @param id the id of the accessoryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccessory(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Accessory : {}", id);
        accessoryService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
