package com.geoedge.ims.service.dto;

import com.geoedge.ims.domain.enumeration.TicketPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.SlaConfiguration} entity.
 */
@Schema(
    description = "SLA CONFIGURATION\nDefines response and resolution hours per priority level.\nNot in the SRS explicitly but required to calculate the\nslaDeadline field on every new Ticket correctly.\n\nStored in the database (not hardcoded in application.yml)\nso an Administrator can change SLA targets without a\ncode deployment or restart.\n\nExample values:\nCRITICAL → responseHours: 1,  resolutionHours: 4\nHIGH     → responseHours: 4,  resolutionHours: 8\nMEDIUM   → responseHours: 8,  resolutionHours: 24\nLOW      → responseHours: 24, resolutionHours: 72\n\n@EnableAudit: SLA changes must be tracked — a reduction in\nresolution hours is a contractual change and requires a\nfull audit trail showing who changed it and when."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SlaConfigurationDTO implements Serializable {

    private Long id;

    @NotNull
    private TicketPriority priority;

    @NotNull
    @Min(value = 1)
    private Integer responseHours;

    @NotNull
    @Min(value = 1)
    private Integer resolutionHours;

    @NotNull
    private Boolean isActive;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public Integer getResponseHours() {
        return responseHours;
    }

    public void setResponseHours(Integer responseHours) {
        this.responseHours = responseHours;
    }

    public Integer getResolutionHours() {
        return resolutionHours;
    }

    public void setResolutionHours(Integer resolutionHours) {
        this.resolutionHours = resolutionHours;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SlaConfigurationDTO)) {
            return false;
        }

        SlaConfigurationDTO slaConfigurationDTO = (SlaConfigurationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, slaConfigurationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SlaConfigurationDTO{" +
            "id=" + getId() +
            ", priority='" + getPriority() + "'" +
            ", responseHours=" + getResponseHours() +
            ", resolutionHours=" + getResolutionHours() +
            ", isActive='" + getIsActive() + "'" +
            "}";
    }
}
