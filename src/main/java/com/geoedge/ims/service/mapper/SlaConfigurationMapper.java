package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.SlaConfiguration;
import com.geoedge.ims.service.dto.SlaConfigurationDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SlaConfiguration} and its DTO {@link SlaConfigurationDTO}.
 */
@Mapper(componentModel = "spring")
public interface SlaConfigurationMapper extends EntityMapper<SlaConfigurationDTO, SlaConfiguration> {}
