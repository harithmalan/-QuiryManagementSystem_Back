package com.geoedge.ims.repository;

import com.geoedge.ims.domain.SlaConfiguration;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the SlaConfiguration entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SlaConfigurationRepository extends JpaRepository<SlaConfiguration, Long>, JpaSpecificationExecutor<SlaConfiguration> {}
