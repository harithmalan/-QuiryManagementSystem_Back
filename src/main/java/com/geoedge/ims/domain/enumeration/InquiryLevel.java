package com.geoedge.ims.domain.enumeration;

/**
 * Which support tier handles this ticket.
 * Matches Section 4 (Inquiry Levels) of the SRS.
 * LEVEL_1 = Support Officers, LEVEL_2 = Technical, LEVEL_3 = Developers.
 */
public enum InquiryLevel {
    LEVEL_1,
    LEVEL_2,
    LEVEL_3,
}
