package com.renault.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class GarageTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Garage getGarageSample1() {
        return new Garage().id(1L).name("name1").address("address1").telephone("telephone1").email("email1");
    }

    public static Garage getGarageSample2() {
        return new Garage().id(2L).name("name2").address("address2").telephone("telephone2").email("email2");
    }

    public static Garage getGarageRandomSampleGenerator() {
        return new Garage()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .address(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString());
    }
}
