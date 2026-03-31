package com.geoedge.ims.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.geoedge.ims.domain.enumeration.EscalationReason;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * ESCALATION LOG
 * An immutable historical record every time a ticket moves
 * between support levels.
 * Matches Section 3.5 (Escalation Management) of the SRS.
 *
 * fromLevel + toLevel together show the direction of the move.
 * reason is chosen from EscalationReason enum (not free text)
 * so management can aggregate and report on escalation patterns.
 * details allows the escalating officer to add a free-text note.
 *
 * Records are NEVER deleted — management uses this history to
 * identify why tickets repeatedly escalate from L1 to L2 and
 * whether SLA improvements are needed.
 *
 * @EnableAudit: double-audits escalations for compliance —
 * the EscalationLog itself is immutable, but the audit trail
 * captures if anyone attempts to tamper with a log entry.
 */
@Entity
@Table(name = "escalation_log")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "escalationlog")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EscalationLog extends AbstractAuditingEntity<Long> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "from_level", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private InquiryLevel fromLevel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "to_level", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private InquiryLevel toLevel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private EscalationReason reason;

    @Lob
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.LONGVARCHAR)
    @Column(name = "details")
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
    private String details;

    @NotNull
    @Column(name = "escalated_at", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant escalatedAt;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "client" }, allowSetters = true)
    private UserProfile escalatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "client" }, allowSetters = true)
    private UserProfile assignedTo;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(
        value = { "commentses", "attachmentses", "escalationses", "project", "client", "createdBy", "assignedTo" },
        allowSetters = true
    )
    private Ticket ticket;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public EscalationLog id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InquiryLevel getFromLevel() {
        return this.fromLevel;
    }

    public EscalationLog fromLevel(InquiryLevel fromLevel) {
        this.setFromLevel(fromLevel);
        return this;
    }

    public void setFromLevel(InquiryLevel fromLevel) {
        this.fromLevel = fromLevel;
    }

    public InquiryLevel getToLevel() {
        return this.toLevel;
    }

    public EscalationLog toLevel(InquiryLevel toLevel) {
        this.setToLevel(toLevel);
        return this;
    }

    public void setToLevel(InquiryLevel toLevel) {
        this.toLevel = toLevel;
    }

    public EscalationReason getReason() {
        return this.reason;
    }

    public EscalationLog reason(EscalationReason reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(EscalationReason reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return this.details;
    }

    public EscalationLog details(String details) {
        this.setDetails(details);
        return this;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Instant getEscalatedAt() {
        return this.escalatedAt;
    }

    public EscalationLog escalatedAt(Instant escalatedAt) {
        this.setEscalatedAt(escalatedAt);
        return this;
    }

    public void setEscalatedAt(Instant escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public UserProfile getEscalatedBy() {
        return this.escalatedBy;
    }

    public void setEscalatedBy(UserProfile userProfile) {
        this.escalatedBy = userProfile;
    }

    public EscalationLog escalatedBy(UserProfile userProfile) {
        this.setEscalatedBy(userProfile);
        return this;
    }

    public UserProfile getAssignedTo() {
        return this.assignedTo;
    }

    public void setAssignedTo(UserProfile userProfile) {
        this.assignedTo = userProfile;
    }

    public EscalationLog assignedTo(UserProfile userProfile) {
        this.setAssignedTo(userProfile);
        return this;
    }

    public Ticket getTicket() {
        return this.ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public EscalationLog ticket(Ticket ticket) {
        this.setTicket(ticket);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EscalationLog)) {
            return false;
        }
        return getId() != null && getId().equals(((EscalationLog) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EscalationLog{" +
            "id=" + getId() +
            ", fromLevel='" + getFromLevel() + "'" +
            ", toLevel='" + getToLevel() + "'" +
            ", reason='" + getReason() + "'" +
            ", details='" + getDetails() + "'" +
            ", escalatedAt='" + getEscalatedAt() + "'" +
            "}";
    }
}
