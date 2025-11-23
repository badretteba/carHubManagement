package com.renault.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AccessoryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Accessory getAccessorySample1() {
        return new Accessory().id(1L).name("name1").description("description1");
    }

    public static Accessory getAccessorySample2() {
        return new Accessory().id(2L).name("name2").description("description2");
    }

    public static Accessory getAccessoryRandomSampleGenerator() {
        return new Accessory().id(longCount.incrementAndGet()).name(UUID.randomUUID().toString()).description(UUID.randomUUID().toString());
    }
}
