package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.Client;
import com.geoedge.ims.domain.Project;
import com.geoedge.ims.service.dto.ClientDTO;
import com.geoedge.ims.service.dto.ProjectDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Project} and its DTO {@link ProjectDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProjectMapper extends EntityMapper<ProjectDTO, Project> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientCompanyName")
    ProjectDTO toDto(Project s);

    @Named("clientCompanyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    ClientDTO toDtoClientCompanyName(Client client);
}
