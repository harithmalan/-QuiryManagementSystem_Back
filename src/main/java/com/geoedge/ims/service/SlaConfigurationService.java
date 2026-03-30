package com.geoedge.ims.service;

import com.geoedge.ims.service.dto.SlaConfigurationDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.geoedge.ims.domain.SlaConfiguration}.
 */
public interface SlaConfigurationService {
    /**
     * Save a slaConfiguration.
     *
     * @param slaConfigurationDTO the entity to save.
     * @return the persisted entity.
     */
    SlaConfigurationDTO save(SlaConfigurationDTO slaConfigurationDTO);

    /**
     * Updates a slaConfiguration.
     *
     * @param slaConfigurationDTO the entity to update.
     * @return the persisted entity.
     */
    SlaConfigurationDTO update(SlaConfigurationDTO slaConfigurationDTO);

    /**
     * Partially updates a slaConfiguration.
     *
     * @param slaConfigurationDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<SlaConfigurationDTO> partialUpdate(SlaConfigurationDTO slaConfigurationDTO);

    /**
     * Get the "id" slaConfiguration.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<SlaConfigurationDTO> findOne(Long id);

    /**
     * Delete the "id" slaConfiguration.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the slaConfiguration corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<SlaConfigurationDTO> search(String query, Pageable pageable);
}
