package com.geoedge.ims.service;

import com.geoedge.ims.domain.*; // for static metamodels
import com.geoedge.ims.domain.EscalationLog;
import com.geoedge.ims.repository.EscalationLogRepository;
import com.geoedge.ims.repository.search.EscalationLogSearchRepository;
import com.geoedge.ims.service.criteria.EscalationLogCriteria;
import com.geoedge.ims.service.dto.EscalationLogDTO;
import com.geoedge.ims.service.mapper.EscalationLogMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link EscalationLog} entities in the database.
 * The main input is a {@link EscalationLogCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link EscalationLogDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class EscalationLogQueryService extends QueryService<EscalationLog> {

    private static final Logger LOG = LoggerFactory.getLogger(EscalationLogQueryService.class);

    private final EscalationLogRepository escalationLogRepository;

    private final EscalationLogMapper escalationLogMapper;

    private final EscalationLogSearchRepository escalationLogSearchRepository;

    public EscalationLogQueryService(
        EscalationLogRepository escalationLogRepository,
        EscalationLogMapper escalationLogMapper,
        EscalationLogSearchRepository escalationLogSearchRepository
    ) {
        this.escalationLogRepository = escalationLogRepository;
        this.escalationLogMapper = escalationLogMapper;
        this.escalationLogSearchRepository = escalationLogSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link EscalationLogDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<EscalationLogDTO> findByCriteria(EscalationLogCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<EscalationLog> specification = createSpecification(criteria);
        return escalationLogRepository.findAll(specification, page).map(escalationLogMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(EscalationLogCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<EscalationLog> specification = createSpecification(criteria);
        return escalationLogRepository.count(specification);
    }

    /**
     * Function to convert {@link EscalationLogCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<EscalationLog> createSpecification(EscalationLogCriteria criteria) {
        Specification<EscalationLog> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), EscalationLog_.id),
                buildSpecification(criteria.getFromLevel(), EscalationLog_.fromLevel),
                buildSpecification(criteria.getToLevel(), EscalationLog_.toLevel),
                buildSpecification(criteria.getReason(), EscalationLog_.reason),
                buildRangeSpecification(criteria.getEscalatedAt(), EscalationLog_.escalatedAt),
                buildSpecification(criteria.getEscalatedById(), root ->
                    root.join(EscalationLog_.escalatedBy, JoinType.LEFT).get(UserProfile_.id)
                ),
                buildSpecification(criteria.getAssignedToId(), root ->
                    root.join(EscalationLog_.assignedTo, JoinType.LEFT).get(UserProfile_.id)
                ),
                buildSpecification(criteria.getTicketId(), root -> root.join(EscalationLog_.ticket, JoinType.LEFT).get(Ticket_.id))
            );
        }
        return specification;
    }
}
