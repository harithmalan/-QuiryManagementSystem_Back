package com.geoedge.ims.service.dto;

import com.geoedge.ims.domain.enumeration.ClientStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.Client} entity.
 */
@Schema(
    description = "CLIENT\nRepresents a GeoEDGE customer company.\nMatches Section 3.1 (Client Management) of the SRS.\n\nOne Client → many Projects.\nOne Client → many Tickets.\nOne Client → many UserProfiles (external users).\n\n@EnableAudit: tracks all create/update/delete changes\nto client records so management can see when a client\nwas added, warranty dates changed, or status deactivated."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClientDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(min = 2, max = 100)
    private String companyName;

    @NotNull
    @Size(max = 100)
    private String contactEmail;

    @Size(max = 20)
    private String contactPhone;

    @Lob
    private String address;

    @NotNull
    private LocalDate warrantyStart;

    @NotNull
    private LocalDate warrantyEnd;

    private LocalDate supportStart;

    private LocalDate supportEnd;

    @NotNull
    private ClientStatus status;

    @Lob
    private String notes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getWarrantyStart() {
        return warrantyStart;
    }

    public void setWarrantyStart(LocalDate warrantyStart) {
        this.warrantyStart = warrantyStart;
    }

    public LocalDate getWarrantyEnd() {
        return warrantyEnd;
    }

    public void setWarrantyEnd(LocalDate warrantyEnd) {
        this.warrantyEnd = warrantyEnd;
    }

    public LocalDate getSupportStart() {
        return supportStart;
    }

    public void setSupportStart(LocalDate supportStart) {
        this.supportStart = supportStart;
    }

    public LocalDate getSupportEnd() {
        return supportEnd;
    }

    public void setSupportEnd(LocalDate supportEnd) {
        this.supportEnd = supportEnd;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public void setStatus(ClientStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClientDTO)) {
            return false;
        }

        ClientDTO clientDTO = (ClientDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, clientDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClientDTO{" +
            "id=" + getId() +
            ", companyName='" + getCompanyName() + "'" +
            ", contactEmail='" + getContactEmail() + "'" +
            ", contactPhone='" + getContactPhone() + "'" +
            ", address='" + getAddress() + "'" +
            ", warrantyStart='" + getWarrantyStart() + "'" +
            ", warrantyEnd='" + getWarrantyEnd() + "'" +
            ", supportStart='" + getSupportStart() + "'" +
            ", supportEnd='" + getSupportEnd() + "'" +
            ", status='" + getStatus() + "'" +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
