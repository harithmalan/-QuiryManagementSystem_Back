package com.geoedge.ims.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class EscalationLogTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static EscalationLog getEscalationLogSample1() {
        return new EscalationLog().id(1L);
    }

    public static EscalationLog getEscalationLogSample2() {
        return new EscalationLog().id(2L);
    }

    public static EscalationLog getEscalationLogRandomSampleGenerator() {
        return new EscalationLog().id(longCount.incrementAndGet());
    }
}
