package com.geoedge.ims.service;

import com.geoedge.ims.domain.*; // for static metamodels
import com.geoedge.ims.domain.SlaConfiguration;
import com.geoedge.ims.repository.SlaConfigurationRepository;
import com.geoedge.ims.repository.search.SlaConfigurationSearchRepository;
import com.geoedge.ims.service.criteria.SlaConfigurationCriteria;
import com.geoedge.ims.service.dto.SlaConfigurationDTO;
import com.geoedge.ims.service.mapper.SlaConfigurationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link SlaConfiguration} entities in the database.
 * The main input is a {@link SlaConfigurationCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link SlaConfigurationDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SlaConfigurationQueryService extends QueryService<SlaConfiguration> {

    private static final Logger LOG = LoggerFactory.getLogger(SlaConfigurationQueryService.class);

    private final SlaConfigurationRepository slaConfigurationRepository;

    private final SlaConfigurationMapper slaConfigurationMapper;

    private final SlaConfigurationSearchRepository slaConfigurationSearchRepository;

    public SlaConfigurationQueryService(
        SlaConfigurationRepository slaConfigurationRepository,
        SlaConfigurationMapper slaConfigurationMapper,
        SlaConfigurationSearchRepository slaConfigurationSearchRepository
    ) {
        this.slaConfigurationRepository = slaConfigurationRepository;
        this.slaConfigurationMapper = slaConfigurationMapper;
        this.slaConfigurationSearchRepository = slaConfigurationSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link SlaConfigurationDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<SlaConfigurationDTO> findByCriteria(SlaConfigurationCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<SlaConfiguration> specification = createSpecification(criteria);
        return slaConfigurationRepository.findAll(specification, page).map(slaConfigurationMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SlaConfigurationCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<SlaConfiguration> specification = createSpecification(criteria);
        return slaConfigurationRepository.count(specification);
    }

    /**
     * Function to convert {@link SlaConfigurationCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<SlaConfiguration> createSpecification(SlaConfigurationCriteria criteria) {
        Specification<SlaConfiguration> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), SlaConfiguration_.id),
                buildSpecification(criteria.getPriority(), SlaConfiguration_.priority),
                buildRangeSpecification(criteria.getResponseHours(), SlaConfiguration_.responseHours),
                buildRangeSpecification(criteria.getResolutionHours(), SlaConfiguration_.resolutionHours),
                buildSpecification(criteria.getIsActive(), SlaConfiguration_.isActive)
            );
        }
        return specification;
    }
}
