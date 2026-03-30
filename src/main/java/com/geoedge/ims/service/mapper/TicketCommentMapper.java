package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.TicketComment;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.service.dto.TicketCommentDTO;
import com.geoedge.ims.service.dto.TicketDTO;
import com.geoedge.ims.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TicketComment} and its DTO {@link TicketCommentDTO}.
 */
@Mapper(componentModel = "spring")
public interface TicketCommentMapper extends EntityMapper<TicketCommentDTO, TicketComment> {
    @Mapping(target = "author", source = "author", qualifiedByName = "userProfileEmail")
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "ticketTicketNumber")
    TicketCommentDTO toDto(TicketComment s);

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
