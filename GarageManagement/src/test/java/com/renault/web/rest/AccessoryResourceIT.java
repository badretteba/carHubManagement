package com.renault.web.rest;

import static com.renault.domain.AccessoryAsserts.*;
import static com.renault.web.rest.TestUtil.createUpdateProxyForBean;
import static com.renault.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.IntegrationTest;
import com.renault.domain.Accessory;
import com.renault.domain.enumeration.AccessoryType;
import com.renault.repository.AccessoryRepository;
import com.renault.service.dto.AccessoryDTO;
import com.renault.service.mapper.AccessoryMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link AccessoryResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AccessoryResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal(1);
    private static final BigDecimal UPDATED_PRICE = new BigDecimal(2);

    private static final AccessoryType DEFAULT_TYPE = AccessoryType.INTERIOR;
    private static final AccessoryType UPDATED_TYPE = AccessoryType.EXTERIOR;

    private static final String ENTITY_API_URL = "/api/accessories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AccessoryRepository accessoryRepository;

    @Autowired
    private AccessoryMapper accessoryMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAccessoryMockMvc;

    private Accessory accessory;

    private Accessory insertedAccessory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Accessory createEntity() {
        return new Accessory().name(DEFAULT_NAME).description(DEFAULT_DESCRIPTION).price(DEFAULT_PRICE).type(DEFAULT_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Accessory createUpdatedEntity() {
        return new Accessory().name(UPDATED_NAME).description(UPDATED_DESCRIPTION).price(UPDATED_PRICE).type(UPDATED_TYPE);
    }

    @BeforeEach
    void initTest() {
        accessory = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAccessory != null) {
            accessoryRepository.delete(insertedAccessory);
            insertedAccessory = null;
        }
    }

    @Test
    @Transactional
    void createAccessory() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);
        var returnedAccessoryDTO = om.readValue(
            restAccessoryMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accessoryDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AccessoryDTO.class
        );

        // Validate the Accessory in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAccessory = accessoryMapper.toEntity(returnedAccessoryDTO);
        assertAccessoryUpdatableFieldsEquals(returnedAccessory, getPersistedAccessory(returnedAccessory));

        insertedAccessory = returnedAccessory;
    }

    @Test
    @Transactional
    void createAccessoryWithExistingId() throws Exception {
        // Create the Accessory with an existing ID
        accessory.setId(1L);
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAccessoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accessoryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accessory.setName(null);

        // Create the Accessory, which fails.
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        restAccessoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accessoryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accessory.setPrice(null);

        // Create the Accessory, which fails.
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        restAccessoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accessoryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accessory.setType(null);

        // Create the Accessory, which fails.
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        restAccessoryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accessoryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAccessories() throws Exception {
        // Initialize the database
        insertedAccessory = accessoryRepository.saveAndFlush(accessory);

        // Get all the accessoryList
        restAccessoryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(accessory.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())));
    }

    @Test
    @Transactional
    void getAccessory() throws Exception {
        // Initialize the database
        insertedAccessory = accessoryRepository.saveAndFlush(accessory);

        // Get the accessory
        restAccessoryMockMvc
            .perform(get(ENTITY_API_URL_ID, accessory.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(accessory.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.price").value(sameNumber(DEFAULT_PRICE)))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()));
    }

    @Test
    @Transactional
    void getNonExistingAccessory() throws Exception {
        // Get the accessory
        restAccessoryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAccessory() throws Exception {
        // Initialize the database
        insertedAccessory = accessoryRepository.saveAndFlush(accessory);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accessory
        Accessory updatedAccessory = accessoryRepository.findById(accessory.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAccessory are not directly saved in db
        em.detach(updatedAccessory);
        updatedAccessory.name(UPDATED_NAME).description(UPDATED_DESCRIPTION).price(UPDATED_PRICE).type(UPDATED_TYPE);
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(updatedAccessory);

        restAccessoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, accessoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accessoryDTO))
            )
            .andExpect(status().isOk());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAccessoryToMatchAllProperties(updatedAccessory);
    }

    @Test
    @Transactional
    void putNonExistingAccessory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accessory.setId(longCount.incrementAndGet());

        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAccessoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, accessoryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accessoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAccessory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accessory.setId(longCount.incrementAndGet());

        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccessoryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accessoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAccessory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accessory.setId(longCount.incrementAndGet());

        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccessoryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accessoryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAccessoryWithPatch() throws Exception {
        // Initialize the database
        insertedAccessory = accessoryRepository.saveAndFlush(accessory);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accessory using partial update
        Accessory partialUpdatedAccessory = new Accessory();
        partialUpdatedAccessory.setId(accessory.getId());

        partialUpdatedAccessory.name(UPDATED_NAME).price(UPDATED_PRICE);

        restAccessoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAccessory.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAccessory))
            )
            .andExpect(status().isOk());

        // Validate the Accessory in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAccessoryUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAccessory, accessory),
            getPersistedAccessory(accessory)
        );
    }

    @Test
    @Transactional
    void fullUpdateAccessoryWithPatch() throws Exception {
        // Initialize the database
        insertedAccessory = accessoryRepository.saveAndFlush(accessory);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accessory using partial update
        Accessory partialUpdatedAccessory = new Accessory();
        partialUpdatedAccessory.setId(accessory.getId());

        partialUpdatedAccessory.name(UPDATED_NAME).description(UPDATED_DESCRIPTION).price(UPDATED_PRICE).type(UPDATED_TYPE);

        restAccessoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAccessory.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAccessory))
            )
            .andExpect(status().isOk());

        // Validate the Accessory in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAccessoryUpdatableFieldsEquals(partialUpdatedAccessory, getPersistedAccessory(partialUpdatedAccessory));
    }

    @Test
    @Transactional
    void patchNonExistingAccessory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accessory.setId(longCount.incrementAndGet());

        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAccessoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, accessoryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(accessoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAccessory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accessory.setId(longCount.incrementAndGet());

        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccessoryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(accessoryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAccessory() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accessory.setId(longCount.incrementAndGet());

        // Create the Accessory
        AccessoryDTO accessoryDTO = accessoryMapper.toDto(accessory);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccessoryMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(accessoryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Accessory in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAccessory() throws Exception {
        // Initialize the database
        insertedAccessory = accessoryRepository.saveAndFlush(accessory);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the accessory
        restAccessoryMockMvc
            .perform(delete(ENTITY_API_URL_ID, accessory.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return accessoryRepository.count();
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

    protected Accessory getPersistedAccessory(Accessory accessory) {
        return accessoryRepository.findById(accessory.getId()).orElseThrow();
    }

    protected void assertPersistedAccessoryToMatchAllProperties(Accessory expectedAccessory) {
        assertAccessoryAllPropertiesEquals(expectedAccessory, getPersistedAccessory(expectedAccessory));
    }

    protected void assertPersistedAccessoryToMatchUpdatableProperties(Accessory expectedAccessory) {
        assertAccessoryAllUpdatablePropertiesEquals(expectedAccessory, getPersistedAccessory(expectedAccessory));
    }
}
