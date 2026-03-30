package com.geoedge.ims.web.rest;

import static com.geoedge.ims.domain.TicketCommentAsserts.*;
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
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.TicketComment;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.repository.TicketCommentRepository;
import com.geoedge.ims.repository.search.TicketCommentSearchRepository;
import com.geoedge.ims.service.TicketCommentService;
import com.geoedge.ims.service.dto.TicketCommentDTO;
import com.geoedge.ims.service.mapper.TicketCommentMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link TicketCommentResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TicketCommentResourceIT {

    private static final String DEFAULT_CONTENT = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_INTERNAL = false;
    private static final Boolean UPDATED_IS_INTERNAL = true;

    private static final String ENTITY_API_URL = "/api/ticket-comments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/ticket-comments/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TicketCommentRepository ticketCommentRepository;

    @Mock
    private TicketCommentRepository ticketCommentRepositoryMock;

    @Autowired
    private TicketCommentMapper ticketCommentMapper;

    @Mock
    private TicketCommentService ticketCommentServiceMock;

    @Autowired
    private TicketCommentSearchRepository ticketCommentSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTicketCommentMockMvc;

    private TicketComment ticketComment;

    private TicketComment insertedTicketComment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TicketComment createEntity(EntityManager em) {
        TicketComment ticketComment = new TicketComment().content(DEFAULT_CONTENT).isInternal(DEFAULT_IS_INTERNAL);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        ticketComment.setAuthor(userProfile);
        // Add required entity
        Ticket ticket;
        if (TestUtil.findAll(em, Ticket.class).isEmpty()) {
            ticket = TicketResourceIT.createEntity(em);
            em.persist(ticket);
            em.flush();
        } else {
            ticket = TestUtil.findAll(em, Ticket.class).get(0);
        }
        ticketComment.setTicket(ticket);
        return ticketComment;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TicketComment createUpdatedEntity(EntityManager em) {
        TicketComment updatedTicketComment = new TicketComment().content(UPDATED_CONTENT).isInternal(UPDATED_IS_INTERNAL);
        // Add required entity
        UserProfile userProfile;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            userProfile = UserProfileResourceIT.createUpdatedEntity();
            em.persist(userProfile);
            em.flush();
        } else {
            userProfile = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        updatedTicketComment.setAuthor(userProfile);
        // Add required entity
        Ticket ticket;
        if (TestUtil.findAll(em, Ticket.class).isEmpty()) {
            ticket = TicketResourceIT.createUpdatedEntity(em);
            em.persist(ticket);
            em.flush();
        } else {
            ticket = TestUtil.findAll(em, Ticket.class).get(0);
        }
        updatedTicketComment.setTicket(ticket);
        return updatedTicketComment;
    }

    @BeforeEach
    void initTest() {
        ticketComment = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedTicketComment != null) {
            ticketCommentRepository.delete(insertedTicketComment);
            ticketCommentSearchRepository.delete(insertedTicketComment);
            insertedTicketComment = null;
        }
    }

    @Test
    @Transactional
    void createTicketComment() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);
        var returnedTicketCommentDTO = om.readValue(
            restTicketCommentMockMvc
                .perform(
                    post(ENTITY_API_URL)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsBytes(ticketCommentDTO))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TicketCommentDTO.class
        );

        // Validate the TicketComment in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTicketComment = ticketCommentMapper.toEntity(returnedTicketCommentDTO);
        assertTicketCommentUpdatableFieldsEquals(returnedTicketComment, getPersistedTicketComment(returnedTicketComment));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedTicketComment = returnedTicketComment;
    }

    @Test
    @Transactional
    void createTicketCommentWithExistingId() throws Exception {
        // Create the TicketComment with an existing ID
        ticketComment.setId(1L);
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restTicketCommentMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkIsInternalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        // set the field null
        ticketComment.setIsInternal(null);

        // Create the TicketComment, which fails.
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        restTicketCommentMockMvc
            .perform(
                post(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllTicketComments() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        // Get all the ticketCommentList
        restTicketCommentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketComment.getId().intValue())))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].isInternal").value(hasItem(DEFAULT_IS_INTERNAL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTicketCommentsWithEagerRelationshipsIsEnabled() throws Exception {
        when(ticketCommentServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTicketCommentMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(ticketCommentServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTicketCommentsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(ticketCommentServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTicketCommentMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(ticketCommentRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTicketComment() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        // Get the ticketComment
        restTicketCommentMockMvc
            .perform(get(ENTITY_API_URL_ID, ticketComment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ticketComment.getId().intValue()))
            .andExpect(jsonPath("$.content").value(DEFAULT_CONTENT))
            .andExpect(jsonPath("$.isInternal").value(DEFAULT_IS_INTERNAL));
    }

    @Test
    @Transactional
    void getTicketCommentsByIdFiltering() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        Long id = ticketComment.getId();

        defaultTicketCommentFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTicketCommentFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTicketCommentFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTicketCommentsByIsInternalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        // Get all the ticketCommentList where isInternal equals to
        defaultTicketCommentFiltering("isInternal.equals=" + DEFAULT_IS_INTERNAL, "isInternal.equals=" + UPDATED_IS_INTERNAL);
    }

    @Test
    @Transactional
    void getAllTicketCommentsByIsInternalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        // Get all the ticketCommentList where isInternal in
        defaultTicketCommentFiltering(
            "isInternal.in=" + DEFAULT_IS_INTERNAL + "," + UPDATED_IS_INTERNAL,
            "isInternal.in=" + UPDATED_IS_INTERNAL
        );
    }

    @Test
    @Transactional
    void getAllTicketCommentsByIsInternalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        // Get all the ticketCommentList where isInternal is not null
        defaultTicketCommentFiltering("isInternal.specified=true", "isInternal.specified=false");
    }

    @Test
    @Transactional
    void getAllTicketCommentsByAuthorIsEqualToSomething() throws Exception {
        UserProfile author;
        if (TestUtil.findAll(em, UserProfile.class).isEmpty()) {
            ticketCommentRepository.saveAndFlush(ticketComment);
            author = UserProfileResourceIT.createEntity();
        } else {
            author = TestUtil.findAll(em, UserProfile.class).get(0);
        }
        em.persist(author);
        em.flush();
        ticketComment.setAuthor(author);
        ticketCommentRepository.saveAndFlush(ticketComment);
        Long authorId = author.getId();
        // Get all the ticketCommentList where author equals to authorId
        defaultTicketCommentShouldBeFound("authorId.equals=" + authorId);

        // Get all the ticketCommentList where author equals to (authorId + 1)
        defaultTicketCommentShouldNotBeFound("authorId.equals=" + (authorId + 1));
    }

    @Test
    @Transactional
    void getAllTicketCommentsByTicketIsEqualToSomething() throws Exception {
        Ticket ticket;
        if (TestUtil.findAll(em, Ticket.class).isEmpty()) {
            ticketCommentRepository.saveAndFlush(ticketComment);
            ticket = TicketResourceIT.createEntity(em);
        } else {
            ticket = TestUtil.findAll(em, Ticket.class).get(0);
        }
        em.persist(ticket);
        em.flush();
        ticketComment.setTicket(ticket);
        ticketCommentRepository.saveAndFlush(ticketComment);
        Long ticketId = ticket.getId();
        // Get all the ticketCommentList where ticket equals to ticketId
        defaultTicketCommentShouldBeFound("ticketId.equals=" + ticketId);

        // Get all the ticketCommentList where ticket equals to (ticketId + 1)
        defaultTicketCommentShouldNotBeFound("ticketId.equals=" + (ticketId + 1));
    }

    private void defaultTicketCommentFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTicketCommentShouldBeFound(shouldBeFound);
        defaultTicketCommentShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTicketCommentShouldBeFound(String filter) throws Exception {
        restTicketCommentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketComment.getId().intValue())))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT)))
            .andExpect(jsonPath("$.[*].isInternal").value(hasItem(DEFAULT_IS_INTERNAL)));

        // Check, that the count call also returns 1
        restTicketCommentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTicketCommentShouldNotBeFound(String filter) throws Exception {
        restTicketCommentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTicketCommentMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTicketComment() throws Exception {
        // Get the ticketComment
        restTicketCommentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTicketComment() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        ticketCommentSearchRepository.save(ticketComment);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());

        // Update the ticketComment
        TicketComment updatedTicketComment = ticketCommentRepository.findById(ticketComment.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTicketComment are not directly saved in db
        em.detach(updatedTicketComment);
        updatedTicketComment.content(UPDATED_CONTENT).isInternal(UPDATED_IS_INTERNAL);
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(updatedTicketComment);

        restTicketCommentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ticketCommentDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isOk());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTicketCommentToMatchAllProperties(updatedTicketComment);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<TicketComment> ticketCommentSearchList = Streamable.of(ticketCommentSearchRepository.findAll()).toList();
                TicketComment testTicketCommentSearch = ticketCommentSearchList.get(searchDatabaseSizeAfter - 1);

                assertTicketCommentAllPropertiesEquals(testTicketCommentSearch, updatedTicketComment);
            });
    }

    @Test
    @Transactional
    void putNonExistingTicketComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        ticketComment.setId(longCount.incrementAndGet());

        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTicketCommentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ticketCommentDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchTicketComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        ticketComment.setId(longCount.incrementAndGet());

        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketCommentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTicketComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        ticketComment.setId(longCount.incrementAndGet());

        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketCommentMockMvc
            .perform(
                put(ENTITY_API_URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateTicketCommentWithPatch() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ticketComment using partial update
        TicketComment partialUpdatedTicketComment = new TicketComment();
        partialUpdatedTicketComment.setId(ticketComment.getId());

        partialUpdatedTicketComment.isInternal(UPDATED_IS_INTERNAL);

        restTicketCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTicketComment.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTicketComment))
            )
            .andExpect(status().isOk());

        // Validate the TicketComment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTicketCommentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTicketComment, ticketComment),
            getPersistedTicketComment(ticketComment)
        );
    }

    @Test
    @Transactional
    void fullUpdateTicketCommentWithPatch() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ticketComment using partial update
        TicketComment partialUpdatedTicketComment = new TicketComment();
        partialUpdatedTicketComment.setId(ticketComment.getId());

        partialUpdatedTicketComment.content(UPDATED_CONTENT).isInternal(UPDATED_IS_INTERNAL);

        restTicketCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTicketComment.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTicketComment))
            )
            .andExpect(status().isOk());

        // Validate the TicketComment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTicketCommentUpdatableFieldsEquals(partialUpdatedTicketComment, getPersistedTicketComment(partialUpdatedTicketComment));
    }

    @Test
    @Transactional
    void patchNonExistingTicketComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        ticketComment.setId(longCount.incrementAndGet());

        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTicketCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ticketCommentDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTicketComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        ticketComment.setId(longCount.incrementAndGet());

        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTicketComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        ticketComment.setId(longCount.incrementAndGet());

        // Create the TicketComment
        TicketCommentDTO ticketCommentDTO = ticketCommentMapper.toDto(ticketComment);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTicketCommentMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ticketCommentDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the TicketComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteTicketComment() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);
        ticketCommentRepository.save(ticketComment);
        ticketCommentSearchRepository.save(ticketComment);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ticketComment
        restTicketCommentMockMvc
            .perform(delete(ENTITY_API_URL_ID, ticketComment.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ticketCommentSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchTicketComment() throws Exception {
        // Initialize the database
        insertedTicketComment = ticketCommentRepository.saveAndFlush(ticketComment);
        ticketCommentSearchRepository.save(ticketComment);

        // Search the ticketComment
        restTicketCommentMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ticketComment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ticketComment.getId().intValue())))
            .andExpect(jsonPath("$.[*].content").value(hasItem(DEFAULT_CONTENT.toString())))
            .andExpect(jsonPath("$.[*].isInternal").value(hasItem(DEFAULT_IS_INTERNAL)));
    }

    protected long getRepositoryCount() {
        return ticketCommentRepository.count();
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

    protected TicketComment getPersistedTicketComment(TicketComment ticketComment) {
        return ticketCommentRepository.findById(ticketComment.getId()).orElseThrow();
    }

    protected void assertPersistedTicketCommentToMatchAllProperties(TicketComment expectedTicketComment) {
        assertTicketCommentAllPropertiesEquals(expectedTicketComment, getPersistedTicketComment(expectedTicketComment));
    }

    protected void assertPersistedTicketCommentToMatchUpdatableProperties(TicketComment expectedTicketComment) {
        assertTicketCommentAllUpdatablePropertiesEquals(expectedTicketComment, getPersistedTicketComment(expectedTicketComment));
    }
}
