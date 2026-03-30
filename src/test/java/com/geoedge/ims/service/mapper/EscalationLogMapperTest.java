package com.geoedge.ims.service.mapper;

import static com.geoedge.ims.domain.EscalationLogAsserts.*;
import static com.geoedge.ims.domain.EscalationLogTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EscalationLogMapperTest {

    private EscalationLogMapper escalationLogMapper;

    @BeforeEach
    void setUp() {
        escalationLogMapper = new EscalationLogMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getEscalationLogSample1();
        var actual = escalationLogMapper.toEntity(escalationLogMapper.toDto(expected));
        assertEscalationLogAllPropertiesEquals(expected, actual);
    }
}
