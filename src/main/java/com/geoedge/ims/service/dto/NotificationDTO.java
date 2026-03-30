package com.geoedge.ims.service.dto;

import com.geoedge.ims.domain.enumeration.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.Notification} entity.
 */
@Schema(
    description = "NOTIFICATION\nA system message sent to a specific user for a specific event.\nMatches Section 10 (Notifications and Alerts) of the SRS.\n\nisRead tracks whether the user has seen it (bell badge count).\nreadAt records when they opened it (useful for audit).\nLinking to a Ticket lets the notification navigate directly\nto the relevant ticket when the user clicks the notification.\n\n@EnableAudit: tracks notification delivery and read status —\nrequired to prove SLA breach warnings were actually sent."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class NotificationDTO implements Serializable {

    private Long id;

    @NotNull
    private NotificationType type;

    @Lob
    private String message;

    @NotNull
    private Boolean isRead;

    @NotNull
    private Instant sentAt;

    private Instant readAt;

    @NotNull
    private UserProfileDTO recipient;

    private TicketDTO ticket;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }

    public UserProfileDTO getRecipient() {
        return recipient;
    }

    public void setRecipient(UserProfileDTO recipient) {
        this.recipient = recipient;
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
        if (!(o instanceof NotificationDTO)) {
            return false;
        }

        NotificationDTO notificationDTO = (NotificationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, notificationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "NotificationDTO{" +
            "id=" + getId() +
            ", type='" + getType() + "'" +
            ", message='" + getMessage() + "'" +
            ", isRead='" + getIsRead() + "'" +
            ", sentAt='" + getSentAt() + "'" +
            ", readAt='" + getReadAt() + "'" +
            ", recipient=" + getRecipient() +
            ", ticket=" + getTicket() +
            "}";
    }
}
