package com.geoedge.ims.domain.enumeration;

/**
 * Every stage a ticket can be in during its lifecycle.
 * Matches Section 5 (Ticket Workflow) of the SRS exactly.
 */
public enum TicketStatus {
    NEW,
    UNDER_REVIEW,
    ASSIGNED,
    IN_PROGRESS,
    WAITING_FOR_CLIENT,
    ESCALATED,
    RESOLVED,
    CLOSED,
    REOPENED,
}
