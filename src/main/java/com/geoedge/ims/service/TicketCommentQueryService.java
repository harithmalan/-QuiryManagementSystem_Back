package com.geoedge.ims.service;

import com.geoedge.ims.domain.*; // for static metamodels
import com.geoedge.ims.domain.TicketComment;
import com.geoedge.ims.repository.TicketCommentRepository;
import com.geoedge.ims.repository.search.TicketCommentSearchRepository;
import com.geoedge.ims.service.criteria.TicketCommentCriteria;
import com.geoedge.ims.service.dto.TicketCommentDTO;
import com.geoedge.ims.service.mapper.TicketCommentMapper;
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
 * Service for executing complex queries for {@link TicketComment} entities in the database.
 * The main input is a {@link TicketCommentCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TicketCommentDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TicketCommentQueryService extends QueryService<TicketComment> {

    private static final Logger LOG = LoggerFactory.getLogger(TicketCommentQueryService.class);

    private final TicketCommentRepository ticketCommentRepository;

    private final TicketCommentMapper ticketCommentMapper;

    private final TicketCommentSearchRepository ticketCommentSearchRepository;

    public TicketCommentQueryService(
        TicketCommentRepository ticketCommentRepository,
        TicketCommentMapper ticketCommentMapper,
        TicketCommentSearchRepository ticketCommentSearchRepository
    ) {
        this.ticketCommentRepository = ticketCommentRepository;
        this.ticketCommentMapper = ticketCommentMapper;
        this.ticketCommentSearchRepository = ticketCommentSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link TicketCommentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TicketCommentDTO> findByCriteria(TicketCommentCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TicketComment> specification = createSpecification(criteria);
        return ticketCommentRepository.findAll(specification, page).map(ticketCommentMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TicketCommentCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<TicketComment> specification = createSpecification(criteria);
        return ticketCommentRepository.count(specification);
    }

    /**
     * Function to convert {@link TicketCommentCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<TicketComment> createSpecification(TicketCommentCriteria criteria) {
        Specification<TicketComment> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), TicketComment_.id),
                buildSpecification(criteria.getIsInternal(), TicketComment_.isInternal),
                buildSpecification(criteria.getAuthorId(), root -> root.join(TicketComment_.author, JoinType.LEFT).get(UserProfile_.id)),
                buildSpecification(criteria.getTicketId(), root -> root.join(TicketComment_.ticket, JoinType.LEFT).get(Ticket_.id))
            );
        }
        return specification;
    }
}
