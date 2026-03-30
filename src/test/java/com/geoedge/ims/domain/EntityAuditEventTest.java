package com.geoedge.ims.domain;

import static com.geoedge.ims.domain.EntityAuditEventTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.geoedge.ims.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EntityAuditEventTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(EntityAuditEvent.class);
        EntityAuditEvent entityAuditEvent1 = getEntityAuditEventSample1();
        EntityAuditEvent entityAuditEvent2 = new EntityAuditEvent();
        assertThat(entityAuditEvent1).isNotEqualTo(entityAuditEvent2);

        entityAuditEvent2.setId(entityAuditEvent1.getId());
        assertThat(entityAuditEvent1).isEqualTo(entityAuditEvent2);

        entityAuditEvent2 = getEntityAuditEventSample2();
        assertThat(entityAuditEvent1).isNotEqualTo(entityAuditEvent2);
    }
}
