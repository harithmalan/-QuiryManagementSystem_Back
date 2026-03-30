package com.geoedge.ims.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ClientTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Client getClientSample1() {
        return new Client().id(1L).companyName("companyName1").contactEmail("contactEmail1").contactPhone("contactPhone1");
    }

    public static Client getClientSample2() {
        return new Client().id(2L).companyName("companyName2").contactEmail("contactEmail2").contactPhone("contactPhone2");
    }

    public static Client getClientRandomSampleGenerator() {
        return new Client()
            .id(longCount.incrementAndGet())
            .companyName(UUID.randomUUID().toString())
            .contactEmail(UUID.randomUUID().toString())
            .contactPhone(UUID.randomUUID().toString());
    }
}
