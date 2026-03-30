package com.geoedge.ims.domain;

import static com.geoedge.ims.domain.AttachmentTestSamples.*;
import static com.geoedge.ims.domain.ClientTestSamples.*;
import static com.geoedge.ims.domain.EscalationLogTestSamples.*;
import static com.geoedge.ims.domain.ProjectTestSamples.*;
import static com.geoedge.ims.domain.TicketCommentTestSamples.*;
import static com.geoedge.ims.domain.TicketTestSamples.*;
import static com.geoedge.ims.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TicketTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Ticket.class);
        Ticket ticket1 = getTicketSample1();
        Ticket ticket2 = new Ticket();
        assertThat(ticket1).isNotEqualTo(ticket2);

        ticket2.setId(ticket1.getId());
        assertThat(ticket1).isEqualTo(ticket2);

        ticket2 = getTicketSample2();
        assertThat(ticket1).isNotEqualTo(ticket2);
    }

    @Test
    void commentsTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        TicketComment ticketCommentBack = getTicketCommentRandomSampleGenerator();

        ticket.addComments(ticketCommentBack);
        assertThat(ticket.getCommentses()).containsOnly(ticketCommentBack);
        assertThat(ticketCommentBack.getTicket()).isEqualTo(ticket);

        ticket.removeComments(ticketCommentBack);
        assertThat(ticket.getCommentses()).doesNotContain(ticketCommentBack);
        assertThat(ticketCommentBack.getTicket()).isNull();

        ticket.commentses(new HashSet<>(Set.of(ticketCommentBack)));
        assertThat(ticket.getCommentses()).containsOnly(ticketCommentBack);
        assertThat(ticketCommentBack.getTicket()).isEqualTo(ticket);

        ticket.setCommentses(new HashSet<>());
        assertThat(ticket.getCommentses()).doesNotContain(ticketCommentBack);
        assertThat(ticketCommentBack.getTicket()).isNull();
    }

    @Test
    void attachmentsTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        Attachment attachmentBack = getAttachmentRandomSampleGenerator();

        ticket.addAttachments(attachmentBack);
        assertThat(ticket.getAttachmentses()).containsOnly(attachmentBack);
        assertThat(attachmentBack.getTicket()).isEqualTo(ticket);

        ticket.removeAttachments(attachmentBack);
        assertThat(ticket.getAttachmentses()).doesNotContain(attachmentBack);
        assertThat(attachmentBack.getTicket()).isNull();

        ticket.attachmentses(new HashSet<>(Set.of(attachmentBack)));
        assertThat(ticket.getAttachmentses()).containsOnly(attachmentBack);
        assertThat(attachmentBack.getTicket()).isEqualTo(ticket);

        ticket.setAttachmentses(new HashSet<>());
        assertThat(ticket.getAttachmentses()).doesNotContain(attachmentBack);
        assertThat(attachmentBack.getTicket()).isNull();
    }

    @Test
    void escalationsTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        EscalationLog escalationLogBack = getEscalationLogRandomSampleGenerator();

        ticket.addEscalations(escalationLogBack);
        assertThat(ticket.getEscalationses()).containsOnly(escalationLogBack);
        assertThat(escalationLogBack.getTicket()).isEqualTo(ticket);

        ticket.removeEscalations(escalationLogBack);
        assertThat(ticket.getEscalationses()).doesNotContain(escalationLogBack);
        assertThat(escalationLogBack.getTicket()).isNull();

        ticket.escalationses(new HashSet<>(Set.of(escalationLogBack)));
        assertThat(ticket.getEscalationses()).containsOnly(escalationLogBack);
        assertThat(escalationLogBack.getTicket()).isEqualTo(ticket);

        ticket.setEscalationses(new HashSet<>());
        assertThat(ticket.getEscalationses()).doesNotContain(escalationLogBack);
        assertThat(escalationLogBack.getTicket()).isNull();
    }

    @Test
    void projectTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        Project projectBack = getProjectRandomSampleGenerator();

        ticket.setProject(projectBack);
        assertThat(ticket.getProject()).isEqualTo(projectBack);

        ticket.project(null);
        assertThat(ticket.getProject()).isNull();
    }

    @Test
    void clientTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        Client clientBack = getClientRandomSampleGenerator();

        ticket.setClient(clientBack);
        assertThat(ticket.getClient()).isEqualTo(clientBack);

        ticket.client(null);
        assertThat(ticket.getClient()).isNull();
    }

    @Test
    void createdByTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        ticket.setCreatedBy(userProfileBack);
        assertThat(ticket.getCreatedBy()).isEqualTo(userProfileBack);

        ticket.createdBy(null);
        assertThat(ticket.getCreatedBy()).isNull();
    }

    @Test
    void assignedToTest() {
        Ticket ticket = getTicketRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        ticket.setAssignedTo(userProfileBack);
        assertThat(ticket.getAssignedTo()).isEqualTo(userProfileBack);

        ticket.assignedTo(null);
        assertThat(ticket.getAssignedTo()).isNull();
    }
}
