package com.geoedge.ims.service.impl;

import com.geoedge.ims.domain.TicketComment;
import com.geoedge.ims.repository.TicketCommentRepository;
import com.geoedge.ims.repository.search.TicketCommentSearchRepository;
import com.geoedge.ims.service.TicketCommentService;
import com.geoedge.ims.service.dto.TicketCommentDTO;
import com.geoedge.ims.service.mapper.TicketCommentMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.geoedge.ims.domain.TicketComment}.
 */
@Service
@Transactional
public class TicketCommentServiceImpl implements TicketCommentService {

    private static final Logger LOG = LoggerFactory.getLogger(TicketCommentServiceImpl.class);

    private final TicketCommentRepository ticketCommentRepository;

    private final TicketCommentMapper ticketCommentMapper;

    private final TicketCommentSearchRepository ticketCommentSearchRepository;

    public TicketCommentServiceImpl(
        TicketCommentRepository ticketCommentRepository,
        TicketCommentMapper ticketCommentMapper,
        TicketCommentSearchRepository ticketCommentSearchRepository
    ) {
        this.ticketCommentRepository = ticketCommentRepository;
        this.ticketCommentMapper = ticketCommentMapper;
        this.ticketCommentSearchRepository = ticketCommentSearchRepository;
    }

    @Override
    public TicketCommentDTO save(TicketCommentDTO ticketCommentDTO) {
        LOG.debug("Request to save TicketComment : {}", ticketCommentDTO);
        TicketComment ticketComment = ticketCommentMapper.toEntity(ticketCommentDTO);
        ticketComment = ticketCommentRepository.save(ticketComment);
        ticketCommentSearchRepository.index(ticketComment);
        return ticketCommentMapper.toDto(ticketComment);
    }

    @Override
    public TicketCommentDTO update(TicketCommentDTO ticketCommentDTO) {
        LOG.debug("Request to update TicketComment : {}", ticketCommentDTO);
        TicketComment ticketComment = ticketCommentMapper.toEntity(ticketCommentDTO);
        ticketComment = ticketCommentRepository.save(ticketComment);
        ticketCommentSearchRepository.index(ticketComment);
        return ticketCommentMapper.toDto(ticketComment);
    }

    @Override
    public Optional<TicketCommentDTO> partialUpdate(TicketCommentDTO ticketCommentDTO) {
        LOG.debug("Request to partially update TicketComment : {}", ticketCommentDTO);

        return ticketCommentRepository
            .findById(ticketCommentDTO.getId())
            .map(existingTicketComment -> {
                ticketCommentMapper.partialUpdate(existingTicketComment, ticketCommentDTO);

                return existingTicketComment;
            })
            .map(ticketCommentRepository::save)
            .map(savedTicketComment -> {
                ticketCommentSearchRepository.index(savedTicketComment);
                return savedTicketComment;
            })
            .map(ticketCommentMapper::toDto);
    }

    public Page<TicketCommentDTO> findAllWithEagerRelationships(Pageable pageable) {
        return ticketCommentRepository.findAllWithEagerRelationships(pageable).map(ticketCommentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TicketCommentDTO> findOne(Long id) {
        LOG.debug("Request to get TicketComment : {}", id);
        return ticketCommentRepository.findOneWithEagerRelationships(id).map(ticketCommentMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete TicketComment : {}", id);
        ticketCommentRepository.deleteById(id);
        ticketCommentSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketCommentDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of TicketComments for query {}", query);
        return ticketCommentSearchRepository.search(query, pageable).map(ticketCommentMapper::toDto);
    }
}
