package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.Notification;
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.service.dto.NotificationDTO;
import com.geoedge.ims.service.dto.TicketDTO;
import com.geoedge.ims.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Notification} and its DTO {@link NotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, Notification> {
    @Mapping(target = "recipient", source = "recipient", qualifiedByName = "userProfileEmail")
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "ticketTicketNumber")
    NotificationDTO toDto(Notification s);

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
