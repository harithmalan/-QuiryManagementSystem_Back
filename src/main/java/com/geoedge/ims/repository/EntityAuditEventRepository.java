package com.geoedge.ims.repository;

import com.geoedge.ims.domain.EntityAuditEvent;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the EntityAuditEvent entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EntityAuditEventRepository extends JpaRepository<EntityAuditEvent, Long>, JpaSpecificationExecutor<EntityAuditEvent> {}
