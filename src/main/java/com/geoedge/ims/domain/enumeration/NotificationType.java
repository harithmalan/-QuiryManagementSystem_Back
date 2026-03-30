package com.geoedge.ims.domain.enumeration;

/**
 * Every event that can trigger a notification to a user.
 * Matches Section 10 (Notifications and Alerts) of the SRS.
 */
public enum NotificationType {
    TICKET_CREATED,
    TICKET_ASSIGNED,
    TICKET_UPDATED,
    TICKET_ESCALATED,
    SLA_BREACH,
    TICKET_RESOLVED,
    TICKET_CLOSED,
    TICKET_REOPENED,
}
