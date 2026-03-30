package com.geoedge.ims.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class EntityAuditEventTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static EntityAuditEvent getEntityAuditEventSample1() {
        return new EntityAuditEvent()
            .id(1L)
            .entityId(1L)
            .entityType("entityType1")
            .action("action1")
            .commitVersion(1)
            .modifiedBy("modifiedBy1");
    }

    public static EntityAuditEvent getEntityAuditEventSample2() {
        return new EntityAuditEvent()
            .id(2L)
            .entityId(2L)
            .entityType("entityType2")
            .action("action2")
            .commitVersion(2)
            .modifiedBy("modifiedBy2");
    }

    public static EntityAuditEvent getEntityAuditEventRandomSampleGenerator() {
        return new EntityAuditEvent()
            .id(longCount.incrementAndGet())
            .entityId(longCount.incrementAndGet())
            .entityType(UUID.randomUUID().toString())
            .action(UUID.randomUUID().toString())
            .commitVersion(intCount.incrementAndGet())
            .modifiedBy(UUID.randomUUID().toString());
    }
}
