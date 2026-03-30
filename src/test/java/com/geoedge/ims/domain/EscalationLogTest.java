package com.geoedge.ims.domain;

import static com.geoedge.ims.domain.EscalationLogTestSamples.*;
import static com.geoedge.ims.domain.TicketTestSamples.*;
import static com.geoedge.ims.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EscalationLogTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(EscalationLog.class);
        EscalationLog escalationLog1 = getEscalationLogSample1();
        EscalationLog escalationLog2 = new EscalationLog();
        assertThat(escalationLog1).isNotEqualTo(escalationLog2);

        escalationLog2.setId(escalationLog1.getId());
        assertThat(escalationLog1).isEqualTo(escalationLog2);

        escalationLog2 = getEscalationLogSample2();
        assertThat(escalationLog1).isNotEqualTo(escalationLog2);
    }

    @Test
    void escalatedByTest() {
        EscalationLog escalationLog = getEscalationLogRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        escalationLog.setEscalatedBy(userProfileBack);
        assertThat(escalationLog.getEscalatedBy()).isEqualTo(userProfileBack);

        escalationLog.escalatedBy(null);
        assertThat(escalationLog.getEscalatedBy()).isNull();
    }

    @Test
    void assignedToTest() {
        EscalationLog escalationLog = getEscalationLogRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        escalationLog.setAssignedTo(userProfileBack);
        assertThat(escalationLog.getAssignedTo()).isEqualTo(userProfileBack);

        escalationLog.assignedTo(null);
        assertThat(escalationLog.getAssignedTo()).isNull();
    }

    @Test
    void ticketTest() {
        EscalationLog escalationLog = getEscalationLogRandomSampleGenerator();
        Ticket ticketBack = getTicketRandomSampleGenerator();

        escalationLog.setTicket(ticketBack);
        assertThat(escalationLog.getTicket()).isEqualTo(ticketBack);

        escalationLog.ticket(null);
        assertThat(escalationLog.getTicket()).isNull();
    }
}
