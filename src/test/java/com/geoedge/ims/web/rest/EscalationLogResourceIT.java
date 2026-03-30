package com.geoedge.ims.web.rest;

import static com.geoedge.ims.domain.EscalationLogAsserts.*;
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
import com.geoedge.ims.domain.EscalationLog;
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.domain.enumeration.EscalationReason;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.repository.EscalationLogRepository;
import com.geoedge.ims.repository.search.EscalationLogSearchRepository;
import com.geoedge.ims.service.EscalationLogService;
import com.geoedge.ims.service.dto.EscalationLogDTO;
import com.geoedge.ims.service.mapper.EscalationLogMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link EscalationLogResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class EscalationLogResourceIT {

    private static final InquiryLevel DEFAULT_FROM_LEVEL = InquiryLevel.LEVEL_1;
    private static final InquiryLevel UPDATED_FROM_LEVEL = InquiryLevel.LEVEL_2;

    private static final InquiryLevel DEFAULT_TO_LEVEL = InquiryLevel.LEVEL_1;
    private static final InquiryLevel UPDATED_TO_LEVEL = InquiryLevel.LEVEL_2;

    private static final EscalationReason DEFAULT_REASON = EscalationReason.UNRESOLVED_WITHIN_SLA;
    private static final EscalationReason UPDATED_REASON = EscalationReason.REQUIRES_HIGHER_EXPERTISE;

    private static final String DEFAULT_DETAILS = "AAAAAAAAAA";
    private static final String UPDATED_DETAILS = "BBBBBBBBBB";

    private static final Instant DEFAULT_ESCALATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ESCALATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/escalation-logs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/escalation-logs/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EscalationLogRepository escalationLogRepository;

    @Mock
    private EscalationLogRepository escalationLogRepositoryMock;

    @Autowired
    private EscalationLogMapper escalationLogMapper;

    @Mock
    private EscalationLogService escalationLogServiceMock;

    @Autowired
    private EscalationLogSearchRepository escalationLogSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEscalationLogMockMvc;

    private EscalationLog escalationLog;

    private EscalationLog insertedEscalationLog;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EscalationLog createEntity(EntityManager em) {
        EscalationLog escalationLog = new EscalationLog()
            .fromLevel(DEFAULT_FROM_LEVEL)
            .toLevel(DEFAULT_TO_LEVEL)
            .reason(DEFAULT_REASON)
            .details(DEFAULT_DETAILS)
            .escalatedAt(DEFAULT_ESCALATED_AT);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        escalationLog.setEscalatedBy(userProfile);
        // Add required entity
        Ticket ticket;
        if (TestUtil.findAll(em, Ticket.class).isEmpty()) {
            ticket = TicketResourceIT.createEntity(em);
            em.persist(ticket);
            em.flush();
        } else {
            ticket = TestUtil.findAll(em, Ticket.class).get(0);
        }
        escalationLog.setTicket(ticket);
        return escalationLog;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EscalationLog createUpdatedEntity(EntityManager em) {
        EscalationLog updatedEscalationLog = new EscalationLog()
            .fromLevel(UPDATED_FROM_LEVEL)
            .toLevel(UPDATED_TO_LEVEL)
            .reason(UPDATED_REASON)
            .details(UPDATED_DETAILS)
            .escalatedAt(UPDATED_ESCALATED_AT);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createUpdatedEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        updatedEscalationLog.setEscalatedBy(userProfile);
        // Add required entity
        Ticket ticket;
        if (TestUtil.findAll(em, Ticket.class).isEmpty()) {
            ticket = TicketResourceIT.createUpdatedEntity(em);
            em.persist(ticket);
            em.flush();
        } else {
            ticket = TestUtil.findAll(em, Ticket.class).get(0);
        }
        updatedEscalationLog.setTicket(ticket);
        return updatedEscalationLog;
    }

    @BeforeEach
    void initTest() {
        escalationLog = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedEscalationLog != null) {
            escalationLogRepository.delete(insertedEscalationLog);
            escalationLogSearchRepository.delete(insertedEscalationLog);
            insertedEscalationLog = null;
        }
    }

    @Test
    @Transactional
    void createEscalationLog() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);
        var returnedEscalationLogDTO = om.readValue(
            restEscalationLogMockMvc
                .perform(
                    post(ENTITY_API_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsBytes(escalationLogDTO))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EscalationLogDTO.class
        );

        // Validate the EscalationLog in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEscalationLog = escalationLogMapper.toEntity(returnedEscalationLogDTO);
        assertEscalationLogUpdatableFieldsEquals(returnedEscalationLog, getPersistedEscalationLog(returnedEscalationLog));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedEscalationLog = returnedEscalationLog;
    }

    @Test
    @Transactional
    void createEscalationLogWithExistingId() throws Exception {
        // Create the EscalationLog with an existing ID
        escalationLog.setId(1L);
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restEscalationLogMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFromLevelIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        // set the field null
        escalationLog.setFromLevel(null);

        // Create the EscalationLog, which fails.
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        restEscalationLogMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkToLevelIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        // set the field null
        escalationLog.setToLevel(null);

        // Create the EscalationLog, which fails.
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        restEscalationLogMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReasonIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        // set the field null
        escalationLog.setReason(null);

        // Create the EscalationLog, which fails.
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        restEscalationLogMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEscalatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        // set the field null
        escalationLog.setEscalatedAt(null);

        // Create the EscalationLog, which fails.
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        restEscalationLogMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllEscalationLogs() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList
        restEscalationLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(escalationLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].fromLevel").value(hasItem(DEFAULT_FROM_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].toLevel").value(hasItem(DEFAULT_TO_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON.toString())))
            .andExpect(jsonPath("$.[*].details").value(hasItem(DEFAULT_DETAILS)))
            .andExpect(jsonPath("$.[*].escalatedAt").value(hasItem(DEFAULT_ESCALATED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEscalationLogsWithEagerRelationshipsIsEnabled() throws Exception {
        when(escalationLogServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEscalationLogMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(escalationLogServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEscalationLogsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(escalationLogServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEscalationLogMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(escalationLogRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getEscalationLog() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get the escalationLog
        restEscalationLogMockMvc
            .perform(get(ENTITY_API_URL_ID, escalationLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(escalationLog.getId().intValue()))
            .andExpect(jsonPath("$.fromLevel").value(DEFAULT_FROM_LEVEL.toString()))
            .andExpect(jsonPath("$.toLevel").value(DEFAULT_TO_LEVEL.toString()))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON.toString()))
            .andExpect(jsonPath("$.details").value(DEFAULT_DETAILS))
            .andExpect(jsonPath("$.escalatedAt").value(DEFAULT_ESCALATED_AT.toString()));
    }

    @Test
    @Transactional
    void getEscalationLogsByIdFiltering() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        Long id = escalationLog.getId();

        defaultEscalationLogFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultEscalationLogFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultEscalationLogFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByFromLevelIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where fromLevel equals to
        defaultEscalationLogFiltering("fromLevel.equals=" + DEFAULT_FROM_LEVEL, "fromLevel.equals=" + UPDATED_FROM_LEVEL);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByFromLevelIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where fromLevel in
        defaultEscalationLogFiltering(
            "fromLevel.in=" + DEFAULT_FROM_LEVEL + "," + UPDATED_FROM_LEVEL,
            "fromLevel.in=" + UPDATED_FROM_LEVEL
        );
    }

    @Test
    @Transactional
    void getAllEscalationLogsByFromLevelIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where fromLevel is not null
        defaultEscalationLogFiltering("fromLevel.specified=true", "fromLevel.specified=false");
    }

    @Test
    @Transactional
    void getAllEscalationLogsByToLevelIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where toLevel equals to
        defaultEscalationLogFiltering("toLevel.equals=" + DEFAULT_TO_LEVEL, "toLevel.equals=" + UPDATED_TO_LEVEL);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByToLevelIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where toLevel in
        defaultEscalationLogFiltering("toLevel.in=" + DEFAULT_TO_LEVEL + "," + UPDATED_TO_LEVEL, "toLevel.in=" + UPDATED_TO_LEVEL);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByToLevelIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where toLevel is not null
        defaultEscalationLogFiltering("toLevel.specified=true", "toLevel.specified=false");
    }

    @Test
    @Transactional
    void getAllEscalationLogsByReasonIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where reason equals to
        defaultEscalationLogFiltering("reason.equals=" + DEFAULT_REASON, "reason.equals=" + UPDATED_REASON);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByReasonIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where reason in
        defaultEscalationLogFiltering("reason.in=" + DEFAULT_REASON + "," + UPDATED_REASON, "reason.in=" + UPDATED_REASON);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByReasonIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where reason is not null
        defaultEscalationLogFiltering("reason.specified=true", "reason.specified=false");
    }

    @Test
    @Transactional
    void getAllEscalationLogsByEscalatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where escalatedAt equals to
        defaultEscalationLogFiltering("escalatedAt.equals=" + DEFAULT_ESCALATED_AT, "escalatedAt.equals=" + UPDATED_ESCALATED_AT);
    }

    @Test
    @Transactional
    void getAllEscalationLogsByEscalatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where escalatedAt in
        defaultEscalationLogFiltering(
            "escalatedAt.in=" + DEFAULT_ESCALATED_AT + "," + UPDATED_ESCALATED_AT,
            "escalatedAt.in=" + UPDATED_ESCALATED_AT
        );
    }

    @Test
    @Transactional
    void getAllEscalationLogsByEscalatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        // Get all the escalationLogList where escalatedAt is not null
        defaultEscalationLogFiltering("escalatedAt.specified=true", "escalatedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllEscalationLogsByEscalatedByIsEqualToSomething() throws Exception {
        UserProfile escalatedBy;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            escalationLogRepository.saveAndFlush(escalationLog);
            escalatedBy = UserProfileResourceIT.createEntity();
        } else {
            escalatedBy = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(escalatedBy);
        em.flush();
        escalationLog.setEscalatedBy(escalatedBy);
        escalationLogRepository.saveAndFlush(escalationLog);
        Long escalatedById = escalatedBy.getId();
        // Get all the escalationLogList where escalatedBy equals to escalatedById
        defaultEscalationLogShouldBeFound("escalatedById.equals=" + escalatedById);

        // Get all the escalationLogList where escalatedBy equals to (escalatedById + 1)
        defaultEscalationLogShouldNotBeFound("escalatedById.equals=" + (escalatedById + 1));
    }

    @Test
    @Transactional
    void getAllEscalationLogsByAssignedToIsEqualToSomething() throws Exception {
        UserProfile assignedTo;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            escalationLogRepository.saveAndFlush(escalationLog);
            assignedTo = UserProfileResourceIT.createEntity();
        } else {
            assignedTo = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(assignedTo);
        em.flush();
        escalationLog.setAssignedTo(assignedTo);
        escalationLogRepository.saveAndFlush(escalationLog);
        Long assignedToId = assignedTo.getId();
        // Get all the escalationLogList where assignedTo equals to assignedToId
        defaultEscalationLogShouldBeFound("assignedToId.equals=" + assignedToId);

        // Get all the escalationLogList where assignedTo equals to (assignedToId + 1)
        defaultEscalationLogShouldNotBeFound("assignedToId.equals=" + (assignedToId + 1));
    }

    @Test
    @Transactional
    void getAllEscalationLogsByTicketIsEqualToSomething() throws Exception {
        Ticket ticket;
        if (TestUtil.findAll(em, Ticket.class).isEmpty()) {
            escalationLogRepository.saveAndFlush(escalationLog);
            ticket = TicketResourceIT.createEntity(em);
        } else {
            ticket = TestUtil.findAll(em, Ticket.class).get(0);
        }
        em.persist(ticket);
        em.flush();
        escalationLog.setTicket(ticket);
        escalationLogRepository.saveAndFlush(escalationLog);
        Long ticketId = ticket.getId();
        // Get all the escalationLogList where ticket equals to ticketId
        defaultEscalationLogShouldBeFound("ticketId.equals=" + ticketId);

        // Get all the escalationLogList where ticket equals to (ticketId + 1)
        defaultEscalationLogShouldNotBeFound("ticketId.equals=" + (ticketId + 1));
    }

    private void defaultEscalationLogFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultEscalationLogShouldBeFound(shouldBeFound);
        defaultEscalationLogShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultEscalationLogShouldBeFound(String filter) throws Exception {
        restEscalationLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(escalationLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].fromLevel").value(hasItem(DEFAULT_FROM_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].toLevel").value(hasItem(DEFAULT_TO_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON.toString())))
            .andExpect(jsonPath("$.[*].details").value(hasItem(DEFAULT_DETAILS)))
            .andExpect(jsonPath("$.[*].escalatedAt").value(hasItem(DEFAULT_ESCALATED_AT.toString())));

        // Check, that the count call also returns 1
        restEscalationLogMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultEscalationLogShouldNotBeFound(String filter) throws Exception {
        restEscalationLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restEscalationLogMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingEscalationLog() throws Exception {
        // Get the escalationLog
        restEscalationLogMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEscalationLog() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        escalationLogSearchRepository.save(escalationLog);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());

        // Update the escalationLog
        EscalationLog updatedEscalationLog = escalationLogRepository.findById(escalationLog.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEscalationLog are not directly saved in db
        em.detach(updatedEscalationLog);
        updatedEscalationLog
            .fromLevel(UPDATED_FROM_LEVEL)
            .toLevel(UPDATED_TO_LEVEL)
            .reason(UPDATED_REASON)
            .details(UPDATED_DETAILS)
            .escalatedAt(UPDATED_ESCALATED_AT);
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(updatedEscalationLog);

        restEscalationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, escalationLogDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isOk());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEscalationLogToMatchAllProperties(updatedEscalationLog);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<EscalationLog> escalationLogSearchList = Streamable.of(escalationLogSearchRepository.findAll()).toList();
                EscalationLog testEscalationLogSearch = escalationLogSearchList.get(searchDatabaseSizeAfter - 1);

                assertEscalationLogAllPropertiesEquals(testEscalationLogSearch, updatedEscalationLog);
            });
    }

    @Test
    @Transactional
    void putNonExistingEscalationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        escalationLog.setId(longCount.incrementAndGet());

        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEscalationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, escalationLogDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchEscalationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        escalationLog.setId(longCount.incrementAndGet());

        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEscalationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEscalationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        escalationLog.setId(longCount.incrementAndGet());

        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEscalationLogMockMvc
            .perform(
                put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateEscalationLogWithPatch() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the escalationLog using partial update
        EscalationLog partialUpdatedEscalationLog = new EscalationLog();
        partialUpdatedEscalationLog.setId(escalationLog.getId());

        partialUpdatedEscalationLog.details(UPDATED_DETAILS).escalatedAt(UPDATED_ESCALATED_AT);

        restEscalationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEscalationLog.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEscalationLog))
            )
            .andExpect(status().isOk());

        // Validate the EscalationLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEscalationLogUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEscalationLog, escalationLog),
            getPersistedEscalationLog(escalationLog)
        );
    }

    @Test
    @Transactional
    void fullUpdateEscalationLogWithPatch() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the escalationLog using partial update
        EscalationLog partialUpdatedEscalationLog = new EscalationLog();
        partialUpdatedEscalationLog.setId(escalationLog.getId());

        partialUpdatedEscalationLog
            .fromLevel(UPDATED_FROM_LEVEL)
            .toLevel(UPDATED_TO_LEVEL)
            .reason(UPDATED_REASON)
            .details(UPDATED_DETAILS)
            .escalatedAt(UPDATED_ESCALATED_AT);

        restEscalationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEscalationLog.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEscalationLog))
            )
            .andExpect(status().isOk());

        // Validate the EscalationLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEscalationLogUpdatableFieldsEquals(partialUpdatedEscalationLog, getPersistedEscalationLog(partialUpdatedEscalationLog));
    }

    @Test
    @Transactional
    void patchNonExistingEscalationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        escalationLog.setId(longCount.incrementAndGet());

        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEscalationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, escalationLogDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEscalationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        escalationLog.setId(longCount.incrementAndGet());

        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEscalationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEscalationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        escalationLog.setId(longCount.incrementAndGet());

        // Create the EscalationLog
        EscalationLogDTO escalationLogDTO = escalationLogMapper.toDto(escalationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEscalationLogMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(escalationLogDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the EscalationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteEscalationLog() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);
        escalationLogRepository.save(escalationLog);
        escalationLogSearchRepository.save(escalationLog);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the escalationLog
        restEscalationLogMockMvc
            .perform(delete(ENTITY_API_URL_ID, escalationLog.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(escalationLogSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchEscalationLog() throws Exception {
        // Initialize the database
        insertedEscalationLog = escalationLogRepository.saveAndFlush(escalationLog);
        escalationLogSearchRepository.save(escalationLog);

        // Search the escalationLog
        restEscalationLogMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + escalationLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(escalationLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].fromLevel").value(hasItem(DEFAULT_FROM_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].toLevel").value(hasItem(DEFAULT_TO_LEVEL.toString())))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON.toString())))
            .andExpect(jsonPath("$.[*].details").value(hasItem(DEFAULT_DETAILS.toString())))
            .andExpect(jsonPath("$.[*].escalatedAt").value(hasItem(DEFAULT_ESCALATED_AT.toString())));
    }

    protected long getRepositoryCount() {
        return escalationLogRepository.count();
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

    protected EscalationLog getPersistedEscalationLog(EscalationLog escalationLog) {
        return escalationLogRepository.findById(escalationLog.getId()).orElseThrow();
    }

    protected void assertPersistedEscalationLogToMatchAllProperties(EscalationLog expectedEscalationLog) {
        assertEscalationLogAllPropertiesEquals(expectedEscalationLog, getPersistedEscalationLog(expectedEscalationLog));
    }

    protected void assertPersistedEscalationLogToMatchUpdatableProperties(EscalationLog expectedEscalationLog) {
        assertEscalationLogAllUpdatablePropertiesEquals(expectedEscalationLog, getPersistedEscalationLog(expectedEscalationLog));
    }
}
