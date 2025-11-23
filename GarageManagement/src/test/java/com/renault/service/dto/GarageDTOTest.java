package com.renault.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GarageDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GarageDTO.class);
        GarageDTO garageDTO1 = new GarageDTO();
        garageDTO1.setId(1L);
        GarageDTO garageDTO2 = new GarageDTO();
        assertThat(garageDTO1).isNotEqualTo(garageDTO2);
        garageDTO2.setId(garageDTO1.getId());
        assertThat(garageDTO1).isEqualTo(garageDTO2);
        garageDTO2.setId(2L);
        assertThat(garageDTO1).isNotEqualTo(garageDTO2);
        garageDTO1.setId(null);
        assertThat(garageDTO1).isNotEqualTo(garageDTO2);
    }
}
