package com.geoedge.ims.service.mapper;

import static com.geoedge.ims.domain.TicketCommentAsserts.*;
import static com.geoedge.ims.domain.TicketCommentTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketCommentMapperTest {

    private TicketCommentMapper ticketCommentMapper;

    @BeforeEach
    void setUp() {
        ticketCommentMapper = new TicketCommentMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTicketCommentSample1();
        var actual = ticketCommentMapper.toEntity(ticketCommentMapper.toDto(expected));
        assertTicketCommentAllPropertiesEquals(expected, actual);
    }
}
