package com.renault.domain;

import static com.renault.domain.AccessoryTestSamples.*;
import static com.renault.domain.VehicleTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AccessoryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Accessory.class);
        Accessory accessory1 = getAccessorySample1();
        Accessory accessory2 = new Accessory();
        assertThat(accessory1).isNotEqualTo(accessory2);

        accessory2.setId(accessory1.getId());
        assertThat(accessory1).isEqualTo(accessory2);

        accessory2 = getAccessorySample2();
        assertThat(accessory1).isNotEqualTo(accessory2);
    }

    @Test
    void vehicleTest() {
        Accessory accessory = getAccessoryRandomSampleGenerator();
        Vehicle vehicleBack = getVehicleRandomSampleGenerator();

        accessory.setVehicle(vehicleBack);
        assertThat(accessory.getVehicle()).isEqualTo(vehicleBack);

        accessory.vehicle(null);
        assertThat(accessory.getVehicle()).isNull();
    }
}
