package com.renault.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class OpeningTimeTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static OpeningTime getOpeningTimeSample1() {
        return new OpeningTime().id(1L).dayOfWeek("dayOfWeek1");
    }

    public static OpeningTime getOpeningTimeSample2() {
        return new OpeningTime().id(2L).dayOfWeek("dayOfWeek2");
    }

    public static OpeningTime getOpeningTimeRandomSampleGenerator() {
        return new OpeningTime().id(longCount.incrementAndGet()).dayOfWeek(UUID.randomUUID().toString());
    }
}
