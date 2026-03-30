package com.geoedge.ims.service.criteria;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.geoedge.ims.domain.EntityAuditEvent} entity. This class is used
 * in {@link com.geoedge.ims.web.rest.EntityAuditEventResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /entity-audit-events?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EntityAuditEventCriteria implements Serializable, Criteria {

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private LongFilter entityId;

    private StringFilter entityType;

    private StringFilter action;

    private IntegerFilter commitVersion;

    private StringFilter modifiedBy;

    private InstantFilter modifiedDate;

    private Boolean distinct;

    public EntityAuditEventCriteria() {}

    public EntityAuditEventCriteria(EntityAuditEventCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.entityId = other.optionalEntityId().map(LongFilter::copy).orElse(null);
        this.entityType = other.optionalEntityType().map(StringFilter::copy).orElse(null);
        this.action = other.optionalAction().map(StringFilter::copy).orElse(null);
        this.commitVersion = other.optionalCommitVersion().map(IntegerFilter::copy).orElse(null);
        this.modifiedBy = other.optionalModifiedBy().map(StringFilter::copy).orElse(null);
        this.modifiedDate = other.optionalModifiedDate().map(InstantFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EntityAuditEventCriteria copy() {
        return new EntityAuditEventCriteria(this);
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

    public LongFilter getEntityId() {
        return entityId;
    }

    public Optional<LongFilter> optionalEntityId() {
        return Optional.ofNullable(entityId);
    }

    public LongFilter entityId() {
        if (entityId == null) {
            setEntityId(new LongFilter());
        }
        return entityId;
    }

    public void setEntityId(LongFilter entityId) {
        this.entityId = entityId;
    }

    public StringFilter getEntityType() {
        return entityType;
    }

    public Optional<StringFilter> optionalEntityType() {
        return Optional.ofNullable(entityType);
    }

    public StringFilter entityType() {
        if (entityType == null) {
            setEntityType(new StringFilter());
        }
        return entityType;
    }

    public void setEntityType(StringFilter entityType) {
        this.entityType = entityType;
    }

    public StringFilter getAction() {
        return action;
    }

    public Optional<StringFilter> optionalAction() {
        return Optional.ofNullable(action);
    }

    public StringFilter action() {
        if (action == null) {
            setAction(new StringFilter());
        }
        return action;
    }

    public void setAction(StringFilter action) {
        this.action = action;
    }

    public IntegerFilter getCommitVersion() {
        return commitVersion;
    }

    public Optional<IntegerFilter> optionalCommitVersion() {
        return Optional.ofNullable(commitVersion);
    }

    public IntegerFilter commitVersion() {
        if (commitVersion == null) {
            setCommitVersion(new IntegerFilter());
        }
        return commitVersion;
    }

    public void setCommitVersion(IntegerFilter commitVersion) {
        this.commitVersion = commitVersion;
    }

    public StringFilter getModifiedBy() {
        return modifiedBy;
    }

    public Optional<StringFilter> optionalModifiedBy() {
        return Optional.ofNullable(modifiedBy);
    }

    public StringFilter modifiedBy() {
        if (modifiedBy == null) {
            setModifiedBy(new StringFilter());
        }
        return modifiedBy;
    }

    public void setModifiedBy(StringFilter modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public InstantFilter getModifiedDate() {
        return modifiedDate;
    }

    public Optional<InstantFilter> optionalModifiedDate() {
        return Optional.ofNullable(modifiedDate);
    }

    public InstantFilter modifiedDate() {
        if (modifiedDate == null) {
            setModifiedDate(new InstantFilter());
        }
        return modifiedDate;
    }

    public void setModifiedDate(InstantFilter modifiedDate) {
        this.modifiedDate = modifiedDate;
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
        final EntityAuditEventCriteria that = (EntityAuditEventCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(entityId, that.entityId) &&
            Objects.equals(entityType, that.entityType) &&
            Objects.equals(action, that.action) &&
            Objects.equals(commitVersion, that.commitVersion) &&
            Objects.equals(modifiedBy, that.modifiedBy) &&
            Objects.equals(modifiedDate, that.modifiedDate) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, entityId, entityType, action, commitVersion, modifiedBy, modifiedDate, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EntityAuditEventCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalEntityId().map(f -> "entityId=" + f + ", ").orElse("") +
            optionalEntityType().map(f -> "entityType=" + f + ", ").orElse("") +
            optionalAction().map(f -> "action=" + f + ", ").orElse("") +
            optionalCommitVersion().map(f -> "commitVersion=" + f + ", ").orElse("") +
            optionalModifiedBy().map(f -> "modifiedBy=" + f + ", ").orElse("") +
            optionalModifiedDate().map(f -> "modifiedDate=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
