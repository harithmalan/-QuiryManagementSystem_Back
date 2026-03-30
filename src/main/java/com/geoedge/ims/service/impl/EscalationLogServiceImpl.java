package com.geoedge.ims.service.impl;

import com.geoedge.ims.domain.EscalationLog;
import com.geoedge.ims.repository.EscalationLogRepository;
import com.geoedge.ims.repository.search.EscalationLogSearchRepository;
import com.geoedge.ims.service.EscalationLogService;
import com.geoedge.ims.service.dto.EscalationLogDTO;
import com.geoedge.ims.service.mapper.EscalationLogMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.geoedge.ims.domain.EscalationLog}.
 */
@Service
@Transactional
public class EscalationLogServiceImpl implements EscalationLogService {

    private static final Logger LOG = LoggerFactory.getLogger(EscalationLogServiceImpl.class);

    private final EscalationLogRepository escalationLogRepository;

    private final EscalationLogMapper escalationLogMapper;

    private final EscalationLogSearchRepository escalationLogSearchRepository;

    public EscalationLogServiceImpl(
        EscalationLogRepository escalationLogRepository,
        EscalationLogMapper escalationLogMapper,
        EscalationLogSearchRepository escalationLogSearchRepository
    ) {
        this.escalationLogRepository = escalationLogRepository;
        this.escalationLogMapper = escalationLogMapper;
        this.escalationLogSearchRepository = escalationLogSearchRepository;
    }

    @Override
    public EscalationLogDTO save(EscalationLogDTO escalationLogDTO) {
        LOG.debug("Request to save EscalationLog : {}", escalationLogDTO);
        EscalationLog escalationLog = escalationLogMapper.toEntity(escalationLogDTO);
        escalationLog = escalationLogRepository.save(escalationLog);
        escalationLogSearchRepository.index(escalationLog);
        return escalationLogMapper.toDto(escalationLog);
    }

    @Override
    public EscalationLogDTO update(EscalationLogDTO escalationLogDTO) {
        LOG.debug("Request to update EscalationLog : {}", escalationLogDTO);
        EscalationLog escalationLog = escalationLogMapper.toEntity(escalationLogDTO);
        escalationLog = escalationLogRepository.save(escalationLog);
        escalationLogSearchRepository.index(escalationLog);
        return escalationLogMapper.toDto(escalationLog);
    }

    @Override
    public Optional<EscalationLogDTO> partialUpdate(EscalationLogDTO escalationLogDTO) {
        LOG.debug("Request to partially update EscalationLog : {}", escalationLogDTO);

        return escalationLogRepository
            .findById(escalationLogDTO.getId())
            .map(existingEscalationLog -> {
                escalationLogMapper.partialUpdate(existingEscalationLog, escalationLogDTO);

                return existingEscalationLog;
            })
            .map(escalationLogRepository::save)
            .map(savedEscalationLog -> {
                escalationLogSearchRepository.index(savedEscalationLog);
                return savedEscalationLog;
            })
            .map(escalationLogMapper::toDto);
    }

    public Page<EscalationLogDTO> findAllWithEagerRelationships(Pageable pageable) {
        return escalationLogRepository.findAllWithEagerRelationships(pageable).map(escalationLogMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EscalationLogDTO> findOne(Long id) {
        LOG.debug("Request to get EscalationLog : {}", id);
        return escalationLogRepository.findOneWithEagerRelationships(id).map(escalationLogMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete EscalationLog : {}", id);
        escalationLogRepository.deleteById(id);
        escalationLogSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EscalationLogDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of EscalationLogs for query {}", query);
        return escalationLogSearchRepository.search(query, pageable).map(escalationLogMapper::toDto);
    }
}
