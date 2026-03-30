package com.geoedge.ims.service.criteria;

import com.geoedge.ims.domain.enumeration.ClientStatus;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.geoedge.ims.domain.Client} entity. This class is used
 * in {@link com.geoedge.ims.web.rest.ClientResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /clients?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClientCriteria implements Serializable, Criteria {

    /**
     * Class for filtering ClientStatus
     */
    public static class ClientStatusFilter extends Filter<ClientStatus> {

        public ClientStatusFilter() {}

        public ClientStatusFilter(ClientStatusFilter filter) {
            super(filter);
        }

        @Override
        public ClientStatusFilter copy() {
            return new ClientStatusFilter(this);
        }
    }

    @Serial
    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter companyName;

    private StringFilter contactEmail;

    private StringFilter contactPhone;

    private LocalDateFilter warrantyStart;

    private LocalDateFilter warrantyEnd;

    private LocalDateFilter supportStart;

    private LocalDateFilter supportEnd;

    private ClientStatusFilter status;

    private Boolean distinct;

    public ClientCriteria() {}

    public ClientCriteria(ClientCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.companyName = other.optionalCompanyName().map(StringFilter::copy).orElse(null);
        this.contactEmail = other.optionalContactEmail().map(StringFilter::copy).orElse(null);
        this.contactPhone = other.optionalContactPhone().map(StringFilter::copy).orElse(null);
        this.warrantyStart = other.optionalWarrantyStart().map(LocalDateFilter::copy).orElse(null);
        this.warrantyEnd = other.optionalWarrantyEnd().map(LocalDateFilter::copy).orElse(null);
        this.supportStart = other.optionalSupportStart().map(LocalDateFilter::copy).orElse(null);
        this.supportEnd = other.optionalSupportEnd().map(LocalDateFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(ClientStatusFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ClientCriteria copy() {
        return new ClientCriteria(this);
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

    public StringFilter getCompanyName() {
        return companyName;
    }

    public Optional<StringFilter> optionalCompanyName() {
        return Optional.ofNullable(companyName);
    }

    public StringFilter companyName() {
        if (companyName == null) {
            setCompanyName(new StringFilter());
        }
        return companyName;
    }

    public void setCompanyName(StringFilter companyName) {
        this.companyName = companyName;
    }

    public StringFilter getContactEmail() {
        return contactEmail;
    }

    public Optional<StringFilter> optionalContactEmail() {
        return Optional.ofNullable(contactEmail);
    }

    public StringFilter contactEmail() {
        if (contactEmail == null) {
            setContactEmail(new StringFilter());
        }
        return contactEmail;
    }

    public void setContactEmail(StringFilter contactEmail) {
        this.contactEmail = contactEmail;
    }

    public StringFilter getContactPhone() {
        return contactPhone;
    }

    public Optional<StringFilter> optionalContactPhone() {
        return Optional.ofNullable(contactPhone);
    }

    public StringFilter contactPhone() {
        if (contactPhone == null) {
            setContactPhone(new StringFilter());
        }
        return contactPhone;
    }

    public void setContactPhone(StringFilter contactPhone) {
        this.contactPhone = contactPhone;
    }

    public LocalDateFilter getWarrantyStart() {
        return warrantyStart;
    }

    public Optional<LocalDateFilter> optionalWarrantyStart() {
        return Optional.ofNullable(warrantyStart);
    }

    public LocalDateFilter warrantyStart() {
        if (warrantyStart == null) {
            setWarrantyStart(new LocalDateFilter());
        }
        return warrantyStart;
    }

    public void setWarrantyStart(LocalDateFilter warrantyStart) {
        this.warrantyStart = warrantyStart;
    }

    public LocalDateFilter getWarrantyEnd() {
        return warrantyEnd;
    }

    public Optional<LocalDateFilter> optionalWarrantyEnd() {
        return Optional.ofNullable(warrantyEnd);
    }

    public LocalDateFilter warrantyEnd() {
        if (warrantyEnd == null) {
            setWarrantyEnd(new LocalDateFilter());
        }
        return warrantyEnd;
    }

    public void setWarrantyEnd(LocalDateFilter warrantyEnd) {
        this.warrantyEnd = warrantyEnd;
    }

    public LocalDateFilter getSupportStart() {
        return supportStart;
    }

    public Optional<LocalDateFilter> optionalSupportStart() {
        return Optional.ofNullable(supportStart);
    }

    public LocalDateFilter supportStart() {
        if (supportStart == null) {
            setSupportStart(new LocalDateFilter());
        }
        return supportStart;
    }

    public void setSupportStart(LocalDateFilter supportStart) {
        this.supportStart = supportStart;
    }

    public LocalDateFilter getSupportEnd() {
        return supportEnd;
    }

    public Optional<LocalDateFilter> optionalSupportEnd() {
        return Optional.ofNullable(supportEnd);
    }

    public LocalDateFilter supportEnd() {
        if (supportEnd == null) {
            setSupportEnd(new LocalDateFilter());
        }
        return supportEnd;
    }

    public void setSupportEnd(LocalDateFilter supportEnd) {
        this.supportEnd = supportEnd;
    }

    public ClientStatusFilter getStatus() {
        return status;
    }

    public Optional<ClientStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public ClientStatusFilter status() {
        if (status == null) {
            setStatus(new ClientStatusFilter());
        }
        return status;
    }

    public void setStatus(ClientStatusFilter status) {
        this.status = status;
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
        final ClientCriteria that = (ClientCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(companyName, that.companyName) &&
            Objects.equals(contactEmail, that.contactEmail) &&
            Objects.equals(contactPhone, that.contactPhone) &&
            Objects.equals(warrantyStart, that.warrantyStart) &&
            Objects.equals(warrantyEnd, that.warrantyEnd) &&
            Objects.equals(supportStart, that.supportStart) &&
            Objects.equals(supportEnd, that.supportEnd) &&
            Objects.equals(status, that.status) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            companyName,
            contactEmail,
            contactPhone,
            warrantyStart,
            warrantyEnd,
            supportStart,
            supportEnd,
            status,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClientCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalCompanyName().map(f -> "companyName=" + f + ", ").orElse("") +
            optionalContactEmail().map(f -> "contactEmail=" + f + ", ").orElse("") +
            optionalContactPhone().map(f -> "contactPhone=" + f + ", ").orElse("") +
            optionalWarrantyStart().map(f -> "warrantyStart=" + f + ", ").orElse("") +
            optionalWarrantyEnd().map(f -> "warrantyEnd=" + f + ", ").orElse("") +
            optionalSupportStart().map(f -> "supportStart=" + f + ", ").orElse("") +
            optionalSupportEnd().map(f -> "supportEnd=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
