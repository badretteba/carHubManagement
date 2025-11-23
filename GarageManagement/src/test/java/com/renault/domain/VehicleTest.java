package com.renault.domain;

import static com.renault.domain.AccessoryTestSamples.*;
import static com.renault.domain.GarageTestSamples.*;
import static com.renault.domain.VehicleTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class VehicleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Vehicle.class);
        Vehicle vehicle1 = getVehicleSample1();
        Vehicle vehicle2 = new Vehicle();
        assertThat(vehicle1).isNotEqualTo(vehicle2);

        vehicle2.setId(vehicle1.getId());
        assertThat(vehicle1).isEqualTo(vehicle2);

        vehicle2 = getVehicleSample2();
        assertThat(vehicle1).isNotEqualTo(vehicle2);
    }

    @Test
    void accessoryTest() {
        Vehicle vehicle = getVehicleRandomSampleGenerator();
        Accessory accessoryBack = getAccessoryRandomSampleGenerator();

        vehicle.addAccessory(accessoryBack);
        assertThat(vehicle.getAccessories()).containsOnly(accessoryBack);
        assertThat(accessoryBack.getVehicle()).isEqualTo(vehicle);

        vehicle.removeAccessory(accessoryBack);
        assertThat(vehicle.getAccessories()).doesNotContain(accessoryBack);
        assertThat(accessoryBack.getVehicle()).isNull();

        vehicle.accessories(new HashSet<>(Set.of(accessoryBack)));
        assertThat(vehicle.getAccessories()).containsOnly(accessoryBack);
        assertThat(accessoryBack.getVehicle()).isEqualTo(vehicle);

        vehicle.setAccessories(new HashSet<>());
        assertThat(vehicle.getAccessories()).doesNotContain(accessoryBack);
        assertThat(accessoryBack.getVehicle()).isNull();
    }

    @Test
    void garageTest() {
        Vehicle vehicle = getVehicleRandomSampleGenerator();
        Garage garageBack = getGarageRandomSampleGenerator();

        vehicle.setGarage(garageBack);
        assertThat(vehicle.getGarage()).isEqualTo(garageBack);

        vehicle.garage(null);
        assertThat(vehicle.getGarage()).isNull();
    }
}
