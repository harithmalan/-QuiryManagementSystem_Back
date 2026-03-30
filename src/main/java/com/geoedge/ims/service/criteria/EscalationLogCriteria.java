package com.geoedge.ims.service.criteria;

import com.geoedge.ims.domain.enumeration.EscalationReason;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.InquiryLevel;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.geoedge.ims.domain.EscalationLog} entity. This class is used
 * in {@link com.geoedge.ims.web.rest.EscalationLogResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /escalation-logs?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EscalationLogCriteria implements Serializable, Criteria {

    /**
     * Class for filtering InquiryLevel
     */
    public static class InquiryLevelFilter extends Filter<InquiryLevel> {

        public InquiryLevelFilter() {}

        public InquiryLevelFilter(InquiryLevelFilter filter) {
            super(filter);
        }

        @Override
        public InquiryLevelFilter copy() {
            return new InquiryLevelFilter(this);
        }
    }

    /**
     * Class for filtering EscalationReason
     */
    public static class EscalationReasonFilter extends Filter<EscalationReason> {

        public EscalationReasonFilter() {}

        public EscalationReasonFilter(EscalationReasonFilter filter) {
            super(filter);
        }

        @Override
        public EscalationReasonFilter copy() {
            return new EscalationReasonFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private InquiryLevelFilter fromLevel;

    private InquiryLevelFilter toLevel;

    private EscalationReasonFilter reason;

    private InstantFilter escalatedAt;

    private LongFilter escalatedById;

    private LongFilter assignedToId;

    private LongFilter ticketId;

    private Boolean distinct;

    public EscalationLogCriteria() {}

    public EscalationLogCriteria(EscalationLogCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.fromLevel = other.optionalFromLevel().map(InquiryLevelFilter::copy).orElse(null);
        this.toLevel = other.optionalToLevel().map(InquiryLevelFilter::copy).orElse(null);
        this.reason = other.optionalReason().map(EscalationReasonFilter::copy).orElse(null);
        this.escalatedAt = other.optionalEscalatedAt().map(InstantFilter::copy).orElse(null);
        this.escalatedById = other.optionalEscalatedById().map(LongFilter::copy).orElse(null);
        this.assignedToId = other.optionalAssignedToId().map(LongFilter::copy).orElse(null);
        this.ticketId = other.optionalTicketId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EscalationLogCriteria copy() {
        return new EscalationLogCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public InquiryLevelFilter getFromLevel() {
        return fromLevel;
    }

    public Optional<InquiryLevelFilter> optionalFromLevel() {
        return Optional.ofNullable(fromLevel);
    }

    public InquiryLevelFilter fromLevel() {
        if (fromLevel == null) {
            setFromLevel(new InquiryLevelFilter());
        }
        return fromLevel;
    }

    public void setFromLevel(InquiryLevelFilter fromLevel) {
        this.fromLevel = fromLevel;
    }

    public InquiryLevelFilter getToLevel() {
        return toLevel;
    }

    public Optional<InquiryLevelFilter> optionalToLevel() {
        return Optional.ofNullable(toLevel);
    }

    public InquiryLevelFilter toLevel() {
        if (toLevel == null) {
            setToLevel(new InquiryLevelFilter());
        }
        return toLevel;
    }

    public void setToLevel(InquiryLevelFilter toLevel) {
        this.toLevel = toLevel;
    }

    public EscalationReasonFilter getReason() {
        return reason;
    }

    public Optional<EscalationReasonFilter> optionalReason() {
        return Optional.ofNullable(reason);
    }

    public EscalationReasonFilter reason() {
        if (reason == null) {
            setReason(new EscalationReasonFilter());
        }
        return reason;
    }

    public void setReason(EscalationReasonFilter reason) {
        this.reason = reason;
    }

    public InstantFilter getEscalatedAt() {
        return escalatedAt;
    }

    public Optional<InstantFilter> optionalEscalatedAt() {
        return Optional.ofNullable(escalatedAt);
    }

    public InstantFilter escalatedAt() {
        if (escalatedAt == null) {
            setEscalatedAt(new InstantFilter());
        }
        return escalatedAt;
    }

    public void setEscalatedAt(InstantFilter escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public LongFilter getEscalatedById() {
        return escalatedById;
    }

    public Optional<LongFilter> optionalEscalatedById() {
        return Optional.ofNullable(escalatedById);
    }

    public LongFilter escalatedById() {
        if (escalatedById == null) {
            setEscalatedById(new LongFilter());
        }
        return escalatedById;
    }

    public void setEscalatedById(LongFilter escalatedById) {
        this.escalatedById = escalatedById;
    }

    public LongFilter getAssignedToId() {
        return assignedToId;
    }

    public Optional<LongFilter> optionalAssignedToId() {
        return Optional.ofNullable(assignedToId);
    }

    public LongFilter assignedToId() {
        if (assignedToId == null) {
            setAssignedToId(new LongFilter());
        }
        return assignedToId;
    }

    public void setAssignedToId(LongFilter assignedToId) {
        this.assignedToId = assignedToId;
    }

    public LongFilter getTicketId() {
        return ticketId;
    }

    public Optional<LongFilter> optionalTicketId() {
        return Optional.ofNullable(ticketId);
    }

    public LongFilter ticketId() {
        if (ticketId == null) {
            setTicketId(new LongFilter());
        }
        return ticketId;
    }

    public void setTicketId(LongFilter ticketId) {
        this.ticketId = ticketId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final EscalationLogCriteria that = (EscalationLogCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(fromLevel, that.fromLevel) &&
            Objects.equals(toLevel, that.toLevel) &&
            Objects.equals(reason, that.reason) &&
            Objects.equals(escalatedAt, that.escalatedAt) &&
            Objects.equals(escalatedById, that.escalatedById) &&
            Objects.equals(assignedToId, that.assignedToId) &&
            Objects.equals(ticketId, that.ticketId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fromLevel, toLevel, reason, escalatedAt, escalatedById, assignedToId, ticketId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EscalationLogCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalFromLevel().map(f -> "fromLevel=" + f + ", ").orElse("") +
            optionalToLevel().map(f -> "toLevel=" + f + ", ").orElse("") +
            optionalReason().map(f -> "reason=" + f + ", ").orElse("") +
            optionalEscalatedAt().map(f -> "escalatedAt=" + f + ", ").orElse("") +
            optionalEscalatedById().map(f -> "escalatedById=" + f + ", ").orElse("") +
            optionalAssignedToId().map(f -> "assignedToId=" + f + ", ").orElse("") +
            optionalTicketId().map(f -> "ticketId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
