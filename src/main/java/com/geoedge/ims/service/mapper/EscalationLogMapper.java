package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.EscalationLog;
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.service.dto.EscalationLogDTO;
import com.geoedge.ims.service.dto.TicketDTO;
import com.geoedge.ims.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link EscalationLog} and its DTO {@link EscalationLogDTO}.
 */
@Mapper(componentModel = "spring")
public interface EscalationLogMapper extends EntityMapper<EscalationLogDTO, EscalationLog> {
    @Mapping(target = "escalatedBy", source = "escalatedBy", qualifiedByName = "userProfileEmail")
    @Mapping(target = "assignedTo", source = "assignedTo", qualifiedByName = "userProfileEmail")
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "ticketTicketNumber")
    EscalationLogDTO toDto(EscalationLog s);

    @Named("userProfileEmail")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "email", source = "email")
    UserProfileDTO toDtoUserProfileEmail(UserProfile userProfile);

    @Named("ticketTicketNumber")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "ticketNumber", source = "ticketNumber")
    TicketDTO toDtoTicketTicketNumber(Ticket ticket);
}
