package com.geoedge.ims.repository;

import com.geoedge.ims.domain.EscalationLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the EscalationLog entity.
 */
@Repository
public interface EscalationLogRepository extends JpaRepository<EscalationLog, Long>, JpaSpecificationExecutor<EscalationLog> {
    default Optional<EscalationLog> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<EscalationLog> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<EscalationLog> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select escalationLog from EscalationLog escalationLog left join fetch escalationLog.escalatedBy left join fetch escalationLog.assignedTo left join fetch escalationLog.ticket",
        countQuery = "select count(escalationLog) from EscalationLog escalationLog"
    )
    Page<EscalationLog> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select escalationLog from EscalationLog escalationLog left join fetch escalationLog.escalatedBy left join fetch escalationLog.assignedTo left join fetch escalationLog.ticket"
    )
    List<EscalationLog> findAllWithToOneRelationships();

    @Query(
        "select escalationLog from EscalationLog escalationLog left join fetch escalationLog.escalatedBy left join fetch escalationLog.assignedTo left join fetch escalationLog.ticket where escalationLog.id =:id"
    )
    Optional<EscalationLog> findOneWithToOneRelationships(@Param("id") Long id);
}
