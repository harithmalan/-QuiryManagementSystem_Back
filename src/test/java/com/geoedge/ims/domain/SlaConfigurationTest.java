package com.geoedge.ims.domain;

import static com.geoedge.ims.domain.SlaConfigurationTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SlaConfigurationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SlaConfiguration.class);
        SlaConfiguration slaConfiguration1 = getSlaConfigurationSample1();
        SlaConfiguration slaConfiguration2 = new SlaConfiguration();
        assertThat(slaConfiguration1).isNotEqualTo(slaConfiguration2);

        slaConfiguration2.setId(slaConfiguration1.getId());
        assertThat(slaConfiguration1).isEqualTo(slaConfiguration2);

        slaConfiguration2 = getSlaConfigurationSample2();
        assertThat(slaConfiguration1).isNotEqualTo(slaConfiguration2);
    }
}
