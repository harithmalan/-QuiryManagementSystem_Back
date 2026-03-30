package com.geoedge.ims.service.dto;

import com.geoedge.ims.domain.enumeration.EscalationReason;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.EscalationLog} entity.
 */
@Schema(
    description = "ESCALATION LOG\nAn immutable historical record every time a ticket moves\nbetween support levels.\nMatches Section 3.5 (Escalation Management) of the SRS.\n\nfromLevel + toLevel together show the direction of the move.\nreason is chosen from EscalationReason enum (not free text)\nso management can aggregate and report on escalation patterns.\ndetails allows the escalating officer to add a free-text note.\n\nRecords are NEVER deleted — management uses this history to\nidentify why tickets repeatedly escalate from L1 to L2 and\nwhether SLA improvements are needed.\n\n@EnableAudit: double-audits escalations for compliance —\nthe EscalationLog itself is immutable, but the audit trail\ncaptures if anyone attempts to tamper with a log entry."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EscalationLogDTO implements Serializable {

    private Long id;

    @NotNull
    private InquiryLevel fromLevel;

    @NotNull
    private InquiryLevel toLevel;

    @NotNull
    private EscalationReason reason;

    @Lob
    private String details;

    @NotNull
    private Instant escalatedAt;

    @NotNull
    private UserProfileDTO escalatedBy;

    private UserProfileDTO assignedTo;

    @NotNull
    private TicketDTO ticket;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InquiryLevel getFromLevel() {
        return fromLevel;
    }

    public void setFromLevel(InquiryLevel fromLevel) {
        this.fromLevel = fromLevel;
    }

    public InquiryLevel getToLevel() {
        return toLevel;
    }

    public void setToLevel(InquiryLevel toLevel) {
        this.toLevel = toLevel;
    }

    public EscalationReason getReason() {
        return reason;
    }

    public void setReason(EscalationReason reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Instant getEscalatedAt() {
        return escalatedAt;
    }

    public void setEscalatedAt(Instant escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public UserProfileDTO getEscalatedBy() {
        return escalatedBy;
    }

    public void setEscalatedBy(UserProfileDTO escalatedBy) {
        this.escalatedBy = escalatedBy;
    }

    public UserProfileDTO getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UserProfileDTO assignedTo) {
        this.assignedTo = assignedTo;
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
        if (!(o instanceof EscalationLogDTO)) {
            return false;
        }

        EscalationLogDTO escalationLogDTO = (EscalationLogDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, escalationLogDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EscalationLogDTO{" +
            "id=" + getId() +
            ", fromLevel='" + getFromLevel() + "'" +
            ", toLevel='" + getToLevel() + "'" +
            ", reason='" + getReason() + "'" +
            ", details='" + getDetails() + "'" +
            ", escalatedAt='" + getEscalatedAt() + "'" +
            ", escalatedBy=" + getEscalatedBy() +
            ", assignedTo=" + getAssignedTo() +
            ", ticket=" + getTicket() +
            "}";
    }
}
