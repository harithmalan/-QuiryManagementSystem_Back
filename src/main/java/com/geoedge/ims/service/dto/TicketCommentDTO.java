package com.geoedge.ims.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.TicketComment} entity.
 */
@Schema(
    description = "TICKET COMMENT\nA single message in the ticket's conversation thread.\nMatches Section 3.4 (Communication Management) of the SRS.\n\nisInternal = true  → visible to staff only (internal note).\nShows with yellow highlight in the UI.\nisInternal = false → visible to both staff and the client.\n\nThis single flag replaces two separate comment tables and\nkeeps the full conversation in one ordered thread.\n\n@EnableAudit: comment edits and deletions are tracked so\nthere is always a complete record of what was communicated\nand when — required by audit and SLA compliance rules."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketCommentDTO implements Serializable {

    private Long id;

    @Lob
    private String content;

    @NotNull
    private Boolean isInternal;

    @NotNull
    private UserProfileDTO author;

    @NotNull
    private TicketDTO ticket;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getIsInternal() {
        return isInternal;
    }

    public void setIsInternal(Boolean isInternal) {
        this.isInternal = isInternal;
    }

    public UserProfileDTO getAuthor() {
        return author;
    }

    public void setAuthor(UserProfileDTO author) {
        this.author = author;
    }

    public TicketDTO getTicket() {
        return ticket;
    }

    public void setTicket(TicketDTO ticket) {
        this.ticket = ticket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketCommentDTO)) {
            return false;
        }

        TicketCommentDTO ticketCommentDTO = (TicketCommentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ticketCommentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketCommentDTO{" +
            "id=" + getId() +
            ", content='" + getContent() + "'" +
            ", isInternal='" + getIsInternal() + "'" +
            ", author=" + getAuthor() +
            ", ticket=" + getTicket() +
            "}";
    }
}
