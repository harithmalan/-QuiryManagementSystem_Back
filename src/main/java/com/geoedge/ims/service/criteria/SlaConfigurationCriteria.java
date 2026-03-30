package com.geoedge.ims.service.criteria;

import com.geoedge.ims.domain.enumeration.TicketPriority;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.geoedge.ims.domain.SlaConfiguration} entity. This class is used
 * in {@link com.geoedge.ims.web.rest.SlaConfigurationResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /sla-configurations?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SlaConfigurationCriteria implements Serializable, Criteria {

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

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private TicketPriorityFilter priority;

    private IntegerFilter responseHours;

    private IntegerFilter resolutionHours;

    private BooleanFilter isActive;

    private Boolean distinct;

    public SlaConfigurationCriteria() {}

    public SlaConfigurationCriteria(SlaConfigurationCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.priority = other.optionalPriority().map(TicketPriorityFilter::copy).orElse(null);
        this.responseHours = other.optionalResponseHours().map(IntegerFilter::copy).orElse(null);
        this.resolutionHours = other.optionalResolutionHours().map(IntegerFilter::copy).orElse(null);
        this.isActive = other.optionalIsActive().map(BooleanFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public SlaConfigurationCriteria copy() {
        return new SlaConfigurationCriteria(this);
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

    public IntegerFilter getResponseHours() {
        return responseHours;
    }

    public Optional<IntegerFilter> optionalResponseHours() {
        return Optional.ofNullable(responseHours);
    }

    public IntegerFilter responseHours() {
        if (responseHours == null) {
            setResponseHours(new IntegerFilter());
        }
        return responseHours;
    }

    public void setResponseHours(IntegerFilter responseHours) {
        this.responseHours = responseHours;
    }

    public IntegerFilter getResolutionHours() {
        return resolutionHours;
    }

    public Optional<IntegerFilter> optionalResolutionHours() {
        return Optional.ofNullable(resolutionHours);
    }

    public IntegerFilter resolutionHours() {
        if (resolutionHours == null) {
            setResolutionHours(new IntegerFilter());
        }
        return resolutionHours;
    }

    public void setResolutionHours(IntegerFilter resolutionHours) {
        this.resolutionHours = resolutionHours;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public Optional<BooleanFilter> optionalIsActive() {
        return Optional.ofNullable(isActive);
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            setIsActive(new BooleanFilter());
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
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
        final SlaConfigurationCriteria that = (SlaConfigurationCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(priority, that.priority) &&
            Objects.equals(responseHours, that.responseHours) &&
            Objects.equals(resolutionHours, that.resolutionHours) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, priority, responseHours, resolutionHours, isActive, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SlaConfigurationCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalPriority().map(f -> "priority=" + f + ", ").orElse("") +
            optionalResponseHours().map(f -> "responseHours=" + f + ", ").orElse("") +
            optionalResolutionHours().map(f -> "resolutionHours=" + f + ", ").orElse("") +
            optionalIsActive().map(f -> "isActive=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
