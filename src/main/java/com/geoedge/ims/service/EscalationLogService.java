package com.geoedge.ims.service;

import com.geoedge.ims.service.dto.EscalationLogDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.geoedge.ims.domain.EscalationLog}.
 */
public interface EscalationLogService {
    /**
     * Save a escalationLog.
     *
     * @param escalationLogDTO the entity to save.
     * @return the persisted entity.
     */
    EscalationLogDTO save(EscalationLogDTO escalationLogDTO);

    /**
     * Updates a escalationLog.
     *
     * @param escalationLogDTO the entity to update.
     * @return the persisted entity.
     */
    EscalationLogDTO update(EscalationLogDTO escalationLogDTO);

    /**
     * Partially updates a escalationLog.
     *
     * @param escalationLogDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<EscalationLogDTO> partialUpdate(EscalationLogDTO escalationLogDTO);

    /**
     * Get all the escalationLogs with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<EscalationLogDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" escalationLog.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<EscalationLogDTO> findOne(Long id);

    /**
     * Delete the "id" escalationLog.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);

    /**
     * Search for the escalationLog corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<EscalationLogDTO> search(String query, Pageable pageable);
}
