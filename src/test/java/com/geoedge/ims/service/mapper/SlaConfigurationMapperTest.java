package com.geoedge.ims.service.mapper;

import static com.geoedge.ims.domain.SlaConfigurationAsserts.*;
import static com.geoedge.ims.domain.SlaConfigurationTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SlaConfigurationMapperTest {

    private SlaConfigurationMapper slaConfigurationMapper;

    @BeforeEach
    void setUp() {
        slaConfigurationMapper = new SlaConfigurationMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSlaConfigurationSample1();
        var actual = slaConfigurationMapper.toEntity(slaConfigurationMapper.toDto(expected));
        assertSlaConfigurationAllPropertiesEquals(expected, actual);
    }
}
