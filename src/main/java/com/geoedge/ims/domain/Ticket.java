package com.geoedge.ims.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.TicketCategory;
import com.geoedge.ims.domain.enumeration.TicketPriority;
import com.geoedge.ims.domain.enumeration.TicketStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * TICKET
 * The central entity of the entire system.
 * Matches Section 3.3 (Ticket Management) and
 * Section 6 (Data Requirements) of the SRS.
 *
 * Every field maps directly to an SRS data requirement:
 * ticketNumber     → auto-generated human-readable ID (e.g. GEO-0042)
 * title            → brief summary of the issue
 * description      → full details from the client
 * category         → routing and reporting classification
 * priority         → drives SLA deadline calculation
 * status           → current lifecycle stage (from TicketStatus enum)
 * inquiryLevel     → which team handles it (L1/L2/L3)
 * slaDeadline      → calculated from priority at creation via SlaConfiguration
 * resolvedAt       → timestamp when staff marked as resolved
 * closedAt         → timestamp when client confirmed closure
 * resolutionDetails→ what was done to fix the issue
 * clientConfirmed  → true when client clicks \"Confirm Resolution\"
 * reopenReason     → captured if client rejects resolution
 *
 * @EnableAudit: every status change, reassignment, priority
 * update, and SLA modification is tracked — this is the most
 * important audit trail in the entire system.
 */
