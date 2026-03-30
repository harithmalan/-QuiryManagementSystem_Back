package com.geoedge.ims.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SlaConfigurationDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SlaConfigurationDTO.class);
        SlaConfigurationDTO slaConfigurationDTO1 = new SlaConfigurationDTO();
        slaConfigurationDTO1.setId(1L);
        SlaConfigurationDTO slaConfigurationDTO2 = new SlaConfigurationDTO();
        assertThat(slaConfigurationDTO1).isNotEqualTo(slaConfigurationDTO2);
        slaConfigurationDTO2.setId(slaConfigurationDTO1.getId());
        assertThat(slaConfigurationDTO1).isEqualTo(slaConfigurationDTO2);
        slaConfigurationDTO2.setId(2L);
        assertThat(slaConfigurationDTO1).isNotEqualTo(slaConfigurationDTO2);
        slaConfigurationDTO1.setId(null);
        assertThat(slaConfigurationDTO1).isNotEqualTo(slaConfigurationDTO2);
    }
}
