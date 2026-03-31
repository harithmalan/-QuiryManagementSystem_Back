package com.geoedge.ims.domain;

import com.geoedge.ims.domain.enumeration.TicketPriority;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * SLA CONFIGURATION
 * Defines response and resolution hours per priority level.
 * Not in the SRS explicitly but required to calculate the
 * slaDeadline field on every new Ticket correctly.
 *
 * Stored in the database (not hardcoded in application.yml)
 * so an Administrator can change SLA targets without a
 * code deployment or restart.
 *
 * Example values:
 * CRITICAL → responseHours: 1,  resolutionHours: 4
 * HIGH     → responseHours: 4,  resolutionHours: 8
 * MEDIUM   → responseHours: 8,  resolutionHours: 24
 * LOW      → responseHours: 24, resolutionHours: 72
 *
 * @EnableAudit: SLA changes must be tracked — a reduction in
 * resolution hours is a contractual change and requires a
 * full audit trail showing who changed it and when.
 */
@Entity
@Table(name = "sla_configuration")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "slaconfiguration")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SlaConfiguration extends AbstractAuditingEntity<Long> implements Serializable {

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
    @Column(name = "priority", nullable = false, unique = true)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Keyword)
    private TicketPriority priority;

    @NotNull
    @Min(value = 1)
    @Column(name = "response_hours", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer responseHours;

    @NotNull
    @Min(value = 1)
    @Column(name = "resolution_hours", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer resolutionHours;

    @NotNull
    @Column(name = "is_active", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Boolean)
    private Boolean isActive;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SlaConfiguration id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TicketPriority getPriority() {
        return this.priority;
    }

    public SlaConfiguration priority(TicketPriority priority) {
        this.setPriority(priority);
        return this;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public Integer getResponseHours() {
        return this.responseHours;
    }

    public SlaConfiguration responseHours(Integer responseHours) {
        this.setResponseHours(responseHours);
        return this;
    }

    public void setResponseHours(Integer responseHours) {
        this.responseHours = responseHours;
    }

    public Integer getResolutionHours() {
        return this.resolutionHours;
    }

    public SlaConfiguration resolutionHours(Integer resolutionHours) {
        this.setResolutionHours(resolutionHours);
        return this;
    }

    public void setResolutionHours(Integer resolutionHours) {
        this.resolutionHours = resolutionHours;
    }

    public Boolean getIsActive() {
        return this.isActive;
    }

    public SlaConfiguration isActive(Boolean isActive) {
        this.setIsActive(isActive);
        return this;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SlaConfiguration)) {
            return false;
        }
        return getId() != null && getId().equals(((SlaConfiguration) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SlaConfiguration{" +
            "id=" + getId() +
            ", priority='" + getPriority() + "'" +
            ", responseHours=" + getResponseHours() +
            ", resolutionHours=" + getResolutionHours() +
            ", isActive='" + getIsActive() + "'" +
            "}";
    }
}
