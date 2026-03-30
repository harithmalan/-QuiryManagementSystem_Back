package com.geoedge.ims.service;

import com.geoedge.ims.domain.EntityAuditEvent;
import com.geoedge.ims.repository.EntityAuditEventRepository;
import com.geoedge.ims.repository.search.EntityAuditEventSearchRepository;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.geoedge.ims.domain.EntityAuditEvent}.
 */
@Service
@Transactional
public class EntityAuditEventService {

    private static final Logger LOG = LoggerFactory.getLogger(EntityAuditEventService.class);

    private final EntityAuditEventRepository entityAuditEventRepository;

    private final EntityAuditEventSearchRepository entityAuditEventSearchRepository;

    public EntityAuditEventService(
        EntityAuditEventRepository entityAuditEventRepository,
        EntityAuditEventSearchRepository entityAuditEventSearchRepository
    ) {
        this.entityAuditEventRepository = entityAuditEventRepository;
        this.entityAuditEventSearchRepository = entityAuditEventSearchRepository;
    }

    /**
     * Save a entityAuditEvent.
     *
     * @param entityAuditEvent the entity to save.
     * @return the persisted entity.
     */
    public EntityAuditEvent save(EntityAuditEvent entityAuditEvent) {
        LOG.debug("Request to save EntityAuditEvent : {}", entityAuditEvent);
        entityAuditEvent = entityAuditEventRepository.save(entityAuditEvent);
        entityAuditEventSearchRepository.index(entityAuditEvent);
        return entityAuditEvent;
    }

    /**
     * Update a entityAuditEvent.
     *
     * @param entityAuditEvent the entity to save.
     * @return the persisted entity.
     */
    public EntityAuditEvent update(EntityAuditEvent entityAuditEvent) {
        LOG.debug("Request to update EntityAuditEvent : {}", entityAuditEvent);
        entityAuditEvent = entityAuditEventRepository.save(entityAuditEvent);
        entityAuditEventSearchRepository.index(entityAuditEvent);
        return entityAuditEvent;
    }

    /**
     * Partially update a entityAuditEvent.
     *
     * @param entityAuditEvent the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<EntityAuditEvent> partialUpdate(EntityAuditEvent entityAuditEvent) {
        LOG.debug("Request to partially update EntityAuditEvent : {}", entityAuditEvent);

        return entityAuditEventRepository
            .findById(entityAuditEvent.getId())
            .map(existingEntityAuditEvent -> {
                updateIfPresent(existingEntityAuditEvent::setEntityId, entityAuditEvent.getEntityId());
                updateIfPresent(existingEntityAuditEvent::setEntityType, entityAuditEvent.getEntityType());
                updateIfPresent(existingEntityAuditEvent::setAction, entityAuditEvent.getAction());
                updateIfPresent(existingEntityAuditEvent::setEntityValue, entityAuditEvent.getEntityValue());
                updateIfPresent(existingEntityAuditEvent::setCommitVersion, entityAuditEvent.getCommitVersion());
                updateIfPresent(existingEntityAuditEvent::setModifiedBy, entityAuditEvent.getModifiedBy());
                updateIfPresent(existingEntityAuditEvent::setModifiedDate, entityAuditEvent.getModifiedDate());

                return existingEntityAuditEvent;
            })
            .map(entityAuditEventRepository::save)
            .map(savedEntityAuditEvent -> {
                entityAuditEventSearchRepository.index(savedEntityAuditEvent);
                return savedEntityAuditEvent;
            });
    }

    /**
     * Get one entityAuditEvent by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<EntityAuditEvent> findOne(Long id) {
        LOG.debug("Request to get EntityAuditEvent : {}", id);
        return entityAuditEventRepository.findById(id);
    }

    /**
     * Delete the entityAuditEvent by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete EntityAuditEvent : {}", id);
        entityAuditEventRepository.deleteById(id);
        entityAuditEventSearchRepository.deleteFromIndexById(id);
    }

    /**
     * Search for the entityAuditEvent corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<EntityAuditEvent> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of EntityAuditEvents for query {}", query);
        return entityAuditEventSearchRepository.search(query, pageable);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
