package com.geoedge.ims.web.rest;

import static com.geoedge.ims.domain.SlaConfigurationAsserts.*;
import static com.geoedge.ims.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.geoedge.ims.IntegrationTest;
import com.geoedge.ims.domain.SlaConfiguration;
import com.geoedge.ims.domain.enumeration.TicketPriority;
import com.geoedge.ims.repository.SlaConfigurationRepository;
import com.geoedge.ims.repository.search.SlaConfigurationSearchRepository;
import com.geoedge.ims.service.dto.SlaConfigurationDTO;
import com.geoedge.ims.service.mapper.SlaConfigurationMapper;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link SlaConfigurationResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SlaConfigurationResourceIT {

    private static final TicketPriority DEFAULT_PRIORITY = TicketPriority.LOW;
    private static final TicketPriority UPDATED_PRIORITY = TicketPriority.MEDIUM;

    private static final Integer DEFAULT_RESPONSE_HOURS = 1;
    private static final Integer UPDATED_RESPONSE_HOURS = 2;
    private static final Integer SMALLER_RESPONSE_HOURS = 1 - 1;

    private static final Integer DEFAULT_RESOLUTION_HOURS = 1;
    private static final Integer UPDATED_RESOLUTION_HOURS = 2;
    private static final Integer SMALLER_RESOLUTION_HOURS = 1 - 1;

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/sla-configurations";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/sla-configurations/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SlaConfigurationRepository slaConfigurationRepository;

    @Autowired
    private SlaConfigurationMapper slaConfigurationMapper;

    @Autowired
    private SlaConfigurationSearchRepository slaConfigurationSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSlaConfigurationMockMvc;

    private SlaConfiguration slaConfiguration;

    private SlaConfiguration insertedSlaConfiguration;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SlaConfiguration createEntity() {
        return new SlaConfiguration()
            .priority(DEFAULT_PRIORITY)
            .responseHours(DEFAULT_RESPONSE_HOURS)
            .resolutionHours(DEFAULT_RESOLUTION_HOURS)
            .isActive(DEFAULT_IS_ACTIVE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SlaConfiguration createUpdatedEntity() {
        return new SlaConfiguration()
            .priority(UPDATED_PRIORITY)
            .responseHours(UPDATED_RESPONSE_HOURS)
            .resolutionHours(UPDATED_RESOLUTION_HOURS)
            .isActive(UPDATED_IS_ACTIVE);
    }

    @BeforeEach
    void initTest() {
        slaConfiguration = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSlaConfiguration != null) {
            slaConfigurationRepository.delete(insertedSlaConfiguration);
            slaConfigurationSearchRepository.delete(insertedSlaConfiguration);
            insertedSlaConfiguration = null;
        }
    }

    @Test
    @Transactional
    void createSlaConfiguration() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);
        var returnedSlaConfigurationDTO = om.readValue(
            restSlaConfigurationMockMvc
                .perform(
                    post(ENTITY_API_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsBytes(slaConfigurationDTO))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SlaConfigurationDTO.class
        );

        // Validate the SlaConfiguration in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSlaConfiguration = slaConfigurationMapper.toEntity(returnedSlaConfigurationDTO);
        assertSlaConfigurationUpdatableFieldsEquals(returnedSlaConfiguration, getPersistedSlaConfiguration(returnedSlaConfiguration));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedSlaConfiguration = returnedSlaConfiguration;
    }

    @Test
    @Transactional
    void createSlaConfigurationWithExistingId() throws Exception {
        // Create the SlaConfiguration with an existing ID
        slaConfiguration.setId(1L);
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restSlaConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPriorityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        // set the field null
        slaConfiguration.setPriority(null);

        // Create the SlaConfiguration, which fails.
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        restSlaConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkResponseHoursIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        // set the field null
        slaConfiguration.setResponseHours(null);

        // Create the SlaConfiguration, which fails.
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        restSlaConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkResolutionHoursIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        // set the field null
        slaConfiguration.setResolutionHours(null);

        // Create the SlaConfiguration, which fails.
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        restSlaConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        // set the field null
        slaConfiguration.setIsActive(null);

        // Create the SlaConfiguration, which fails.
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        restSlaConfigurationMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllSlaConfigurations() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(slaConfiguration.getId().intValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].responseHours").value(hasItem(DEFAULT_RESPONSE_HOURS)))
            .andExpect(jsonPath("$.[*].resolutionHours").value(hasItem(DEFAULT_RESOLUTION_HOURS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)));
    }

    @Test
    @Transactional
    void getSlaConfiguration() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get the slaConfiguration
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_API_URL_ID, slaConfiguration.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(slaConfiguration.getId().intValue()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY.toString()))
            .andExpect(jsonPath("$.responseHours").value(DEFAULT_RESPONSE_HOURS))
            .andExpect(jsonPath("$.resolutionHours").value(DEFAULT_RESOLUTION_HOURS))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE));
    }

    @Test
    @Transactional
    void getSlaConfigurationsByIdFiltering() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        Long id = slaConfiguration.getId();

        defaultSlaConfigurationFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultSlaConfigurationFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultSlaConfigurationFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByPriorityIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where priority equals to
        defaultSlaConfigurationFiltering("priority.equals=" + DEFAULT_PRIORITY, "priority.equals=" + UPDATED_PRIORITY);
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByPriorityIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where priority in
        defaultSlaConfigurationFiltering("priority.in=" + DEFAULT_PRIORITY + "," + UPDATED_PRIORITY, "priority.in=" + UPDATED_PRIORITY);
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByPriorityIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where priority is not null
        defaultSlaConfigurationFiltering("priority.specified=true", "priority.specified=false");
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours equals to
        defaultSlaConfigurationFiltering(
            "responseHours.equals=" + DEFAULT_RESPONSE_HOURS,
            "responseHours.equals=" + UPDATED_RESPONSE_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours in
        defaultSlaConfigurationFiltering(
            "responseHours.in=" + DEFAULT_RESPONSE_HOURS + "," + UPDATED_RESPONSE_HOURS,
            "responseHours.in=" + UPDATED_RESPONSE_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours is not null
        defaultSlaConfigurationFiltering("responseHours.specified=true", "responseHours.specified=false");
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours is greater than or equal to
        defaultSlaConfigurationFiltering(
            "responseHours.greaterThanOrEqual=" + DEFAULT_RESPONSE_HOURS,
            "responseHours.greaterThanOrEqual=" + UPDATED_RESPONSE_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours is less than or equal to
        defaultSlaConfigurationFiltering(
            "responseHours.lessThanOrEqual=" + DEFAULT_RESPONSE_HOURS,
            "responseHours.lessThanOrEqual=" + SMALLER_RESPONSE_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours is less than
        defaultSlaConfigurationFiltering(
            "responseHours.lessThan=" + UPDATED_RESPONSE_HOURS,
            "responseHours.lessThan=" + DEFAULT_RESPONSE_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResponseHoursIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where responseHours is greater than
        defaultSlaConfigurationFiltering(
            "responseHours.greaterThan=" + SMALLER_RESPONSE_HOURS,
            "responseHours.greaterThan=" + DEFAULT_RESPONSE_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours equals to
        defaultSlaConfigurationFiltering(
            "resolutionHours.equals=" + DEFAULT_RESOLUTION_HOURS,
            "resolutionHours.equals=" + UPDATED_RESOLUTION_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours in
        defaultSlaConfigurationFiltering(
            "resolutionHours.in=" + DEFAULT_RESOLUTION_HOURS + "," + UPDATED_RESOLUTION_HOURS,
            "resolutionHours.in=" + UPDATED_RESOLUTION_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours is not null
        defaultSlaConfigurationFiltering("resolutionHours.specified=true", "resolutionHours.specified=false");
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours is greater than or equal to
        defaultSlaConfigurationFiltering(
            "resolutionHours.greaterThanOrEqual=" + DEFAULT_RESOLUTION_HOURS,
            "resolutionHours.greaterThanOrEqual=" + UPDATED_RESOLUTION_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours is less than or equal to
        defaultSlaConfigurationFiltering(
            "resolutionHours.lessThanOrEqual=" + DEFAULT_RESOLUTION_HOURS,
            "resolutionHours.lessThanOrEqual=" + SMALLER_RESOLUTION_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours is less than
        defaultSlaConfigurationFiltering(
            "resolutionHours.lessThan=" + UPDATED_RESOLUTION_HOURS,
            "resolutionHours.lessThan=" + DEFAULT_RESOLUTION_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByResolutionHoursIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where resolutionHours is greater than
        defaultSlaConfigurationFiltering(
            "resolutionHours.greaterThan=" + SMALLER_RESOLUTION_HOURS,
            "resolutionHours.greaterThan=" + DEFAULT_RESOLUTION_HOURS
        );
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where isActive equals to
        defaultSlaConfigurationFiltering("isActive.equals=" + DEFAULT_IS_ACTIVE, "isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where isActive in
        defaultSlaConfigurationFiltering("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE, "isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllSlaConfigurationsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        // Get all the slaConfigurationList where isActive is not null
        defaultSlaConfigurationFiltering("isActive.specified=true", "isActive.specified=false");
    }

    private void defaultSlaConfigurationFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultSlaConfigurationShouldBeFound(shouldBeFound);
        defaultSlaConfigurationShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSlaConfigurationShouldBeFound(String filter) throws Exception {
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(slaConfiguration.getId().intValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].responseHours").value(hasItem(DEFAULT_RESPONSE_HOURS)))
            .andExpect(jsonPath("$.[*].resolutionHours").value(hasItem(DEFAULT_RESOLUTION_HOURS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)));

        // Check, that the count call also returns 1
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSlaConfigurationShouldNotBeFound(String filter) throws Exception {
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSlaConfiguration() throws Exception {
        // Get the slaConfiguration
        restSlaConfigurationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSlaConfiguration() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        slaConfigurationSearchRepository.save(slaConfiguration);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());

        // Update the slaConfiguration
        SlaConfiguration updatedSlaConfiguration = slaConfigurationRepository.findById(slaConfiguration.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSlaConfiguration are not directly saved in db
        em.detach(updatedSlaConfiguration);
        updatedSlaConfiguration
            .priority(UPDATED_PRIORITY)
            .responseHours(UPDATED_RESPONSE_HOURS)
            .resolutionHours(UPDATED_RESOLUTION_HOURS)
            .isActive(UPDATED_IS_ACTIVE);
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(updatedSlaConfiguration);

        restSlaConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, slaConfigurationDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isOk());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSlaConfigurationToMatchAllProperties(updatedSlaConfiguration);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<SlaConfiguration> slaConfigurationSearchList = Streamable.of(slaConfigurationSearchRepository.findAll()).toList();
                SlaConfiguration testSlaConfigurationSearch = slaConfigurationSearchList.get(searchDatabaseSizeAfter - 1);

                assertSlaConfigurationAllPropertiesEquals(testSlaConfigurationSearch, updatedSlaConfiguration);
            });
    }

    @Test
    @Transactional
    void putNonExistingSlaConfiguration() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        slaConfiguration.setId(longCount.incrementAndGet());

        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSlaConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, slaConfigurationDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchSlaConfiguration() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        slaConfiguration.setId(longCount.incrementAndGet());

        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSlaConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSlaConfiguration() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        slaConfiguration.setId(longCount.incrementAndGet());

        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSlaConfigurationMockMvc
            .perform(
                put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateSlaConfigurationWithPatch() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the slaConfiguration using partial update
        SlaConfiguration partialUpdatedSlaConfiguration = new SlaConfiguration();
        partialUpdatedSlaConfiguration.setId(slaConfiguration.getId());

        partialUpdatedSlaConfiguration.resolutionHours(UPDATED_RESOLUTION_HOURS);

        restSlaConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSlaConfiguration.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSlaConfiguration))
            )
            .andExpect(status().isOk());

        // Validate the SlaConfiguration in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSlaConfigurationUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSlaConfiguration, slaConfiguration),
            getPersistedSlaConfiguration(slaConfiguration)
        );
    }

    @Test
    @Transactional
    void fullUpdateSlaConfigurationWithPatch() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the slaConfiguration using partial update
        SlaConfiguration partialUpdatedSlaConfiguration = new SlaConfiguration();
        partialUpdatedSlaConfiguration.setId(slaConfiguration.getId());

        partialUpdatedSlaConfiguration
            .priority(UPDATED_PRIORITY)
            .responseHours(UPDATED_RESPONSE_HOURS)
            .resolutionHours(UPDATED_RESOLUTION_HOURS)
            .isActive(UPDATED_IS_ACTIVE);

        restSlaConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSlaConfiguration.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSlaConfiguration))
            )
            .andExpect(status().isOk());

        // Validate the SlaConfiguration in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSlaConfigurationUpdatableFieldsEquals(
            partialUpdatedSlaConfiguration,
            getPersistedSlaConfiguration(partialUpdatedSlaConfiguration)
        );
    }

    @Test
    @Transactional
    void patchNonExistingSlaConfiguration() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        slaConfiguration.setId(longCount.incrementAndGet());

        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSlaConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, slaConfigurationDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSlaConfiguration() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        slaConfiguration.setId(longCount.incrementAndGet());

        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSlaConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSlaConfiguration() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        slaConfiguration.setId(longCount.incrementAndGet());

        // Create the SlaConfiguration
        SlaConfigurationDTO slaConfigurationDTO = slaConfigurationMapper.toDto(slaConfiguration);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSlaConfigurationMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(slaConfigurationDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the SlaConfiguration in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteSlaConfiguration() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);
        slaConfigurationRepository.save(slaConfiguration);
        slaConfigurationSearchRepository.save(slaConfiguration);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the slaConfiguration
        restSlaConfigurationMockMvc
            .perform(delete(ENTITY_API_URL_ID, slaConfiguration.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(slaConfigurationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchSlaConfiguration() throws Exception {
        // Initialize the database
        insertedSlaConfiguration = slaConfigurationRepository.saveAndFlush(slaConfiguration);
        slaConfigurationSearchRepository.save(slaConfiguration);

        // Search the slaConfiguration
        restSlaConfigurationMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + slaConfiguration.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(slaConfiguration.getId().intValue())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].responseHours").value(hasItem(DEFAULT_RESPONSE_HOURS)))
            .andExpect(jsonPath("$.[*].resolutionHours").value(hasItem(DEFAULT_RESOLUTION_HOURS)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)));
    }

    protected long getRepositoryCount() {
        return slaConfigurationRepository.count();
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

    protected SlaConfiguration getPersistedSlaConfiguration(SlaConfiguration slaConfiguration) {
        return slaConfigurationRepository.findById(slaConfiguration.getId()).orElseThrow();
    }

    protected void assertPersistedSlaConfigurationToMatchAllProperties(SlaConfiguration expectedSlaConfiguration) {
        assertSlaConfigurationAllPropertiesEquals(expectedSlaConfiguration, getPersistedSlaConfiguration(expectedSlaConfiguration));
    }

    protected void assertPersistedSlaConfigurationToMatchUpdatableProperties(SlaConfiguration expectedSlaConfiguration) {
        assertSlaConfigurationAllUpdatablePropertiesEquals(
            expectedSlaConfiguration,
            getPersistedSlaConfiguration(expectedSlaConfiguration)
        );
    }
}
