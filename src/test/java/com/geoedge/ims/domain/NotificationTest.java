package com.geoedge.ims.domain;

import static com.geoedge.ims.domain.NotificationTestSamples.*;
import static com.geoedge.ims.domain.TicketTestSamples.*;
import static com.geoedge.ims.domain.UserProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Notification.class);
        Notification notification1 = getNotificationSample1();
        Notification notification2 = new Notification();
        assertThat(notification1).isNotEqualTo(notification2);

        notification2.setId(notification1.getId());
        assertThat(notification1).isEqualTo(notification2);

        notification2 = getNotificationSample2();
        assertThat(notification1).isNotEqualTo(notification2);
    }

    @Test
    void recipientTest() {
        Notification notification = getNotificationRandomSampleGenerator();
        UserProfile userProfileBack = getUserProfileRandomSampleGenerator();

        notification.setRecipient(userProfileBack);
        assertThat(notification.getRecipient()).isEqualTo(userProfileBack);

        notification.recipient(null);
        assertThat(notification.getRecipient()).isNull();
    }

    @Test
    void ticketTest() {
        Notification notification = getNotificationRandomSampleGenerator();
        Ticket ticketBack = getTicketRandomSampleGenerator();

        notification.setTicket(ticketBack);
        assertThat(notification.getTicket()).isEqualTo(ticketBack);

        notification.ticket(null);
        assertThat(notification.getTicket()).isNull();
    }
}
