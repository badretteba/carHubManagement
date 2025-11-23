package com.renault.web.rest;

import static com.renault.domain.GarageAsserts.*;
import static com.renault.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.IntegrationTest;
import com.renault.domain.Garage;
import com.renault.repository.GarageRepository;
import com.renault.service.dto.GarageDTO;
import com.renault.service.mapper.GarageMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link GarageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GarageResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_TELEPHONE = "AAAAAAAAAA";
    private static final String UPDATED_TELEPHONE = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/garages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GarageRepository garageRepository;

    @Autowired
    private GarageMapper garageMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGarageMockMvc;

    private Garage garage;

    private Garage insertedGarage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Garage createEntity() {
        return new Garage().name(DEFAULT_NAME).address(DEFAULT_ADDRESS).telephone(DEFAULT_TELEPHONE).email(DEFAULT_EMAIL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Garage createUpdatedEntity() {
        return new Garage().name(UPDATED_NAME).address(UPDATED_ADDRESS).telephone(UPDATED_TELEPHONE).email(UPDATED_EMAIL);
    }

    @BeforeEach
    void initTest() {
        garage = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedGarage != null) {
            garageRepository.delete(insertedGarage);
            insertedGarage = null;
        }
    }

    @Test
    @Transactional
    void createGarage() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);
        var returnedGarageDTO = om.readValue(
            restGarageMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GarageDTO.class
        );

        // Validate the Garage in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGarage = garageMapper.toEntity(returnedGarageDTO);
        assertGarageUpdatableFieldsEquals(returnedGarage, getPersistedGarage(returnedGarage));

        insertedGarage = returnedGarage;
    }

    @Test
    @Transactional
    void createGarageWithExistingId() throws Exception {
        // Create the Garage with an existing ID
        garage.setId(1L);
        GarageDTO garageDTO = garageMapper.toDto(garage);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restGarageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        garage.setName(null);

        // Create the Garage, which fails.
        GarageDTO garageDTO = garageMapper.toDto(garage);

        restGarageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkAddressIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        garage.setAddress(null);

        // Create the Garage, which fails.
        GarageDTO garageDTO = garageMapper.toDto(garage);

        restGarageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTelephoneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        garage.setTelephone(null);

        // Create the Garage, which fails.
        GarageDTO garageDTO = garageMapper.toDto(garage);

        restGarageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        garage.setEmail(null);

        // Create the Garage, which fails.
        GarageDTO garageDTO = garageMapper.toDto(garage);

        restGarageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllGarages() throws Exception {
        // Initialize the database
        insertedGarage = garageRepository.saveAndFlush(garage);

        // Get all the garageList
        restGarageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(garage.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @Test
    @Transactional
    void getGarage() throws Exception {
        // Initialize the database
        insertedGarage = garageRepository.saveAndFlush(garage);

        // Get the garage
        restGarageMockMvc
            .perform(get(ENTITY_API_URL_ID, garage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(garage.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.address").value(DEFAULT_ADDRESS))
            .andExpect(jsonPath("$.telephone").value(DEFAULT_TELEPHONE))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getNonExistingGarage() throws Exception {
        // Get the garage
        restGarageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGarage() throws Exception {
        // Initialize the database
        insertedGarage = garageRepository.saveAndFlush(garage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the garage
        Garage updatedGarage = garageRepository.findById(garage.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGarage are not directly saved in db
        em.detach(updatedGarage);
        updatedGarage.name(UPDATED_NAME).address(UPDATED_ADDRESS).telephone(UPDATED_TELEPHONE).email(UPDATED_EMAIL);
        GarageDTO garageDTO = garageMapper.toDto(updatedGarage);

        restGarageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, garageDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO))
            )
            .andExpect(status().isOk());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGarageToMatchAllProperties(updatedGarage);
    }

    @Test
    @Transactional
    void putNonExistingGarage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        garage.setId(longCount.incrementAndGet());

        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGarageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, garageDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchGarage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        garage.setId(longCount.incrementAndGet());

        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGarageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(garageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGarage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        garage.setId(longCount.incrementAndGet());

        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGarageMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateGarageWithPatch() throws Exception {
        // Initialize the database
        insertedGarage = garageRepository.saveAndFlush(garage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the garage using partial update
        Garage partialUpdatedGarage = new Garage();
        partialUpdatedGarage.setId(garage.getId());

        partialUpdatedGarage.name(UPDATED_NAME).address(UPDATED_ADDRESS).telephone(UPDATED_TELEPHONE);

        restGarageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGarage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGarage))
            )
            .andExpect(status().isOk());

        // Validate the Garage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGarageUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedGarage, garage), getPersistedGarage(garage));
    }

    @Test
    @Transactional
    void fullUpdateGarageWithPatch() throws Exception {
        // Initialize the database
        insertedGarage = garageRepository.saveAndFlush(garage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the garage using partial update
        Garage partialUpdatedGarage = new Garage();
        partialUpdatedGarage.setId(garage.getId());

        partialUpdatedGarage.name(UPDATED_NAME).address(UPDATED_ADDRESS).telephone(UPDATED_TELEPHONE).email(UPDATED_EMAIL);

        restGarageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGarage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGarage))
            )
            .andExpect(status().isOk());

        // Validate the Garage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGarageUpdatableFieldsEquals(partialUpdatedGarage, getPersistedGarage(partialUpdatedGarage));
    }

    @Test
    @Transactional
    void patchNonExistingGarage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        garage.setId(longCount.incrementAndGet());

        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGarageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, garageDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(garageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGarage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        garage.setId(longCount.incrementAndGet());

        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGarageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(garageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGarage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        garage.setId(longCount.incrementAndGet());

        // Create the Garage
        GarageDTO garageDTO = garageMapper.toDto(garage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGarageMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(garageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Garage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteGarage() throws Exception {
        // Initialize the database
        insertedGarage = garageRepository.saveAndFlush(garage);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the garage
        restGarageMockMvc
            .perform(delete(ENTITY_API_URL_ID, garage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return garageRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Garage getPersistedGarage(Garage garage) {
        return garageRepository.findById(garage.getId()).orElseThrow();
    }

    protected void assertPersistedGarageToMatchAllProperties(Garage expectedGarage) {
        assertGarageAllPropertiesEquals(expectedGarage, getPersistedGarage(expectedGarage));
    }

    protected void assertPersistedGarageToMatchUpdatableProperties(Garage expectedGarage) {
        assertGarageAllUpdatablePropertiesEquals(expectedGarage, getPersistedGarage(expectedGarage));
    }
}
