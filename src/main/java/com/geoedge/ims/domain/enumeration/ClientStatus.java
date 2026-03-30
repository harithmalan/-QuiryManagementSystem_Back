package com.geoedge.ims.domain.enumeration;

/**
 * Whether a client account is currently active or deactivated.
 * Inactive clients cannot raise new tickets.
 */
public enum ClientStatus {
    ACTIVE,
    INACTIVE,
}
