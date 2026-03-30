package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.Client;
import com.geoedge.ims.domain.Project;
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.service.dto.ClientDTO;
import com.geoedge.ims.service.dto.ProjectDTO;
import com.geoedge.ims.service.dto.TicketDTO;
import com.geoedge.ims.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Ticket} and its DTO {@link TicketDTO}.
 */
@Mapper(componentModel = "spring")
public interface TicketMapper extends EntityMapper<TicketDTO, Ticket> {
    @Mapping(target = "project", source = "project", qualifiedByName = "projectProjectName")
    @Mapping(target = "client", source = "client", qualifiedByName = "clientCompanyName")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userProfileEmail")
    @Mapping(target = "assignedTo", source = "assignedTo", qualifiedByName = "userProfileEmail")
    TicketDTO toDto(Ticket s);

    @Named("projectProjectName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "projectName", source = "projectName")
    ProjectDTO toDtoProjectProjectName(Project project);

    @Named("clientCompanyName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    ClientDTO toDtoClientCompanyName(Client client);

    @Named("userProfileEmail")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "email", source = "email")
    UserProfileDTO toDtoUserProfileEmail(UserProfile userProfile);
}
