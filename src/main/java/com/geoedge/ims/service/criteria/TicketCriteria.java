package com.geoedge.ims.service.criteria;

import com.geoedge.ims.domain.enumeration.InquiryLevel;
import com.geoedge.ims.domain.enumeration.TicketCategory;
import com.geoedge.ims.domain.enumeration.TicketPriority;
import com.geoedge.ims.domain.enumeration.TicketStatus;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.geoedge.ims.domain.Ticket} entity. This class is used
 * in {@link com.geoedge.ims.web.rest.TicketResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /tickets?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TicketCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TicketCategory
     */
    public static class TicketCategoryFilter extends Filter<TicketCategory> {

        public TicketCategoryFilter() {}

        public TicketCategoryFilter(TicketCategoryFilter filter) {
            super(filter);
        }

        @Override
        public TicketCategoryFilter copy() {
            return new TicketCategoryFilter(this);
        }
    }

    /**
     * Class for filtering TicketPriority
     */
    public static class TicketPriorityFilter extends Filter<TicketPriority> {

        public TicketPriorityFilter() {}

        public TicketPriorityFilter(TicketPriorityFilter filter) {
            super(filter);
        }

        @Override
        public TicketPriorityFilter copy() {
            return new TicketPriorityFilter(this);
        }
    }

    /**
     * Class for filtering TicketStatus
     */
    public static class TicketStatusFilter extends Filter<TicketStatus> {

        public TicketStatusFilter() {}

        public TicketStatusFilter(TicketStatusFilter filter) {
            super(filter);
        }

        @Override
        public TicketStatusFilter copy() {
            return new TicketStatusFilter(this);
        }
    }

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

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter ticketNumber;

    private StringFilter title;

    private TicketCategoryFilter category;

    private TicketPriorityFilter priority;

    private TicketStatusFilter status;

    private InquiryLevelFilter inquiryLevel;

    private InstantFilter slaDeadline;

    private InstantFilter resolvedAt;

    private InstantFilter closedAt;

    private BooleanFilter clientConfirmed;

    private LongFilter commentsId;

    private LongFilter attachmentsId;

    private LongFilter escalationsId;

    private LongFilter projectId;

    private LongFilter clientId;

    private LongFilter createdById;

    private LongFilter assignedToId;

    private Boolean distinct;

    public TicketCriteria() {}

    public TicketCriteria(TicketCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.ticketNumber = other.optionalTicketNumber().map(StringFilter::copy).orElse(null);
        this.title = other.optionalTitle().map(StringFilter::copy).orElse(null);
        this.category = other.optionalCategory().map(TicketCategoryFilter::copy).orElse(null);
        this.priority = other.optionalPriority().map(TicketPriorityFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(TicketStatusFilter::copy).orElse(null);
        this.inquiryLevel = other.optionalInquiryLevel().map(InquiryLevelFilter::copy).orElse(null);
        this.slaDeadline = other.optionalSlaDeadline().map(InstantFilter::copy).orElse(null);
        this.resolvedAt = other.optionalResolvedAt().map(InstantFilter::copy).orElse(null);
        this.closedAt = other.optionalClosedAt().map(InstantFilter::copy).orElse(null);
        this.clientConfirmed = other.optionalClientConfirmed().map(BooleanFilter::copy).orElse(null);
        this.commentsId = other.optionalCommentsId().map(LongFilter::copy).orElse(null);
        this.attachmentsId = other.optionalAttachmentsId().map(LongFilter::copy).orElse(null);
        this.escalationsId = other.optionalEscalationsId().map(LongFilter::copy).orElse(null);
        this.projectId = other.optionalProjectId().map(LongFilter::copy).orElse(null);
        this.clientId = other.optionalClientId().map(LongFilter::copy).orElse(null);
        this.createdById = other.optionalCreatedById().map(LongFilter::copy).orElse(null);
        this.assignedToId = other.optionalAssignedToId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TicketCriteria copy() {
        return new TicketCriteria(this);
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

    public StringFilter getTicketNumber() {
        return ticketNumber;
    }

    public Optional<StringFilter> optionalTicketNumber() {
        return Optional.ofNullable(ticketNumber);
    }

    public StringFilter ticketNumber() {
        if (ticketNumber == null) {
            setTicketNumber(new StringFilter());
        }
        return ticketNumber;
    }

    public void setTicketNumber(StringFilter ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public StringFilter getTitle() {
        return title;
    }

    public Optional<StringFilter> optionalTitle() {
        return Optional.ofNullable(title);
    }

    public StringFilter title() {
        if (title == null) {
            setTitle(new StringFilter());
        }
        return title;
    }

    public void setTitle(StringFilter title) {
        this.title = title;
    }

    public TicketCategoryFilter getCategory() {
        return category;
    }

    public Optional<TicketCategoryFilter> optionalCategory() {
        return Optional.ofNullable(category);
    }

    public TicketCategoryFilter category() {
        if (category == null) {
            setCategory(new TicketCategoryFilter());
        }
        return category;
    }

    public void setCategory(TicketCategoryFilter category) {
        this.category = category;
    }

    public TicketPriorityFilter getPriority() {
        return priority;
    }

    public Optional<TicketPriorityFilter> optionalPriority() {
        return Optional.ofNullable(priority);
    }

    public TicketPriorityFilter priority() {
        if (priority == null) {
            setPriority(new TicketPriorityFilter());
        }
        return priority;
    }

    public void setPriority(TicketPriorityFilter priority) {
        this.priority = priority;
    }

    public TicketStatusFilter getStatus() {
        return status;
    }

    public Optional<TicketStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public TicketStatusFilter status() {
        if (status == null) {
            setStatus(new TicketStatusFilter());
        }
        return status;
    }

    public void setStatus(TicketStatusFilter status) {
        this.status = status;
    }

    public InquiryLevelFilter getInquiryLevel() {
        return inquiryLevel;
    }

    public Optional<InquiryLevelFilter> optionalInquiryLevel() {
        return Optional.ofNullable(inquiryLevel);
    }

    public InquiryLevelFilter inquiryLevel() {
        if (inquiryLevel == null) {
            setInquiryLevel(new InquiryLevelFilter());
        }
        return inquiryLevel;
    }

    public void setInquiryLevel(InquiryLevelFilter inquiryLevel) {
        this.inquiryLevel = inquiryLevel;
    }

    public InstantFilter getSlaDeadline() {
        return slaDeadline;
    }

    public Optional<InstantFilter> optionalSlaDeadline() {
        return Optional.ofNullable(slaDeadline);
    }

    public InstantFilter slaDeadline() {
        if (slaDeadline == null) {
            setSlaDeadline(new InstantFilter());
        }
        return slaDeadline;
    }

    public void setSlaDeadline(InstantFilter slaDeadline) {
        this.slaDeadline = slaDeadline;
    }

    public InstantFilter getResolvedAt() {
        return resolvedAt;
    }

    public Optional<InstantFilter> optionalResolvedAt() {
        return Optional.ofNullable(resolvedAt);
    }

    public InstantFilter resolvedAt() {
        if (resolvedAt == null) {
            setResolvedAt(new InstantFilter());
        }
        return resolvedAt;
    }

    public void setResolvedAt(InstantFilter resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public InstantFilter getClosedAt() {
        return closedAt;
    }

    public Optional<InstantFilter> optionalClosedAt() {
        return Optional.ofNullable(closedAt);
    }

    public InstantFilter closedAt() {
        if (closedAt == null) {
            setClosedAt(new InstantFilter());
        }
        return closedAt;
    }

    public void setClosedAt(InstantFilter closedAt) {
        this.closedAt = closedAt;
    }

    public BooleanFilter getClientConfirmed() {
        return clientConfirmed;
    }

    public Optional<BooleanFilter> optionalClientConfirmed() {
        return Optional.ofNullable(clientConfirmed);
    }

    public BooleanFilter clientConfirmed() {
        if (clientConfirmed == null) {
            setClientConfirmed(new BooleanFilter());
        }
        return clientConfirmed;
    }

    public void setClientConfirmed(BooleanFilter clientConfirmed) {
        this.clientConfirmed = clientConfirmed;
    }

    public LongFilter getCommentsId() {
        return commentsId;
    }

    public Optional<LongFilter> optionalCommentsId() {
        return Optional.ofNullable(commentsId);
    }

    public LongFilter commentsId() {
        if (commentsId == null) {
            setCommentsId(new LongFilter());
        }
        return commentsId;
    }

    public void setCommentsId(LongFilter commentsId) {
        this.commentsId = commentsId;
    }

    public LongFilter getAttachmentsId() {
        return attachmentsId;
    }

    public Optional<LongFilter> optionalAttachmentsId() {
        return Optional.ofNullable(attachmentsId);
    }

    public LongFilter attachmentsId() {
        if (attachmentsId == null) {
            setAttachmentsId(new LongFilter());
        }
        return attachmentsId;
    }

    public void setAttachmentsId(LongFilter attachmentsId) {
        this.attachmentsId = attachmentsId;
    }

    public LongFilter getEscalationsId() {
        return escalationsId;
    }

    public Optional<LongFilter> optionalEscalationsId() {
        return Optional.ofNullable(escalationsId);
    }

    public LongFilter escalationsId() {
        if (escalationsId == null) {
            setEscalationsId(new LongFilter());
        }
        return escalationsId;
    }

    public void setEscalationsId(LongFilter escalationsId) {
        this.escalationsId = escalationsId;
    }

    public LongFilter getProjectId() {
        return projectId;
    }

    public Optional<LongFilter> optionalProjectId() {
        return Optional.ofNullable(projectId);
    }

    public LongFilter projectId() {
        if (projectId == null) {
            setProjectId(new LongFilter());
        }
        return projectId;
    }

    public void setProjectId(LongFilter projectId) {
        this.projectId = projectId;
    }

    public LongFilter getClientId() {
        return clientId;
    }

    public Optional<LongFilter> optionalClientId() {
        return Optional.ofNullable(clientId);
    }

    public LongFilter clientId() {
        if (clientId == null) {
            setClientId(new LongFilter());
        }
        return clientId;
    }

    public void setClientId(LongFilter clientId) {
        this.clientId = clientId;
    }

    public LongFilter getCreatedById() {
        return createdById;
    }

    public Optional<LongFilter> optionalCreatedById() {
        return Optional.ofNullable(createdById);
    }

    public LongFilter createdById() {
        if (createdById == null) {
            setCreatedById(new LongFilter());
        }
        return createdById;
    }

    public void setCreatedById(LongFilter createdById) {
        this.createdById = createdById;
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
        final TicketCriteria that = (TicketCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(ticketNumber, that.ticketNumber) &&
            Objects.equals(title, that.title) &&
            Objects.equals(category, that.category) &&
            Objects.equals(priority, that.priority) &&
            Objects.equals(status, that.status) &&
            Objects.equals(inquiryLevel, that.inquiryLevel) &&
            Objects.equals(slaDeadline, that.slaDeadline) &&
            Objects.equals(resolvedAt, that.resolvedAt) &&
            Objects.equals(closedAt, that.closedAt) &&
            Objects.equals(clientConfirmed, that.clientConfirmed) &&
            Objects.equals(commentsId, that.commentsId) &&
            Objects.equals(attachmentsId, that.attachmentsId) &&
            Objects.equals(escalationsId, that.escalationsId) &&
            Objects.equals(projectId, that.projectId) &&
            Objects.equals(clientId, that.clientId) &&
            Objects.equals(createdById, that.createdById) &&
            Objects.equals(assignedToId, that.assignedToId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            ticketNumber,
            title,
            category,
            priority,
            status,
            inquiryLevel,
            slaDeadline,
            resolvedAt,
            closedAt,
            clientConfirmed,
            commentsId,
            attachmentsId,
            escalationsId,
            projectId,
            clientId,
            createdById,
            assignedToId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TicketCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTicketNumber().map(f -> "ticketNumber=" + f + ", ").orElse("") +
            optionalTitle().map(f -> "title=" + f + ", ").orElse("") +
            optionalCategory().map(f -> "category=" + f + ", ").orElse("") +
            optionalPriority().map(f -> "priority=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalInquiryLevel().map(f -> "inquiryLevel=" + f + ", ").orElse("") +
            optionalSlaDeadline().map(f -> "slaDeadline=" + f + ", ").orElse("") +
            optionalResolvedAt().map(f -> "resolvedAt=" + f + ", ").orElse("") +
            optionalClosedAt().map(f -> "closedAt=" + f + ", ").orElse("") +
            optionalClientConfirmed().map(f -> "clientConfirmed=" + f + ", ").orElse("") +
            optionalCommentsId().map(f -> "commentsId=" + f + ", ").orElse("") +
            optionalAttachmentsId().map(f -> "attachmentsId=" + f + ", ").orElse("") +
            optionalEscalationsId().map(f -> "escalationsId=" + f + ", ").orElse("") +
            optionalProjectId().map(f -> "projectId=" + f + ", ").orElse("") +
            optionalClientId().map(f -> "clientId=" + f + ", ").orElse("") +
            optionalCreatedById().map(f -> "createdById=" + f + ", ").orElse("") +
            optionalAssignedToId().map(f -> "assignedToId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
