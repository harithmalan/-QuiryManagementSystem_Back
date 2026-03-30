package com.geoedge.ims.web.rest;

import com.geoedge.ims.repository.SlaConfigurationRepository;
import com.geoedge.ims.service.SlaConfigurationQueryService;
import com.geoedge.ims.service.SlaConfigurationService;
import com.geoedge.ims.service.criteria.SlaConfigurationCriteria;
import com.geoedge.ims.service.dto.SlaConfigurationDTO;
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
 * REST controller for managing {@link com.geoedge.ims.domain.SlaConfiguration}.
 */
@RestController
@RequestMapping("/api/sla-configurations")
public class SlaConfigurationResource {

    private static final Logger LOG = LoggerFactory.getLogger(SlaConfigurationResource.class);

    private static final String ENTITY_NAME = "slaConfiguration";

    @Value("${jhipster.clientApp.name:quieryMS}")
    private String applicationName;

    private final SlaConfigurationService slaConfigurationService;

    private final SlaConfigurationRepository slaConfigurationRepository;

    private final SlaConfigurationQueryService slaConfigurationQueryService;

    public SlaConfigurationResource(
        SlaConfigurationService slaConfigurationService,
        SlaConfigurationRepository slaConfigurationRepository,
        SlaConfigurationQueryService slaConfigurationQueryService
    ) {
        this.slaConfigurationService = slaConfigurationService;
        this.slaConfigurationRepository = slaConfigurationRepository;
        this.slaConfigurationQueryService = slaConfigurationQueryService;
    }

    /**
     * {@code POST  /sla-configurations} : Create a new slaConfiguration.
     *
     * @param slaConfigurationDTO the slaConfigurationDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new slaConfigurationDTO, or with status {@code 400 (Bad Request)} if the slaConfiguration has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SlaConfigurationDTO> createSlaConfiguration(@Valid @RequestBody SlaConfigurationDTO slaConfigurationDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save SlaConfiguration : {}", slaConfigurationDTO);
        if (slaConfigurationDTO.getId() != null) {
            throw new BadRequestAlertException("A new slaConfiguration cannot already have an ID", ENTITY_NAME, "idexists");
        }
        slaConfigurationDTO = slaConfigurationService.save(slaConfigurationDTO);
        return ResponseEntity.created(new URI("/api/sla-configurations/" + slaConfigurationDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, slaConfigurationDTO.getId().toString()))
            .body(slaConfigurationDTO);
    }

    /**
     * {@code PUT  /sla-configurations/:id} : Updates an existing slaConfiguration.
     *
     * @param id the id of the slaConfigurationDTO to save.
     * @param slaConfigurationDTO the slaConfigurationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated slaConfigurationDTO,
     * or with status {@code 400 (Bad Request)} if the slaConfigurationDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the slaConfigurationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SlaConfigurationDTO> updateSlaConfiguration(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SlaConfigurationDTO slaConfigurationDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update SlaConfiguration : {}, {}", id, slaConfigurationDTO);
        if (slaConfigurationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, slaConfigurationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!slaConfigurationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        slaConfigurationDTO = slaConfigurationService.update(slaConfigurationDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, slaConfigurationDTO.getId().toString()))
            .body(slaConfigurationDTO);
    }

    /**
     * {@code PATCH  /sla-configurations/:id} : Partial updates given fields of an existing slaConfiguration, field will ignore if it is null
     *
     * @param id the id of the slaConfigurationDTO to save.
     * @param slaConfigurationDTO the slaConfigurationDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated slaConfigurationDTO,
     * or with status {@code 400 (Bad Request)} if the slaConfigurationDTO is not valid,
     * or with status {@code 404 (Not Found)} if the slaConfigurationDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the slaConfigurationDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SlaConfigurationDTO> partialUpdateSlaConfiguration(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SlaConfigurationDTO slaConfigurationDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update SlaConfiguration partially : {}, {}", id, slaConfigurationDTO);
        if (slaConfigurationDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, slaConfigurationDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!slaConfigurationRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SlaConfigurationDTO> result = slaConfigurationService.partialUpdate(slaConfigurationDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, slaConfigurationDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /sla-configurations} : get all the Sla Configurations.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Sla Configurations in body.
     */
    @GetMapping("")
    public ResponseEntity<List<SlaConfigurationDTO>> getAllSlaConfigurations(
        SlaConfigurationCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get SlaConfigurations by criteria: {}", criteria);

        Page<SlaConfigurationDTO> page = slaConfigurationQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /sla-configurations/count} : count all the slaConfigurations.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countSlaConfigurations(SlaConfigurationCriteria criteria) {
        LOG.debug("REST request to count SlaConfigurations by criteria: {}", criteria);
        return ResponseEntity.ok().body(slaConfigurationQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /sla-configurations/:id} : get the "id" slaConfiguration.
     *
     * @param id the id of the slaConfigurationDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the slaConfigurationDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SlaConfigurationDTO> getSlaConfiguration(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SlaConfiguration : {}", id);
        Optional<SlaConfigurationDTO> slaConfigurationDTO = slaConfigurationService.findOne(id);
        return ResponseUtil.wrapOrNotFound(slaConfigurationDTO);
    }

    /**
     * {@code DELETE  /sla-configurations/:id} : delete the "id" slaConfiguration.
     *
     * @param id the id of the slaConfigurationDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSlaConfiguration(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SlaConfiguration : {}", id);
        slaConfigurationService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /sla-configurations/_search?query=:query} : search for the slaConfiguration corresponding
     * to the query.
     *
     * @param query the query of the slaConfiguration search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<SlaConfigurationDTO>> searchSlaConfigurations(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of SlaConfigurations for query {}", query);
        try {
            Page<SlaConfigurationDTO> page = slaConfigurationService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}
