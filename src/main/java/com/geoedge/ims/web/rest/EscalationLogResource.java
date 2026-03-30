package com.geoedge.ims.web.rest;

import com.geoedge.ims.repository.EscalationLogRepository;
import com.geoedge.ims.service.EscalationLogQueryService;
import com.geoedge.ims.service.EscalationLogService;
import com.geoedge.ims.service.criteria.EscalationLogCriteria;
import com.geoedge.ims.service.dto.EscalationLogDTO;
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
 * REST controller for managing {@link com.geoedge.ims.domain.EscalationLog}.
 */
@RestController
@RequestMapping("/api/escalation-logs")
public class EscalationLogResource {

    private static final Logger LOG = LoggerFactory.getLogger(EscalationLogResource.class);

    private static final String ENTITY_NAME = "escalationLog";

    @Value("${jhipster.clientApp.name:quieryMS}")
    private String applicationName;

    private final EscalationLogService escalationLogService;

    private final EscalationLogRepository escalationLogRepository;

    private final EscalationLogQueryService escalationLogQueryService;

    public EscalationLogResource(
        EscalationLogService escalationLogService,
        EscalationLogRepository escalationLogRepository,
        EscalationLogQueryService escalationLogQueryService
    ) {
        this.escalationLogService = escalationLogService;
        this.escalationLogRepository = escalationLogRepository;
        this.escalationLogQueryService = escalationLogQueryService;
    }

    /**
     * {@code POST  /escalation-logs} : Create a new escalationLog.
     *
     * @param escalationLogDTO the escalationLogDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new escalationLogDTO, or with status {@code 400 (Bad Request)} if the escalationLog has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<EscalationLogDTO> createEscalationLog(@Valid @RequestBody EscalationLogDTO escalationLogDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save EscalationLog : {}", escalationLogDTO);
        if (escalationLogDTO.getId() != null) {
            throw new BadRequestAlertException("A new escalationLog cannot already have an ID", ENTITY_NAME, "idexists");
        }
        escalationLogDTO = escalationLogService.save(escalationLogDTO);
        return ResponseEntity.created(new URI("/api/escalation-logs/" + escalationLogDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, escalationLogDTO.getId().toString()))
            .body(escalationLogDTO);
    }

    /**
     * {@code PUT  /escalation-logs/:id} : Updates an existing escalationLog.
     *
     * @param id the id of the escalationLogDTO to save.
     * @param escalationLogDTO the escalationLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated escalationLogDTO,
     * or with status {@code 400 (Bad Request)} if the escalationLogDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the escalationLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<EscalationLogDTO> updateEscalationLog(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EscalationLogDTO escalationLogDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update EscalationLog : {}, {}", id, escalationLogDTO);
        if (escalationLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, escalationLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!escalationLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        escalationLogDTO = escalationLogService.update(escalationLogDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, escalationLogDTO.getId().toString()))
            .body(escalationLogDTO);
    }

    /**
     * {@code PATCH  /escalation-logs/:id} : Partial updates given fields of an existing escalationLog, field will ignore if it is null
     *
     * @param id the id of the escalationLogDTO to save.
     * @param escalationLogDTO the escalationLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated escalationLogDTO,
     * or with status {@code 400 (Bad Request)} if the escalationLogDTO is not valid,
     * or with status {@code 404 (Not Found)} if the escalationLogDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the escalationLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<EscalationLogDTO> partialUpdateEscalationLog(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EscalationLogDTO escalationLogDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update EscalationLog partially : {}, {}", id, escalationLogDTO);
        if (escalationLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, escalationLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!escalationLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<EscalationLogDTO> result = escalationLogService.partialUpdate(escalationLogDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, escalationLogDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /escalation-logs} : get all the Escalation Logs.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Escalation Logs in body.
     */
    @GetMapping("")
    public ResponseEntity<List<EscalationLogDTO>> getAllEscalationLogs(
        EscalationLogCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get EscalationLogs by criteria: {}", criteria);

        Page<EscalationLogDTO> page = escalationLogQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /escalation-logs/count} : count all the escalationLogs.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countEscalationLogs(EscalationLogCriteria criteria) {
        LOG.debug("REST request to count EscalationLogs by criteria: {}", criteria);
        return ResponseEntity.ok().body(escalationLogQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /escalation-logs/:id} : get the "id" escalationLog.
     *
     * @param id the id of the escalationLogDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the escalationLogDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EscalationLogDTO> getEscalationLog(@PathVariable("id") Long id) {
        LOG.debug("REST request to get EscalationLog : {}", id);
        Optional<EscalationLogDTO> escalationLogDTO = escalationLogService.findOne(id);
        return ResponseUtil.wrapOrNotFound(escalationLogDTO);
    }

    /**
     * {@code DELETE  /escalation-logs/:id} : delete the "id" escalationLog.
     *
     * @param id the id of the escalationLogDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEscalationLog(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete EscalationLog : {}", id);
        escalationLogService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /escalation-logs/_search?query=:query} : search for the escalationLog corresponding
     * to the query.
     *
     * @param query the query of the escalationLog search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<EscalationLogDTO>> searchEscalationLogs(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of EscalationLogs for query {}", query);
        try {
            Page<EscalationLogDTO> page = escalationLogService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}
