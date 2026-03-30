package com.geoedge.ims.web.rest;

import static com.geoedge.ims.domain.EntityAuditEventAsserts.*;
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
import com.geoedge.ims.domain.EntityAuditEvent;
import com.geoedge.ims.repository.EntityAuditEventRepository;
import com.geoedge.ims.repository.search.EntityAuditEventSearchRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link EntityAuditEventResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class EntityAuditEventResourceIT {

    private static final Long DEFAULT_ENTITY_ID = 1L;
    private static final Long UPDATED_ENTITY_ID = 2L;
    private static final Long SMALLER_ENTITY_ID = 1L - 1L;

    private static final String DEFAULT_ENTITY_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_ENTITY_TYPE = "BBBBBBBBBB";

    private static final String DEFAULT_ACTION = "AAAAAAAAAA";
    private static final String UPDATED_ACTION = "BBBBBBBBBB";

    private static final String DEFAULT_ENTITY_VALUE = "AAAAAAAAAA";
    private static final String UPDATED_ENTITY_VALUE = "BBBBBBBBBB";

    private static final Integer DEFAULT_COMMIT_VERSION = 1;
    private static final Integer UPDATED_COMMIT_VERSION = 2;
    private static final Integer SMALLER_COMMIT_VERSION = 1 - 1;

    private static final String DEFAULT_MODIFIED_BY = "AAAAAAAAAA";
    private static final String UPDATED_MODIFIED_BY = "BBBBBBBBBB";

    private static final Instant DEFAULT_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/entity-audit-events";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/entity-audit-events/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EntityAuditEventRepository entityAuditEventRepository;

    @Autowired
    private EntityAuditEventSearchRepository entityAuditEventSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEntityAuditEventMockMvc;

    private EntityAuditEvent entityAuditEvent;

    private EntityAuditEvent insertedEntityAuditEvent;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EntityAuditEvent createEntity() {
        return new EntityAuditEvent()
            .entityId(DEFAULT_ENTITY_ID)
            .entityType(DEFAULT_ENTITY_TYPE)
            .action(DEFAULT_ACTION)
            .entityValue(DEFAULT_ENTITY_VALUE)
            .commitVersion(DEFAULT_COMMIT_VERSION)
            .modifiedBy(DEFAULT_MODIFIED_BY)
            .modifiedDate(DEFAULT_MODIFIED_DATE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EntityAuditEvent createUpdatedEntity() {
        return new EntityAuditEvent()
            .entityId(UPDATED_ENTITY_ID)
            .entityType(UPDATED_ENTITY_TYPE)
            .action(UPDATED_ACTION)
            .entityValue(UPDATED_ENTITY_VALUE)
            .commitVersion(UPDATED_COMMIT_VERSION)
            .modifiedBy(UPDATED_MODIFIED_BY)
            .modifiedDate(UPDATED_MODIFIED_DATE);
    }

    @BeforeEach
    void initTest() {
        entityAuditEvent = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEntityAuditEvent != null) {
            entityAuditEventRepository.delete(insertedEntityAuditEvent);
            entityAuditEventSearchRepository.delete(insertedEntityAuditEvent);
            insertedEntityAuditEvent = null;
        }
    }

    @Test
    @Transactional
    void createEntityAuditEvent() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        // Create the EntityAuditEvent
        var returnedEntityAuditEvent = om.readValue(
            restEntityAuditEventMockMvc
                .perform(
                    post(ENTITY_API_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsBytes(entityAuditEvent))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EntityAuditEvent.class
        );

        // Validate the EntityAuditEvent in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertEntityAuditEventUpdatableFieldsEquals(returnedEntityAuditEvent, getPersistedEntityAuditEvent(returnedEntityAuditEvent));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedEntityAuditEvent = returnedEntityAuditEvent;
    }

    @Test
    @Transactional
    void createEntityAuditEventWithExistingId() throws Exception {
        // Create the EntityAuditEvent with an existing ID
        entityAuditEvent.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restEntityAuditEventMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEntityIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        // set the field null
        entityAuditEvent.setEntityId(null);

        // Create the EntityAuditEvent, which fails.

        restEntityAuditEventMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEntityTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        // set the field null
        entityAuditEvent.setEntityType(null);

        // Create the EntityAuditEvent, which fails.

        restEntityAuditEventMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkActionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        // set the field null
        entityAuditEvent.setAction(null);

        // Create the EntityAuditEvent, which fails.

        restEntityAuditEventMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkModifiedDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        // set the field null
        entityAuditEvent.setModifiedDate(null);

        // Create the EntityAuditEvent, which fails.

        restEntityAuditEventMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllEntityAuditEvents() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(entityAuditEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].entityId").value(hasItem(DEFAULT_ENTITY_ID.intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE)))
            .andExpect(jsonPath("$.[*].action").value(hasItem(DEFAULT_ACTION)))
            .andExpect(jsonPath("$.[*].entityValue").value(hasItem(DEFAULT_ENTITY_VALUE)))
            .andExpect(jsonPath("$.[*].commitVersion").value(hasItem(DEFAULT_COMMIT_VERSION)))
            .andExpect(jsonPath("$.[*].modifiedBy").value(hasItem(DEFAULT_MODIFIED_BY)))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    @Test
    @Transactional
    void getEntityAuditEvent() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get the entityAuditEvent
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_API_URL_ID, entityAuditEvent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(entityAuditEvent.getId().intValue()))
            .andExpect(jsonPath("$.entityId").value(DEFAULT_ENTITY_ID.intValue()))
            .andExpect(jsonPath("$.entityType").value(DEFAULT_ENTITY_TYPE))
            .andExpect(jsonPath("$.action").value(DEFAULT_ACTION))
            .andExpect(jsonPath("$.entityValue").value(DEFAULT_ENTITY_VALUE))
            .andExpect(jsonPath("$.commitVersion").value(DEFAULT_COMMIT_VERSION))
            .andExpect(jsonPath("$.modifiedBy").value(DEFAULT_MODIFIED_BY))
            .andExpect(jsonPath("$.modifiedDate").value(DEFAULT_MODIFIED_DATE.toString()));
    }

    @Test
    @Transactional
    void getEntityAuditEventsByIdFiltering() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        Long id = entityAuditEvent.getId();

        defaultEntityAuditEventFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultEntityAuditEventFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultEntityAuditEventFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId equals to
        defaultEntityAuditEventFiltering("entityId.equals=" + DEFAULT_ENTITY_ID, "entityId.equals=" + UPDATED_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId in
        defaultEntityAuditEventFiltering("entityId.in=" + DEFAULT_ENTITY_ID + "," + UPDATED_ENTITY_ID, "entityId.in=" + UPDATED_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId is not null
        defaultEntityAuditEventFiltering("entityId.specified=true", "entityId.specified=false");
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId is greater than or equal to
        defaultEntityAuditEventFiltering(
            "entityId.greaterThanOrEqual=" + DEFAULT_ENTITY_ID,
            "entityId.greaterThanOrEqual=" + UPDATED_ENTITY_ID
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId is less than or equal to
        defaultEntityAuditEventFiltering("entityId.lessThanOrEqual=" + DEFAULT_ENTITY_ID, "entityId.lessThanOrEqual=" + SMALLER_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId is less than
        defaultEntityAuditEventFiltering("entityId.lessThan=" + UPDATED_ENTITY_ID, "entityId.lessThan=" + DEFAULT_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityIdIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityId is greater than
        defaultEntityAuditEventFiltering("entityId.greaterThan=" + SMALLER_ENTITY_ID, "entityId.greaterThan=" + DEFAULT_ENTITY_ID);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityType equals to
        defaultEntityAuditEventFiltering("entityType.equals=" + DEFAULT_ENTITY_TYPE, "entityType.equals=" + UPDATED_ENTITY_TYPE);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityType in
        defaultEntityAuditEventFiltering(
            "entityType.in=" + DEFAULT_ENTITY_TYPE + "," + UPDATED_ENTITY_TYPE,
            "entityType.in=" + UPDATED_ENTITY_TYPE
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityType is not null
        defaultEntityAuditEventFiltering("entityType.specified=true", "entityType.specified=false");
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityTypeContainsSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityType contains
        defaultEntityAuditEventFiltering("entityType.contains=" + DEFAULT_ENTITY_TYPE, "entityType.contains=" + UPDATED_ENTITY_TYPE);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByEntityTypeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where entityType does not contain
        defaultEntityAuditEventFiltering(
            "entityType.doesNotContain=" + UPDATED_ENTITY_TYPE,
            "entityType.doesNotContain=" + DEFAULT_ENTITY_TYPE
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByActionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where action equals to
        defaultEntityAuditEventFiltering("action.equals=" + DEFAULT_ACTION, "action.equals=" + UPDATED_ACTION);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByActionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where action in
        defaultEntityAuditEventFiltering("action.in=" + DEFAULT_ACTION + "," + UPDATED_ACTION, "action.in=" + UPDATED_ACTION);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByActionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where action is not null
        defaultEntityAuditEventFiltering("action.specified=true", "action.specified=false");
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByActionContainsSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where action contains
        defaultEntityAuditEventFiltering("action.contains=" + DEFAULT_ACTION, "action.contains=" + UPDATED_ACTION);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByActionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where action does not contain
        defaultEntityAuditEventFiltering("action.doesNotContain=" + UPDATED_ACTION, "action.doesNotContain=" + DEFAULT_ACTION);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion equals to
        defaultEntityAuditEventFiltering(
            "commitVersion.equals=" + DEFAULT_COMMIT_VERSION,
            "commitVersion.equals=" + UPDATED_COMMIT_VERSION
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion in
        defaultEntityAuditEventFiltering(
            "commitVersion.in=" + DEFAULT_COMMIT_VERSION + "," + UPDATED_COMMIT_VERSION,
            "commitVersion.in=" + UPDATED_COMMIT_VERSION
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion is not null
        defaultEntityAuditEventFiltering("commitVersion.specified=true", "commitVersion.specified=false");
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion is greater than or equal to
        defaultEntityAuditEventFiltering(
            "commitVersion.greaterThanOrEqual=" + DEFAULT_COMMIT_VERSION,
            "commitVersion.greaterThanOrEqual=" + UPDATED_COMMIT_VERSION
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion is less than or equal to
        defaultEntityAuditEventFiltering(
            "commitVersion.lessThanOrEqual=" + DEFAULT_COMMIT_VERSION,
            "commitVersion.lessThanOrEqual=" + SMALLER_COMMIT_VERSION
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion is less than
        defaultEntityAuditEventFiltering(
            "commitVersion.lessThan=" + UPDATED_COMMIT_VERSION,
            "commitVersion.lessThan=" + DEFAULT_COMMIT_VERSION
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByCommitVersionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where commitVersion is greater than
        defaultEntityAuditEventFiltering(
            "commitVersion.greaterThan=" + SMALLER_COMMIT_VERSION,
            "commitVersion.greaterThan=" + DEFAULT_COMMIT_VERSION
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedByIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedBy equals to
        defaultEntityAuditEventFiltering("modifiedBy.equals=" + DEFAULT_MODIFIED_BY, "modifiedBy.equals=" + UPDATED_MODIFIED_BY);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedByIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedBy in
        defaultEntityAuditEventFiltering(
            "modifiedBy.in=" + DEFAULT_MODIFIED_BY + "," + UPDATED_MODIFIED_BY,
            "modifiedBy.in=" + UPDATED_MODIFIED_BY
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedByIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedBy is not null
        defaultEntityAuditEventFiltering("modifiedBy.specified=true", "modifiedBy.specified=false");
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedByContainsSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedBy contains
        defaultEntityAuditEventFiltering("modifiedBy.contains=" + DEFAULT_MODIFIED_BY, "modifiedBy.contains=" + UPDATED_MODIFIED_BY);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedByNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedBy does not contain
        defaultEntityAuditEventFiltering(
            "modifiedBy.doesNotContain=" + UPDATED_MODIFIED_BY,
            "modifiedBy.doesNotContain=" + DEFAULT_MODIFIED_BY
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedDate equals to
        defaultEntityAuditEventFiltering("modifiedDate.equals=" + DEFAULT_MODIFIED_DATE, "modifiedDate.equals=" + UPDATED_MODIFIED_DATE);
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedDate in
        defaultEntityAuditEventFiltering(
            "modifiedDate.in=" + DEFAULT_MODIFIED_DATE + "," + UPDATED_MODIFIED_DATE,
            "modifiedDate.in=" + UPDATED_MODIFIED_DATE
        );
    }

    @Test
    @Transactional
    void getAllEntityAuditEventsByModifiedDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        // Get all the entityAuditEventList where modifiedDate is not null
        defaultEntityAuditEventFiltering("modifiedDate.specified=true", "modifiedDate.specified=false");
    }

    private void defaultEntityAuditEventFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultEntityAuditEventShouldBeFound(shouldBeFound);
        defaultEntityAuditEventShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultEntityAuditEventShouldBeFound(String filter) throws Exception {
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(entityAuditEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].entityId").value(hasItem(DEFAULT_ENTITY_ID.intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE)))
            .andExpect(jsonPath("$.[*].action").value(hasItem(DEFAULT_ACTION)))
            .andExpect(jsonPath("$.[*].entityValue").value(hasItem(DEFAULT_ENTITY_VALUE)))
            .andExpect(jsonPath("$.[*].commitVersion").value(hasItem(DEFAULT_COMMIT_VERSION)))
            .andExpect(jsonPath("$.[*].modifiedBy").value(hasItem(DEFAULT_MODIFIED_BY)))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));

        // Check, that the count call also returns 1
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultEntityAuditEventShouldNotBeFound(String filter) throws Exception {
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingEntityAuditEvent() throws Exception {
        // Get the entityAuditEvent
        restEntityAuditEventMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEntityAuditEvent() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        entityAuditEventSearchRepository.save(entityAuditEvent);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());

        // Update the entityAuditEvent
        EntityAuditEvent updatedEntityAuditEvent = entityAuditEventRepository.findById(entityAuditEvent.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEntityAuditEvent are not directly saved in db
        em.detach(updatedEntityAuditEvent);
        updatedEntityAuditEvent
            .entityId(UPDATED_ENTITY_ID)
            .entityType(UPDATED_ENTITY_TYPE)
            .action(UPDATED_ACTION)
            .entityValue(UPDATED_ENTITY_VALUE)
            .commitVersion(UPDATED_COMMIT_VERSION)
            .modifiedBy(UPDATED_MODIFIED_BY)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restEntityAuditEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedEntityAuditEvent.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedEntityAuditEvent))
            )
            .andExpect(status().isOk());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEntityAuditEventToMatchAllProperties(updatedEntityAuditEvent);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<EntityAuditEvent> entityAuditEventSearchList = Streamable.of(entityAuditEventSearchRepository.findAll()).toList();
                EntityAuditEvent testEntityAuditEventSearch = entityAuditEventSearchList.get(searchDatabaseSizeAfter - 1);

                assertEntityAuditEventAllPropertiesEquals(testEntityAuditEventSearch, updatedEntityAuditEvent);
            });
    }

    @Test
    @Transactional
    void putNonExistingEntityAuditEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        entityAuditEvent.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEntityAuditEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, entityAuditEvent.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchEntityAuditEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        entityAuditEvent.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntityAuditEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEntityAuditEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        entityAuditEvent.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntityAuditEventMockMvc
            .perform(
                put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateEntityAuditEventWithPatch() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the entityAuditEvent using partial update
        EntityAuditEvent partialUpdatedEntityAuditEvent = new EntityAuditEvent();
        partialUpdatedEntityAuditEvent.setId(entityAuditEvent.getId());

        partialUpdatedEntityAuditEvent
            .entityId(UPDATED_ENTITY_ID)
            .action(UPDATED_ACTION)
            .commitVersion(UPDATED_COMMIT_VERSION)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restEntityAuditEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEntityAuditEvent.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEntityAuditEvent))
            )
            .andExpect(status().isOk());

        // Validate the EntityAuditEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEntityAuditEventUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEntityAuditEvent, entityAuditEvent),
            getPersistedEntityAuditEvent(entityAuditEvent)
        );
    }

    @Test
    @Transactional
    void fullUpdateEntityAuditEventWithPatch() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the entityAuditEvent using partial update
        EntityAuditEvent partialUpdatedEntityAuditEvent = new EntityAuditEvent();
        partialUpdatedEntityAuditEvent.setId(entityAuditEvent.getId());

        partialUpdatedEntityAuditEvent
            .entityId(UPDATED_ENTITY_ID)
            .entityType(UPDATED_ENTITY_TYPE)
            .action(UPDATED_ACTION)
            .entityValue(UPDATED_ENTITY_VALUE)
            .commitVersion(UPDATED_COMMIT_VERSION)
            .modifiedBy(UPDATED_MODIFIED_BY)
            .modifiedDate(UPDATED_MODIFIED_DATE);

        restEntityAuditEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEntityAuditEvent.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEntityAuditEvent))
            )
            .andExpect(status().isOk());

        // Validate the EntityAuditEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEntityAuditEventUpdatableFieldsEquals(
            partialUpdatedEntityAuditEvent,
            getPersistedEntityAuditEvent(partialUpdatedEntityAuditEvent)
        );
    }

    @Test
    @Transactional
    void patchNonExistingEntityAuditEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        entityAuditEvent.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEntityAuditEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, entityAuditEvent.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEntityAuditEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        entityAuditEvent.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntityAuditEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isBadRequest());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEntityAuditEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        entityAuditEvent.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEntityAuditEventMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(entityAuditEvent))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the EntityAuditEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteEntityAuditEvent() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);
        entityAuditEventRepository.save(entityAuditEvent);
        entityAuditEventSearchRepository.save(entityAuditEvent);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the entityAuditEvent
        restEntityAuditEventMockMvc
            .perform(delete(ENTITY_API_URL_ID, entityAuditEvent.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(entityAuditEventSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchEntityAuditEvent() throws Exception {
        // Initialize the database
        insertedEntityAuditEvent = entityAuditEventRepository.saveAndFlush(entityAuditEvent);
        entityAuditEventSearchRepository.save(entityAuditEvent);

        // Search the entityAuditEvent
        restEntityAuditEventMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + entityAuditEvent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(entityAuditEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].entityId").value(hasItem(DEFAULT_ENTITY_ID.intValue())))
            .andExpect(jsonPath("$.[*].entityType").value(hasItem(DEFAULT_ENTITY_TYPE)))
            .andExpect(jsonPath("$.[*].action").value(hasItem(DEFAULT_ACTION)))
            .andExpect(jsonPath("$.[*].entityValue").value(hasItem(DEFAULT_ENTITY_VALUE.toString())))
            .andExpect(jsonPath("$.[*].commitVersion").value(hasItem(DEFAULT_COMMIT_VERSION)))
            .andExpect(jsonPath("$.[*].modifiedBy").value(hasItem(DEFAULT_MODIFIED_BY)))
            .andExpect(jsonPath("$.[*].modifiedDate").value(hasItem(DEFAULT_MODIFIED_DATE.toString())));
    }

    protected long getRepositoryCount() {
        return entityAuditEventRepository.count();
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

    protected EntityAuditEvent getPersistedEntityAuditEvent(EntityAuditEvent entityAuditEvent) {
        return entityAuditEventRepository.findById(entityAuditEvent.getId()).orElseThrow();
    }

    protected void assertPersistedEntityAuditEventToMatchAllProperties(EntityAuditEvent expectedEntityAuditEvent) {
        assertEntityAuditEventAllPropertiesEquals(expectedEntityAuditEvent, getPersistedEntityAuditEvent(expectedEntityAuditEvent));
    }

    protected void assertPersistedEntityAuditEventToMatchUpdatableProperties(EntityAuditEvent expectedEntityAuditEvent) {
        assertEntityAuditEventAllUpdatablePropertiesEquals(
            expectedEntityAuditEvent,
            getPersistedEntityAuditEvent(expectedEntityAuditEvent)
        );
    }
}
