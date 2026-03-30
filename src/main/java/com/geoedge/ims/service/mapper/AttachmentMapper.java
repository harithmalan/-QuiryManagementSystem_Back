package com.geoedge.ims.service.mapper;

import com.geoedge.ims.domain.Attachment;
import com.geoedge.ims.domain.Ticket;
import com.geoedge.ims.domain.TicketComment;
import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.service.dto.AttachmentDTO;
import com.geoedge.ims.service.dto.TicketCommentDTO;
import com.geoedge.ims.service.dto.TicketDTO;
import com.geoedge.ims.service.dto.UserProfileDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Attachment} and its DTO {@link AttachmentDTO}.
 */
@Mapper(componentModel = "spring")
public interface AttachmentMapper extends EntityMapper<AttachmentDTO, Attachment> {
    @Mapping(target = "comment", source = "comment", qualifiedByName = "ticketCommentId")
    @Mapping(target = "uploadedBy", source = "uploadedBy", qualifiedByName = "userProfileEmail")
    @Mapping(target = "ticket", source = "ticket", qualifiedByName = "ticketTicketNumber")
    AttachmentDTO toDto(Attachment s);

    @Named("ticketCommentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TicketCommentDTO toDtoTicketCommentId(TicketComment ticketComment);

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