@Entity
@Table(name = "ticket")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "ticket")
@EntityListeners(AuditingEntityListener.class)
@JsonIgnoreProperties(value = { "createdBy", "createdDate", "lastModifiedBy", "lastModifiedDate" }, allowGetters = true)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Ticket implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @org.springframework.data.annotation.CreatedBy
    @Column(name = "created_by", nullable = false, length = 50, updatable = false)
    private String createdBy;

    @org.springframework.data.annotation.CreatedDate
    @Column(name = "created_date", updatable = false)
    private Instant createdDate = Instant.now();

    @org.springframework.data.annotation.LastModifiedBy
    @Column(name = "last_modified_by", length = 50)
    private String lastModifiedBy;

    @org.springframework.data.annotation.LastModifiedDate
    @Column(name = "last_modified_date")
    private Instant lastModifiedDate = Instant.now();

    @NotNull
    @Size(max = 20)
    @Column(name = "ticket_number", length = 20, nullable = false, unique = true)
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String ticketNumber;

    @NotNull
    @Size(min = 5, max = 200)
    @Column(name = "title", length = 200, nullable = false)
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String title;

    @Lob
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.LONGVARCHAR)
    @Column(name = "description", nullable = false)
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TicketCategory category;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TicketPriority priority;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TicketStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "inquiry_level", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private InquiryLevel inquiryLevel;

    @Column(name = "sla_deadline")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant slaDeadline;

    @Column(name = "resolved_at")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant resolvedAt;

    @Column(name = "closed_at")
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant closedAt;

    @Lob
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.LONGVARCHAR)
    @Column(name = "resolution_details")
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String resolutionDetails;

    @Column(name = "client_confirmed")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Boolean)
    private Boolean clientConfirmed;

    @Lob
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.LONGVARCHAR)
    @Column(name = "reopen_reason")
    @org.springframework.data.elasticsearch.annotations.MultiField(
        mainField = @org.springframework.data.elasticsearch.annotations.Field(
            type = org.springframework.data.elasticsearch.annotations.FieldType.Text
        ),
        otherFields = {
            @org.springframework.data.elasticsearch.annotations.InnerField(
                suffix = "keyword",
                type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword,
                ignoreAbove = 256
            ),
        }
    )
    private String reopenReason;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ticket")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "author", "ticket" }, allowSetters = true)
    private Set<TicketComment> commentses = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ticket")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "comment", "uploadedBy", "ticket" }, allowSetters = true)
    private Set<Attachment> attachmentses = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "ticket")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "escalatedBy", "assignedTo", "ticket" }, allowSetters = true)
    private Set<EscalationLog> escalationses = new HashSet<>();

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "client" }, allowSetters = true)
    private Project project;

    @ManyToOne(optional = false)
    @NotNull
    private Client client;

    @ManyToOne(optional = false)
    @NotNull
    @JoinColumn(name = "created_by_id")
    @JsonIgnoreProperties(value = { "client" }, allowSetters = true)
    private UserProfile creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "client" }, allowSetters = true)
    private UserProfile assignedTo;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Ticket id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Ticket createdBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public Ticket createdDate(Instant createdDate) {
        this.createdDate = createdDate;
        return this;
    }

    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }

    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    public Ticket lastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
        return this;
    }

    public void setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    public Instant getLastModifiedDate() {
        return lastModifiedDate;
    }

    public Ticket lastModifiedDate(Instant lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
        return this;
    }

    public void setLastModifiedDate(Instant lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    public String getTicketNumber() {
        return this.ticketNumber;
    }

    public Ticket ticketNumber(String ticketNumber) {
        this.setTicketNumber(ticketNumber);
        return this;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getTitle() {
        return this.title;
    }

    public Ticket title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public Ticket description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketCategory getCategory() {
        return this.category;
    }

    public Ticket category(TicketCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public TicketPriority getPriority() {
        return this.priority;
    }

    public Ticket priority(TicketPriority priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return this.status;
    }

    public Ticket status(TicketStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public InquiryLevel getInquiryLevel() {
        return this.inquiryLevel;
    }

    public Ticket inquiryLevel(InquiryLevel inquiryLevel) {
        this.setInquiryLevel(inquiryLevel);
        return this;
    }

    public void setInquiryLevel(InquiryLevel inquiryLevel) {
        this.inquiryLevel = inquiryLevel;
    }

    public Instant getSlaDeadline() {
        return this.slaDeadline;
    }

    public Ticket slaDeadline(Instant slaDeadline) {
        this.setSlaDeadline(slaDeadline);
        return this;
    }

    public void setSlaDeadline(Instant slaDeadline) {
        this.slaDeadline = slaDeadline;
    }

    public Instant getResolvedAt() {
        return this.resolvedAt;
    }

    public Ticket resolvedAt(Instant resolvedAt) {
        this.setResolvedAt(resolvedAt);
        return this;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Instant getClosedAt() {
        return this.closedAt;
    }

    public Ticket closedAt(Instant closedAt) {
        this.setClosedAt(closedAt);
        return this;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public String getResolutionDetails() {
        return this.resolutionDetails;
    }

    public Ticket resolutionDetails(String resolutionDetails) {
        this.setResolutionDetails(resolutionDetails);
        return this;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }

    public Boolean getClientConfirmed() {
        return this.clientConfirmed;
    }

    public Ticket clientConfirmed(Boolean clientConfirmed) {
        this.setClientConfirmed(clientConfirmed);
        return this;
    }

    public void setClientConfirmed(Boolean clientConfirmed) {
        this.clientConfirmed = clientConfirmed;
    }

    public String getReopenReason() {
        return this.reopenReason;
    }

    public Ticket reopenReason(String reopenReason) {
        this.setReopenReason(reopenReason);
        return this;
    }

    public void setReopenReason(String reopenReason) {
        this.reopenReason = reopenReason;
    }

    public Set<TicketComment> getCommentses() {
        return this.commentses;
    }

    public void setCommentses(Set<TicketComment> ticketComments) {
        if (this.commentses != null) {
            this.commentses.forEach(i -> i.setTicket(null));
        }
        if (ticketComments != null) {
            ticketComments.forEach(i -> i.setTicket(this));
        }
        this.commentses = ticketComments;
    }

    public Ticket commentses(Set<TicketComment> ticketComments) {
        this.setCommentses(ticketComments);
        return this;
    }

    public Ticket addComments(TicketComment ticketComment) {
        this.commentses.add(ticketComment);
        ticketComment.setTicket(this);
        return this;
    }

    public Ticket removeComments(TicketComment ticketComment) {
        this.commentses.remove(ticketComment);
        ticketComment.setTicket(null);
        return this;
    }

    public Set<Attachment> getAttachmentses() {
        return this.attachmentses;
    }

    public void setAttachmentses(Set<Attachment> attachments) {
        if (this.attachmentses != null) {
            this.attachmentses.forEach(i -> i.setTicket(null));
        }
        if (attachments != null) {
            attachments.forEach(i -> i.setTicket(this));
        }
        this.attachmentses = attachments;
    }

    public Ticket attachmentses(Set<Attachment> attachments) {
        this.setAttachmentses(attachments);
        return this;
    }

    public Ticket addAttachments(Attachment attachment) {
        this.attachmentses.add(attachment);
        attachment.setTicket(this);
        return this;
    }

    public Ticket removeAttachments(Attachment attachment) {
        this.attachmentses.remove(attachment);
        attachment.setTicket(null);
        return this;
    }

    public Set<EscalationLog> getEscalationses() {
        return this.escalationses;
    }

    public void setEscalationses(Set<EscalationLog> escalationLogs) {
        if (this.escalationses != null) {
            this.escalationses.forEach(i -> i.setTicket(null));
        }
        if (escalationLogs != null) {
            escalationLogs.forEach(i -> i.setTicket(this));
        }
        this.escalationses = escalationLogs;
    }

    public Ticket escalationses(Set<EscalationLog> escalationLogs) {
        this.setEscalationses(escalationLogs);
        return this;
    }

    public Ticket addEscalations(EscalationLog escalationLog) {
        this.escalationses.add(escalationLog);
        escalationLog.setTicket(this);
        return this;
    }

    public Ticket removeEscalations(EscalationLog escalationLog) {
        this.escalationses.remove(escalationLog);
        escalationLog.setTicket(null);
        return this;
    }

    public Project getProject() {
        return this.project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Ticket project(Project project) {
        this.setProject(project);
        return this;
    }

    public Client getClient() {
        return this.client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Ticket client(Client client) {
        this.setClient(client);
        return this;
    }

    public UserProfile getCreator() {
        return this.creator;
    }

    public void setCreator(UserProfile userProfile) {
        this.creator = userProfile;
    }

    public Ticket creator(UserProfile userProfile) {
        this.setCreator(userProfile);
        return this;
    }

    public UserProfile getAssignedTo() {
        return this.assignedTo;
    }

    public void setAssignedTo(UserProfile userProfile) {
        this.assignedTo = userProfile;
    }

    public Ticket assignedTo(UserProfile userProfile) {
        this.setAssignedTo(userProfile);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Ticket)) {
            return false;
        }
        return getId() != null && getId().equals(((Ticket) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Ticket{" +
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
            "}";
    }
}
