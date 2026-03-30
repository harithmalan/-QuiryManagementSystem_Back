package com.geoedge.ims.domain.enumeration;

/**
 * How urgently a ticket needs to be handled.
 * Matches Section 7 (Priority Levels) of the SRS.
 * Drives SLA deadlines — CRITICAL gets the shortest SLA.
 */
public enum TicketPriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL,
}
