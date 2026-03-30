package com.geoedge.ims.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SlaConfigurationTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static SlaConfiguration getSlaConfigurationSample1() {
        return new SlaConfiguration().id(1L).responseHours(1).resolutionHours(1);
    }

    public static SlaConfiguration getSlaConfigurationSample2() {
        return new SlaConfiguration().id(2L).responseHours(2).resolutionHours(2);
    }

    public static SlaConfiguration getSlaConfigurationRandomSampleGenerator() {
        return new SlaConfiguration()
            .id(longCount.incrementAndGet())
            .responseHours(intCount.incrementAndGet())
            .resolutionHours(intCount.incrementAndGet());
    }
}
