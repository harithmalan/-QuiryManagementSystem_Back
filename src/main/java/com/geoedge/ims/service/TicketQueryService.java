package com.geoedge.ims.service;

import com.geoedge.ims.domain.*; // for static metamodels
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.repository.TicketRepository;
import com.geoedge.ims.repository.search.TicketSearchRepository;
import com.geoedge.ims.service.criteria.TicketCriteria;
import com.geoedge.ims.service.dto.TicketDTO;
import com.geoedge.ims.service.mapper.TicketMapper;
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
 * Service for executing complex queries for {@link Ticket} entities in the database.
 * The main input is a {@link TicketCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TicketDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TicketQueryService extends QueryService<Ticket> {

    private static final Logger LOG = LoggerFactory.getLogger(TicketQueryService.class);

    private final TicketRepository ticketRepository;

    private final TicketMapper ticketMapper;

    private final TicketSearchRepository ticketSearchRepository;

    public TicketQueryService(TicketRepository ticketRepository, TicketMapper ticketMapper, TicketSearchRepository ticketSearchRepository) {
        this.ticketRepository = ticketRepository;
        this.ticketMapper = ticketMapper;
        this.ticketSearchRepository = ticketSearchRepository;
    }

    /**
     * Return a {@link Page} of {@link TicketDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TicketDTO> findByCriteria(TicketCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Ticket> specification = createSpecification(criteria);
        return ticketRepository.findAll(specification, page).map(ticketMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TicketCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Ticket> specification = createSpecification(criteria);
        return ticketRepository.count(specification);
    }

    /**
     * Function to convert {@link TicketCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Ticket> createSpecification(TicketCriteria criteria) {
        Specification<Ticket> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                buildRangeSpecification(criteria.getId(), Ticket_.id),
                buildStringSpecification(criteria.getTicketNumber(), Ticket_.ticketNumber),
                buildStringSpecification(criteria.getTitle(), Ticket_.title),
                buildSpecification(criteria.getCategory(), Ticket_.category),
                buildSpecification(criteria.getPriority(), Ticket_.priority),
                buildSpecification(criteria.getStatus(), Ticket_.status),
                buildSpecification(criteria.getInquiryLevel(), Ticket_.inquiryLevel),
                buildRangeSpecification(criteria.getSlaDeadline(), Ticket_.slaDeadline),
                buildRangeSpecification(criteria.getResolvedAt(), Ticket_.resolvedAt),
                buildRangeSpecification(criteria.getClosedAt(), Ticket_.closedAt),
                buildSpecification(criteria.getClientConfirmed(), Ticket_.clientConfirmed),
                buildSpecification(criteria.getCommentsId(), root -> root.join(Ticket_.commentses, JoinType.LEFT).get(TicketComment_.id)),
                buildSpecification(criteria.getAttachmentsId(), root ->
                    root.join(Ticket_.attachmentses, JoinType.LEFT).get(Attachment_.id)
                ),
                buildSpecification(criteria.getEscalationsId(), root ->
                    root.join(Ticket_.escalationses, JoinType.LEFT).get(EscalationLog_.id)
                ),
                buildSpecification(criteria.getProjectId(), root -> root.join(Ticket_.project, JoinType.LEFT).get(Project_.id)),
                buildSpecification(criteria.getClientId(), root -> root.join(Ticket_.client, JoinType.LEFT).get(Client_.id)),
                buildSpecification(criteria.getCreatedById(), root -> root.join(Ticket_.createdBy, JoinType.LEFT).get(UserProfile_.id)),
                buildSpecification(criteria.getAssignedToId(), root -> root.join(Ticket_.assignedTo, JoinType.LEFT).get(UserProfile_.id))
            );
        }
        return specification;
    }
}
