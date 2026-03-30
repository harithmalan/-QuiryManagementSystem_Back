package com.geoedge.ims.domain.enumeration;

/**
 * What type of problem the ticket is about.
 * Matches Section 7 (Categories) of the SRS.
 * Used for filtering, routing, and reporting.
 */
public enum TicketCategory {
    BUG_DEFECT,
    USER_SUPPORT,
    ACCESS_ISSUE,
    PERFORMANCE_ISSUE,
    CONFIGURATION_ISSUE,
    DATA_ISSUE,
    ENHANCEMENT_REQUEST,
    INFRASTRUCTURE_ISSUE,
}
