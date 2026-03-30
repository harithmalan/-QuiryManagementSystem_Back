package com.geoedge.ims.web.rest;

import com.geoedge.ims.domain.EntityAuditEvent;
import com.geoedge.ims.repository.EntityAuditEventRepository;
import com.geoedge.ims.service.EntityAuditEventQueryService;
import com.geoedge.ims.service.EntityAuditEventService;
import com.geoedge.ims.service.criteria.EntityAuditEventCriteria;
import com.geoedge.ims.web.rest.errors.BadRequestAlertException;
import com.geoedge.ims.web.rest.errors.ElasticsearchExceptionMapper;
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
 * REST controller for managing {@link com.geoedge.ims.domain.EntityAuditEvent}.
 */
@RestController
@RequestMapping("/api/entity-audit-events")
public class EntityAuditEventResource {

    private static final Logger LOG = LoggerFactory.getLogger(EntityAuditEventResource.class);

    private static final String ENTITY_NAME = "entityAuditEvent";

    @Value("${jhipster.clientApp.name:quieryMS}")
    private String applicationName;

    private final EntityAuditEventService entityAuditEventService;

    private final EntityAuditEventRepository entityAuditEventRepository;

    private final EntityAuditEventQueryService entityAuditEventQueryService;

    public EntityAuditEventResource(
        EntityAuditEventService entityAuditEventService,
        EntityAuditEventRepository entityAuditEventRepository,
        EntityAuditEventQueryService entityAuditEventQueryService
    ) {
        this.entityAuditEventService = entityAuditEventService;
        this.entityAuditEventRepository = entityAuditEventRepository;
        this.entityAuditEventQueryService = entityAuditEventQueryService;
    }

    /**
     * {@code POST  /entity-audit-events} : Create a new entityAuditEvent.
     *
     * @param entityAuditEvent the entityAuditEvent to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new entityAuditEvent, or with status {@code 400 (Bad Request)} if the entityAuditEvent has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<EntityAuditEvent> createEntityAuditEvent(@Valid @RequestBody EntityAuditEvent entityAuditEvent)
        throws URISyntaxException {
        LOG.debug("REST request to save EntityAuditEvent : {}", entityAuditEvent);
        if (entityAuditEvent.getId() != null) {
            throw new BadRequestAlertException("A new entityAuditEvent cannot already have an ID", ENTITY_NAME, "idexists");
        }
        entityAuditEvent = entityAuditEventService.save(entityAuditEvent);
        return ResponseEntity.created(new URI("/api/entity-audit-events/" + entityAuditEvent.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, entityAuditEvent.getId().toString()))
            .body(entityAuditEvent);
    }

    /**
     * {@code PUT  /entity-audit-events/:id} : Updates an existing entityAuditEvent.
     *
     * @param id the id of the entityAuditEvent to save.
     * @param entityAuditEvent the entityAuditEvent to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated entityAuditEvent,
     * or with status {@code 400 (Bad Request)} if the entityAuditEvent is not valid,
     * or with status {@code 500 (Internal Server Error)} if the entityAuditEvent couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<EntityAuditEvent> updateEntityAuditEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EntityAuditEvent entityAuditEvent
    ) throws URISyntaxException {
        LOG.debug("REST request to update EntityAuditEvent : {}, {}", id, entityAuditEvent);
        if (entityAuditEvent.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, entityAuditEvent.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!entityAuditEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        entityAuditEvent = entityAuditEventService.update(entityAuditEvent);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, entityAuditEvent.getId().toString()))
            .body(entityAuditEvent);
    }

    /**
     * {@code PATCH  /entity-audit-events/:id} : Partial updates given fields of an existing entityAuditEvent, field will ignore if it is null
     *
     * @param id the id of the entityAuditEvent to save.
     * @param entityAuditEvent the entityAuditEvent to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated entityAuditEvent,
     * or with status {@code 400 (Bad Request)} if the entityAuditEvent is not valid,
     * or with status {@code 404 (Not Found)} if the entityAuditEvent is not found,
     * or with status {@code 500 (Internal Server Error)} if the entityAuditEvent couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<EntityAuditEvent> partialUpdateEntityAuditEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EntityAuditEvent entityAuditEvent
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update EntityAuditEvent partially : {}, {}", id, entityAuditEvent);
        if (entityAuditEvent.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, entityAuditEvent.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!entityAuditEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<EntityAuditEvent> result = entityAuditEventService.partialUpdate(entityAuditEvent);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, entityAuditEvent.getId().toString())
        );
    }

    /**
     * {@code GET  /entity-audit-events} : get all the Entity Audit Events.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Entity Audit Events in body.
     */
    @GetMapping("")
    public ResponseEntity<List<EntityAuditEvent>> getAllEntityAuditEvents(
        EntityAuditEventCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get EntityAuditEvents by criteria: {}", criteria);

        Page<EntityAuditEvent> page = entityAuditEventQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /entity-audit-events/count} : count all the entityAuditEvents.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countEntityAuditEvents(EntityAuditEventCriteria criteria) {
        LOG.debug("REST request to count EntityAuditEvents by criteria: {}", criteria);
        return ResponseEntity.ok().body(entityAuditEventQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /entity-audit-events/:id} : get the "id" entityAuditEvent.
     *
     * @param id the id of the entityAuditEvent to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the entityAuditEvent, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EntityAuditEvent> getEntityAuditEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to get EntityAuditEvent : {}", id);
        Optional<EntityAuditEvent> entityAuditEvent = entityAuditEventService.findOne(id);
        return ResponseUtil.wrapOrNotFound(entityAuditEvent);
    }

    /**
     * {@code DELETE  /entity-audit-events/:id} : delete the "id" entityAuditEvent.
     *
     * @param id the id of the entityAuditEvent to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEntityAuditEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete EntityAuditEvent : {}", id);
        entityAuditEventService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /entity-audit-events/_search?query=:query} : search for the entityAuditEvent corresponding
     * to the query.
     *
     * @param query the query of the entityAuditEvent search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<EntityAuditEvent>> searchEntityAuditEvents(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of EntityAuditEvents for query {}", query);
        try {
            Page<EntityAuditEvent> page = entityAuditEventService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}
