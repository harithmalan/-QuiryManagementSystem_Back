package com.geoedge.ims.service.impl;

import com.geoedge.ims.domain.SlaConfiguration;
import com.geoedge.ims.repository.SlaConfigurationRepository;
import com.geoedge.ims.repository.search.SlaConfigurationSearchRepository;
import com.geoedge.ims.service.SlaConfigurationService;
import com.geoedge.ims.service.dto.SlaConfigurationDTO;
import com.geoedge.ims.service.mapper.SlaConfigurationMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.geoedge.ims.domain.SlaConfiguration}.
 */
@Service
@Transactional
public class SlaConfigurationServiceImpl implements SlaConfigurationService {

    private static final Logger LOG = LoggerFactory.getLogger(SlaConfigurationServiceImpl.class);

    private final SlaConfigurationRepository slaConfigurationRepository;

    private final SlaConfigurationMapper slaConfigurationMapper;

    private final SlaConfigurationSearchRepository slaConfigurationSearchRepository;

    public SlaConfigurationServiceImpl(
        SlaConfigurationRepository slaConfigurationRepository,
        SlaConfigurationMapper slaConfigurationMapper,
        SlaConfigurationSearchRepository slaConfigurationSearchRepository
    ) {
        this.slaConfigurationRepository = slaConfigurationRepository;
        this.slaConfigurationMapper = slaConfigurationMapper;
        this.slaConfigurationSearchRepository = slaConfigurationSearchRepository;
    }

    @Override
    public SlaConfigurationDTO save(SlaConfigurationDTO slaConfigurationDTO) {
        LOG.debug("Request to save SlaConfiguration : {}", slaConfigurationDTO);
        SlaConfiguration slaConfiguration = slaConfigurationMapper.toEntity(slaConfigurationDTO);
        slaConfiguration = slaConfigurationRepository.save(slaConfiguration);
        slaConfigurationSearchRepository.index(slaConfiguration);
        return slaConfigurationMapper.toDto(slaConfiguration);
    }

    @Override
    public SlaConfigurationDTO update(SlaConfigurationDTO slaConfigurationDTO) {
        LOG.debug("Request to update SlaConfiguration : {}", slaConfigurationDTO);
        SlaConfiguration slaConfiguration = slaConfigurationMapper.toEntity(slaConfigurationDTO);
        slaConfiguration = slaConfigurationRepository.save(slaConfiguration);
        slaConfigurationSearchRepository.index(slaConfiguration);
        return slaConfigurationMapper.toDto(slaConfiguration);
    }

    @Override
    public Optional<SlaConfigurationDTO> partialUpdate(SlaConfigurationDTO slaConfigurationDTO) {
        LOG.debug("Request to partially update SlaConfiguration : {}", slaConfigurationDTO);

        return slaConfigurationRepository
            .findById(slaConfigurationDTO.getId())
            .map(existingSlaConfiguration -> {
                slaConfigurationMapper.partialUpdate(existingSlaConfiguration, slaConfigurationDTO);

                return existingSlaConfiguration;
            })
            .map(slaConfigurationRepository::save)
            .map(savedSlaConfiguration -> {
                slaConfigurationSearchRepository.index(savedSlaConfiguration);
                return savedSlaConfiguration;
            })
            .map(slaConfigurationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SlaConfigurationDTO> findOne(Long id) {
        LOG.debug("Request to get SlaConfiguration : {}", id);
        return slaConfigurationRepository.findById(id).map(slaConfigurationMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete SlaConfiguration : {}", id);
        slaConfigurationRepository.deleteById(id);
        slaConfigurationSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SlaConfigurationDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of SlaConfigurations for query {}", query);
        return slaConfigurationSearchRepository.search(query, pageable).map(slaConfigurationMapper::toDto);
    }
}
