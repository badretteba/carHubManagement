package com.renault.web.rest;

import static com.renault.domain.OpeningTimeAsserts.*;
import static com.renault.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.IntegrationTest;
import com.renault.domain.OpeningTime;
import com.renault.repository.OpeningTimeRepository;
import com.renault.service.dto.OpeningTimeDTO;
import com.renault.service.mapper.OpeningTimeMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link OpeningTimeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OpeningTimeResourceIT {

    private static final String DEFAULT_DAY_OF_WEEK = "AAAAAAAAAA";
    private static final String UPDATED_DAY_OF_WEEK = "BBBBBBBBBB";

    private static final Instant DEFAULT_START_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_START_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_END_TIME = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_END_TIME = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/opening-times";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private OpeningTimeRepository openingTimeRepository;

    @Autowired
    private OpeningTimeMapper openingTimeMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOpeningTimeMockMvc;

    private OpeningTime openingTime;

    private OpeningTime insertedOpeningTime;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OpeningTime createEntity() {
        return new OpeningTime().dayOfWeek(DEFAULT_DAY_OF_WEEK).startTime(DEFAULT_START_TIME).endTime(DEFAULT_END_TIME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static OpeningTime createUpdatedEntity() {
        return new OpeningTime().dayOfWeek(UPDATED_DAY_OF_WEEK).startTime(UPDATED_START_TIME).endTime(UPDATED_END_TIME);
    }

    @BeforeEach
    void initTest() {
        openingTime = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedOpeningTime != null) {
            openingTimeRepository.delete(insertedOpeningTime);
            insertedOpeningTime = null;
        }
    }

    @Test
    @Transactional
    void createOpeningTime() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);
        var returnedOpeningTimeDTO = om.readValue(
            restOpeningTimeMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(openingTimeDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            OpeningTimeDTO.class
        );

        // Validate the OpeningTime in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedOpeningTime = openingTimeMapper.toEntity(returnedOpeningTimeDTO);
        assertOpeningTimeUpdatableFieldsEquals(returnedOpeningTime, getPersistedOpeningTime(returnedOpeningTime));

        insertedOpeningTime = returnedOpeningTime;
    }

    @Test
    @Transactional
    void createOpeningTimeWithExistingId() throws Exception {
        // Create the OpeningTime with an existing ID
        openingTime.setId(1L);
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restOpeningTimeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(openingTimeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDayOfWeekIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        openingTime.setDayOfWeek(null);

        // Create the OpeningTime, which fails.
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        restOpeningTimeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(openingTimeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStartTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        openingTime.setStartTime(null);

        // Create the OpeningTime, which fails.
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        restOpeningTimeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(openingTimeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEndTimeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        openingTime.setEndTime(null);

        // Create the OpeningTime, which fails.
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        restOpeningTimeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(openingTimeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllOpeningTimes() throws Exception {
        // Initialize the database
        insertedOpeningTime = openingTimeRepository.saveAndFlush(openingTime);

        // Get all the openingTimeList
        restOpeningTimeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(openingTime.getId().intValue())))
            .andExpect(jsonPath("$.[*].dayOfWeek").value(hasItem(DEFAULT_DAY_OF_WEEK)))
            .andExpect(jsonPath("$.[*].startTime").value(hasItem(DEFAULT_START_TIME.toString())))
            .andExpect(jsonPath("$.[*].endTime").value(hasItem(DEFAULT_END_TIME.toString())));
    }

    @Test
    @Transactional
    void getOpeningTime() throws Exception {
        // Initialize the database
        insertedOpeningTime = openingTimeRepository.saveAndFlush(openingTime);

        // Get the openingTime
        restOpeningTimeMockMvc
            .perform(get(ENTITY_API_URL_ID, openingTime.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(openingTime.getId().intValue()))
            .andExpect(jsonPath("$.dayOfWeek").value(DEFAULT_DAY_OF_WEEK))
            .andExpect(jsonPath("$.startTime").value(DEFAULT_START_TIME.toString()))
            .andExpect(jsonPath("$.endTime").value(DEFAULT_END_TIME.toString()));
    }

    @Test
    @Transactional
    void getNonExistingOpeningTime() throws Exception {
        // Get the openingTime
        restOpeningTimeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOpeningTime() throws Exception {
        // Initialize the database
        insertedOpeningTime = openingTimeRepository.saveAndFlush(openingTime);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the openingTime
        OpeningTime updatedOpeningTime = openingTimeRepository.findById(openingTime.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedOpeningTime are not directly saved in db
        em.detach(updatedOpeningTime);
        updatedOpeningTime.dayOfWeek(UPDATED_DAY_OF_WEEK).startTime(UPDATED_START_TIME).endTime(UPDATED_END_TIME);
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(updatedOpeningTime);

        restOpeningTimeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, openingTimeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(openingTimeDTO))
            )
            .andExpect(status().isOk());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedOpeningTimeToMatchAllProperties(updatedOpeningTime);
    }

    @Test
    @Transactional
    void putNonExistingOpeningTime() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        openingTime.setId(longCount.incrementAndGet());

        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOpeningTimeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, openingTimeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(openingTimeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchOpeningTime() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        openingTime.setId(longCount.incrementAndGet());

        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOpeningTimeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(openingTimeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOpeningTime() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        openingTime.setId(longCount.incrementAndGet());

        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOpeningTimeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(openingTimeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateOpeningTimeWithPatch() throws Exception {
        // Initialize the database
        insertedOpeningTime = openingTimeRepository.saveAndFlush(openingTime);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the openingTime using partial update
        OpeningTime partialUpdatedOpeningTime = new OpeningTime();
        partialUpdatedOpeningTime.setId(openingTime.getId());

        partialUpdatedOpeningTime.startTime(UPDATED_START_TIME);

        restOpeningTimeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOpeningTime.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOpeningTime))
            )
            .andExpect(status().isOk());

        // Validate the OpeningTime in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOpeningTimeUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedOpeningTime, openingTime),
            getPersistedOpeningTime(openingTime)
        );
    }

    @Test
    @Transactional
    void fullUpdateOpeningTimeWithPatch() throws Exception {
        // Initialize the database
        insertedOpeningTime = openingTimeRepository.saveAndFlush(openingTime);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the openingTime using partial update
        OpeningTime partialUpdatedOpeningTime = new OpeningTime();
        partialUpdatedOpeningTime.setId(openingTime.getId());

        partialUpdatedOpeningTime.dayOfWeek(UPDATED_DAY_OF_WEEK).startTime(UPDATED_START_TIME).endTime(UPDATED_END_TIME);

        restOpeningTimeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOpeningTime.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOpeningTime))
            )
            .andExpect(status().isOk());

        // Validate the OpeningTime in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOpeningTimeUpdatableFieldsEquals(partialUpdatedOpeningTime, getPersistedOpeningTime(partialUpdatedOpeningTime));
    }

    @Test
    @Transactional
    void patchNonExistingOpeningTime() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        openingTime.setId(longCount.incrementAndGet());

        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOpeningTimeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, openingTimeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(openingTimeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOpeningTime() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        openingTime.setId(longCount.incrementAndGet());

        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOpeningTimeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(openingTimeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOpeningTime() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        openingTime.setId(longCount.incrementAndGet());

        // Create the OpeningTime
        OpeningTimeDTO openingTimeDTO = openingTimeMapper.toDto(openingTime);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOpeningTimeMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(openingTimeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the OpeningTime in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteOpeningTime() throws Exception {
        // Initialize the database
        insertedOpeningTime = openingTimeRepository.saveAndFlush(openingTime);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the openingTime
        restOpeningTimeMockMvc
            .perform(delete(ENTITY_API_URL_ID, openingTime.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return openingTimeRepository.count();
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

    protected OpeningTime getPersistedOpeningTime(OpeningTime openingTime) {
        return openingTimeRepository.findById(openingTime.getId()).orElseThrow();
    }

    protected void assertPersistedOpeningTimeToMatchAllProperties(OpeningTime expectedOpeningTime) {
        assertOpeningTimeAllPropertiesEquals(expectedOpeningTime, getPersistedOpeningTime(expectedOpeningTime));
    }

    protected void assertPersistedOpeningTimeToMatchUpdatableProperties(OpeningTime expectedOpeningTime) {
        assertOpeningTimeAllUpdatablePropertiesEquals(expectedOpeningTime, getPersistedOpeningTime(expectedOpeningTime));
    }
}
