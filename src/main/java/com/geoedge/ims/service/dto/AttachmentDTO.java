package com.geoedge.ims.service.dto;

import com.geoedge.ims.domain.enumeration.AttachmentSource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.geoedge.ims.domain.Attachment} entity.
 */
@Schema(
    description = "ATTACHMENT\nA file uploaded to either a Ticket or a Comment.\nMatches Section 3.4 (Support file attachments) of the SRS.\n\nfilePath stores the server-side location or cloud storage key\n(e.g. an S3 object key or MinIO path).\nsource distinguishes whether this was attached at the ticket\nlevel or inside a specific comment — drives the UI display.\n\n@EnableAudit: file upload and deletion history is tracked\nso there is always a record of what evidence was submitted\nwith a ticket, even if a file is later removed."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AttachmentDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String fileName;

    @Size(max = 100)
    private String fileType;

    private Long fileSizeKb;

    @NotNull
    @Size(max = 500)
    private String filePath;

    @NotNull
    private AttachmentSource source;

    private TicketCommentDTO comment;

    @NotNull
    private UserProfileDTO uploadedBy;

    @NotNull
    private TicketDTO ticket;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Long getFileSizeKb() {
        return fileSizeKb;
    }

    public void setFileSizeKb(Long fileSizeKb) {
        this.fileSizeKb = fileSizeKb;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public AttachmentSource getSource() {
        return source;
    }

    public void setSource(AttachmentSource source) {
        this.source = source;
    }

    public TicketCommentDTO getComment() {
        return comment;
    }

    public void setComment(TicketCommentDTO comment) {
        this.comment = comment;
    }

    public UserProfileDTO getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(UserProfileDTO uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public TicketDTO getTicket() {
        return ticket;
    }

    public void setTicket(TicketDTO ticket) {
        this.ticket = ticket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AttachmentDTO)) {
            return false;
        }

        AttachmentDTO attachmentDTO = (AttachmentDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, attachmentDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AttachmentDTO{" +
            "id=" + getId() +
            ", fileName='" + getFileName() + "'" +
            ", fileType='" + getFileType() + "'" +
            ", fileSizeKb=" + getFileSizeKb() +
            ", filePath='" + getFilePath() + "'" +
            ", source='" + getSource() + "'" +
            ", comment=" + getComment() +
            ", uploadedBy=" + getUploadedBy() +
            ", ticket=" + getTicket() +
            "}";
    }
}
