package com.geoedge.ims.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EscalationLogDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(EscalationLogDTO.class);
        EscalationLogDTO escalationLogDTO1 = new EscalationLogDTO();
        escalationLogDTO1.setId(1L);
        EscalationLogDTO escalationLogDTO2 = new EscalationLogDTO();
        assertThat(escalationLogDTO1).isNotEqualTo(escalationLogDTO2);
        escalationLogDTO2.setId(escalationLogDTO1.getId());
        assertThat(escalationLogDTO1).isEqualTo(escalationLogDTO2);
        escalationLogDTO2.setId(2L);
        assertThat(escalationLogDTO1).isNotEqualTo(escalationLogDTO2);
        escalationLogDTO1.setId(null);
        assertThat(escalationLogDTO1).isNotEqualTo(escalationLogDTO2);
    }
}
