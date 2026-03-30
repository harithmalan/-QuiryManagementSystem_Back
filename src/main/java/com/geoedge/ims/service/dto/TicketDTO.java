package com.geoedge.ims.service.dto;

import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.TicketCategory;
import com.geoedge.ims.domain.enumeration.TicketPriority;
import com.geoedge.ims.domain.enumeration.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.Ticket} entity.
 */
@Schema(
    description = "TICKET\nThe central entity of the entire system.\nMatches Section 3.3 (Ticket Management) and\nSection 6 (Data Requirements) of the SRS.\n\nEvery field maps directly to an SRS data requirement:\nticketNumber     → auto-generated human-readable ID (e.g. GEO-0042)\ntitle            → brief summary of the issue\ndescription      → full details from the client\ncategory         → routing and reporting classification\npriority         → drives SLA deadline calculation\nstatus           → current lifecycle stage (from TicketStatus enum)\ninquiryLevel     → which team handles it (L1/L2/L3)\nslaDeadline      → calculated from priority at creation via SlaConfiguration\nresolvedAt       → timestamp when staff marked as resolved\nclosedAt         → timestamp when client confirmed closure\nresolutionDetails→ what was done to fix the issue\nclientConfirmed  → true when client clicks \"Confirm Resolution\"\nreopenReason     → captured if client rejects resolution\n\n@EnableAudit: every status change, reassignment, priority\nupdate, and SLA modification is tracked — this is the most\nimportant audit trail in the entire system."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 20)
    private String ticketNumber;

    @NotNull
    @Size(min = 5, max = 200)
    private String title;

    @Lob
    private String description;

    @NotNull
    private TicketCategory category;

    @NotNull
    private TicketPriority priority;

    @NotNull
    private TicketStatus status;

    @NotNull
    private InquiryLevel inquiryLevel;

    private Instant slaDeadline;

    private Instant resolvedAt;

    private Instant closedAt;

    @Lob
    private String resolutionDetails;

    private Boolean clientConfirmed;

    @Lob
    private String reopenReason;

    @NotNull
    private ProjectDTO project;

    @NotNull
    private ClientDTO client;

    @NotNull
    private UserProfileDTO createdBy;

    private UserProfileDTO assignedTo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public InquiryLevel getInquiryLevel() {
        return inquiryLevel;
    }

    public void setInquiryLevel(InquiryLevel inquiryLevel) {
        this.inquiryLevel = inquiryLevel;
    }

    public Instant getSlaDeadline() {
        return slaDeadline;
    }

    public void setSlaDeadline(Instant slaDeadline) {
        this.slaDeadline = slaDeadline;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }

    public Boolean getClientConfirmed() {
        return clientConfirmed;
    }

    public void setClientConfirmed(Boolean clientConfirmed) {
        this.clientConfirmed = clientConfirmed;
    }

    public String getReopenReason() {
        return reopenReason;
    }

    public void setReopenReason(String reopenReason) {
        this.reopenReason = reopenReason;
    }

    public ProjectDTO getProject() {
        return project;
    }

    public void setProject(ProjectDTO project) {
        this.project = project;
    }

    public ClientDTO getClient() {
        return client;
    }

    public void setClient(ClientDTO client) {
        this.client = client;
    }

    public UserProfileDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserProfileDTO createdBy) {
        this.createdBy = createdBy;
    }

    public UserProfileDTO getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UserProfileDTO assignedTo) {
        this.assignedTo = assignedTo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketDTO)) {
            return false;
        }

        TicketDTO ticketDTO = (TicketDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, ticketDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketDTO{" +
            "id=" + getId() +
            ", ticketNumber='" + getTicketNumber() + "'" +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", category='" + getCategory() + "'" +
            ", priority='" + getPriority() + "'" +
            ", status='" + getStatus() + "'" +
            ", inquiryLevel='" + getInquiryLevel() + "'" +
            ", slaDeadline='" + getSlaDeadline() + "'" +
            ", resolvedAt='" + getResolvedAt() + "'" +
            ", closedAt='" + getClosedAt() + "'" +
            ", resolutionDetails='" + getResolutionDetails() + "'" +
            ", clientConfirmed='" + getClientConfirmed() + "'" +
            ", reopenReason='" + getReopenReason() + "'" +
            ", project=" + getProject() +
            ", client=" + getClient() +
            ", createdBy=" + getCreatedBy() +
            ", assignedTo=" + getAssignedTo() +
            "}";
    }
}
