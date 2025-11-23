package com.renault.domain;

import static com.renault.domain.GarageTestSamples.*;
import static com.renault.domain.OpeningTimeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OpeningTimeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(OpeningTime.class);
        OpeningTime openingTime1 = getOpeningTimeSample1();
        OpeningTime openingTime2 = new OpeningTime();
        assertThat(openingTime1).isNotEqualTo(openingTime2);

        openingTime2.setId(openingTime1.getId());
        assertThat(openingTime1).isEqualTo(openingTime2);

        openingTime2 = getOpeningTimeSample2();
        assertThat(openingTime1).isNotEqualTo(openingTime2);
    }

    @Test
    void garageTest() {
        OpeningTime openingTime = getOpeningTimeRandomSampleGenerator();
        Garage garageBack = getGarageRandomSampleGenerator();

        openingTime.setGarage(garageBack);
        assertThat(openingTime.getGarage()).isEqualTo(garageBack);

        openingTime.garage(null);
        assertThat(openingTime.getGarage()).isNull();
    }
}
