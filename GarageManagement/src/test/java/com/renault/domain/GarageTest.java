package com.renault.domain;

import static com.renault.domain.GarageTestSamples.*;
import static com.renault.domain.OpeningTimeTestSamples.*;
import static com.renault.domain.VehicleTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GarageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Garage.class);
        Garage garage1 = getGarageSample1();
        Garage garage2 = new Garage();
        assertThat(garage1).isNotEqualTo(garage2);

        garage2.setId(garage1.getId());
        assertThat(garage1).isEqualTo(garage2);

        garage2 = getGarageSample2();
        assertThat(garage1).isNotEqualTo(garage2);
    }

    @Test
    void openingTimeTest() {
        Garage garage = getGarageRandomSampleGenerator();
        OpeningTime openingTimeBack = getOpeningTimeRandomSampleGenerator();

        garage.addOpeningTime(openingTimeBack);
        assertThat(garage.getOpeningTimes()).containsOnly(openingTimeBack);
        assertThat(openingTimeBack.getGarage()).isEqualTo(garage);

        garage.removeOpeningTime(openingTimeBack);
        assertThat(garage.getOpeningTimes()).doesNotContain(openingTimeBack);
        assertThat(openingTimeBack.getGarage()).isNull();

        garage.openingTimes(new HashSet<>(Set.of(openingTimeBack)));
        assertThat(garage.getOpeningTimes()).containsOnly(openingTimeBack);
        assertThat(openingTimeBack.getGarage()).isEqualTo(garage);

        garage.setOpeningTimes(new HashSet<>());
        assertThat(garage.getOpeningTimes()).doesNotContain(openingTimeBack);
        assertThat(openingTimeBack.getGarage()).isNull();
    }

    @Test
    void vehiclesTest() {
        Garage garage = getGarageRandomSampleGenerator();
        Vehicle vehicleBack = getVehicleRandomSampleGenerator();

        garage.addVehicles(vehicleBack);
        assertThat(garage.getVehicles()).containsOnly(vehicleBack);
        assertThat(vehicleBack.getGarage()).isEqualTo(garage);

        garage.removeVehicles(vehicleBack);
        assertThat(garage.getVehicles()).doesNotContain(vehicleBack);
        assertThat(vehicleBack.getGarage()).isNull();

        garage.vehicles(new HashSet<>(Set.of(vehicleBack)));
        assertThat(garage.getVehicles()).containsOnly(vehicleBack);
        assertThat(vehicleBack.getGarage()).isEqualTo(garage);

        garage.setVehicles(new HashSet<>());
        assertThat(garage.getVehicles()).doesNotContain(vehicleBack);
        assertThat(vehicleBack.getGarage()).isNull();
    }
}
