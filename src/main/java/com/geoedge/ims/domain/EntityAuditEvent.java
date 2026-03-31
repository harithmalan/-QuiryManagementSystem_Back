package com.geoedge.ims.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * ENTITY AUDIT EVENT
 * Required by generator-jhipster-entity-audit plugin.
 *
 * Every time a @EnableAudit entity is created, updated, or
 * deleted, the plugin writes one row here — capturing a full
 * JSON snapshot of the entity at that exact point in time.
 *
 * Fields:
 * entityId      → PK of the changed record (stored as Long)
 * entityType    → Simple class name e.g. \"Ticket\", \"Client\"
 * action        → \"CREATE\", \"UPDATE\", or \"DELETE\"
 * entityValue   → Full JSON of the entity at this moment
 * commitVersion → Monotonically increasing version counter
 * per entity (enables diff between versions)
 * modifiedBy    → Keycloak login of who made the change
 * modifiedDate  → Exact UTC timestamp of the change
 *
 * IMPORTANT RULES:
 * 1. Do NOT add @EnableAudit here — auditing the audit table
 * causes infinite recursion and a stack overflow.
 * 2. Do NOT add this entity to dto, service, or search blocks —
 * the plugin manages its own service and repository. Adding
 * a generated one causes a Spring bean conflict at startup.
 * 3. Do NOT hand-edit the Liquibase changelog for this table —
 * it is fully managed by the plugin's own changelog entry.
 * 4. EntityAuditEvent IS included in filter and paginate so
 * the admin audit history screen can page and filter by
 * entityType, action, modifiedBy, or date range.
 */
@Schema(
    description = "ENTITY AUDIT EVENT\nRequired by generator-jhipster-entity-audit plugin.\n\nEvery time a @EnableAudit entity is created, updated, or\ndeleted, the plugin writes one row here — capturing a full\nJSON snapshot of the entity at that exact point in time.\n\nFields:\nentityId      → PK of the changed record (stored as Long)\nentityType    → Simple class name e.g. \"Ticket\", \"Client\"\naction        → \"CREATE\", \"UPDATE\", or \"DELETE\"\nentityValue   → Full JSON of the entity at this moment\ncommitVersion → Monotonically increasing version counter\nper entity (enables diff between versions)\nmodifiedBy    → Keycloak login of who made the change\nmodifiedDate  → Exact UTC timestamp of the change\n\nIMPORTANT RULES:\n1. Do NOT add @EnableAudit here — auditing the audit table\ncauses infinite recursion and a stack overflow.\n2. Do NOT add this entity to dto, service, or search blocks —\nthe plugin manages its own service and repository. Adding\na generated one causes a Spring bean conflict at startup.\n3. Do NOT hand-edit the Liquibase changelog for this table —\nit is fully managed by the plugin's own changelog entry.\n4. EntityAuditEvent IS included in filter and paginate so\nthe admin audit history screen can page and filter by\nentityType, action, modifiedBy, or date range."
)
@Entity
@Table(name = "entity_audit_event")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@org.springframework.data.elasticsearch.annotations.Document(indexName = "entityauditevent")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EntityAuditEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long id;

    @NotNull
    @Column(name = "entity_id", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Long)
    private Long entityId;

    @NotNull
    @Size(max = 255)
    @Column(name = "entity_type", length = 255, nullable = false)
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
    private String entityType;

    @NotNull
    @Size(max = 20)
    @Column(name = "action", length = 20, nullable = false)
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
    private String action;

    @Lob
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.LONGVARCHAR)
    @Column(name = "entity_value")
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
    private String entityValue;

    @Column(name = "commit_version")
    @org.springframework.data.elasticsearch.annotations.Field(type = org.springframework.data.elasticsearch.annotations.FieldType.Integer)
    private Integer commitVersion;

    @Size(max = 100)
    @Column(name = "modified_by", length = 100)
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
    private String modifiedBy;

    @NotNull
    @Column(name = "modified_date", nullable = false)
    @org.springframework.data.elasticsearch.annotations.Field(
        type = org.springframework.data.elasticsearch.annotations.FieldType.Date,
        format = org.springframework.data.elasticsearch.annotations.DateFormat.date_time
    )
    private Instant modifiedDate;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public EntityAuditEvent id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEntityId() {
        return this.entityId;
    }

    public EntityAuditEvent entityId(Long entityId) {
        this.setEntityId(entityId);
        return this;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getEntityType() {
        return this.entityType;
    }

    public EntityAuditEvent entityType(String entityType) {
        this.setEntityType(entityType);
        return this;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getAction() {
        return this.action;
    }

    public EntityAuditEvent action(String action) {
        this.setAction(action);
        return this;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityValue() {
        return this.entityValue;
    }

    public EntityAuditEvent entityValue(String entityValue) {
        this.setEntityValue(entityValue);
        return this;
    }

    public void setEntityValue(String entityValue) {
        this.entityValue = entityValue;
    }

    public Integer getCommitVersion() {
        return this.commitVersion;
    }

    public EntityAuditEvent commitVersion(Integer commitVersion) {
        this.setCommitVersion(commitVersion);
        return this;
    }

    public void setCommitVersion(Integer commitVersion) {
        this.commitVersion = commitVersion;
    }

    public String getModifiedBy() {
        return this.modifiedBy;
    }

    public EntityAuditEvent modifiedBy(String modifiedBy) {
        this.setModifiedBy(modifiedBy);
        return this;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Instant getModifiedDate() {
        return this.modifiedDate;
    }

    public EntityAuditEvent modifiedDate(Instant modifiedDate) {
        this.setModifiedDate(modifiedDate);
        return this;
    }

    public void setModifiedDate(Instant modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EntityAuditEvent)) {
            return false;
        }
        return getId() != null && getId().equals(((EntityAuditEvent) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EntityAuditEvent{" +
            "id=" + getId() +
            ", entityId=" + getEntityId() +
            ", entityType='" + getEntityType() + "'" +
            ", action='" + getAction() + "'" +
            ", entityValue='" + getEntityValue() + "'" +
            ", commitVersion=" + getCommitVersion() +
            ", modifiedBy='" + getModifiedBy() + "'" +
            ", modifiedDate='" + getModifiedDate() + "'" +
            "}";
    }
}
