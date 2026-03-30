package com.geoedge.ims.service;

import com.geoedge.ims.domain.*; // for static metamodels
import com.geoedge.ims.domain.EntityAuditEvent;
import com.geoedge.ims.repository.EntityAuditEventRepository;
import com.geoedge.ims.repository.search.EntityAuditEventSearchRepository;
import com.geoedge.ims.service.criteria.EntityAuditEventCriteria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link EntityAuditEvent} entities in the database.
 * The main input is a {@link EntityAuditEventCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link EntityAuditEvent} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class EntityAuditEventQueryService extends QueryService<EntityAuditEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(EntityAuditEventQueryService.class);

    private final EntityAuditEventRepository entityAuditEventRepository;

    private final EntityAuditEventSearchRepository entityAuditEventSearchRepository;

    public EntityAuditEventQueryService(
        EntityAuditEventRepository entityAuditEventRepository,
        EntityAuditEventSearchRepository entityAuditEventSearchRepository
    ) {
        this.entityAuditEventRepository = entityAuditEventRepository;
        this.entityAuditEventSearchRepository = entityAuditEventSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link EntityAuditEvent} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<EntityAuditEvent> findByCriteria(EntityAuditEventCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<EntityAuditEvent> specification = createSpecification(criteria);
        return entityAuditEventRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(EntityAuditEventCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<EntityAuditEvent> specification = createSpecification(criteria);
        return entityAuditEventRepository.count(specification);
    }

    /**
     * Function to convert {@link EntityAuditEventCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<EntityAuditEvent> createSpecification(EntityAuditEventCriteria criteria) {
        Specification<EntityAuditEvent> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), EntityAuditEvent_.id),
                buildRangeSpecification(criteria.getEntityId(), EntityAuditEvent_.entityId),
                buildStringSpecification(criteria.getEntityType(), EntityAuditEvent_.entityType),
                buildStringSpecification(criteria.getAction(), EntityAuditEvent_.action),
                buildRangeSpecification(criteria.getCommitVersion(), EntityAuditEvent_.commitVersion),
                buildStringSpecification(criteria.getModifiedBy(), EntityAuditEvent_.modifiedBy),
                buildRangeSpecification(criteria.getModifiedDate(), EntityAuditEvent_.modifiedDate)
            );
        }
        return specification;
    }
}
