package com.geoedge.ims.domain.enumeration;

/**
 * Standard reasons why a ticket gets escalated.
 * Stored in EscalationLog so management can analyse patterns.
 */
public enum EscalationReason {
    UNRESOLVED_WITHIN_SLA,
    REQUIRES_HIGHER_EXPERTISE,
    CLIENT_REQUEST,
    CRITICAL_IMPACT,
    RECURRING_ISSUE,
}
