package com.renault.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OpeningTimeDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(OpeningTimeDTO.class);
        OpeningTimeDTO openingTimeDTO1 = new OpeningTimeDTO();
        openingTimeDTO1.setId(1L);
        OpeningTimeDTO openingTimeDTO2 = new OpeningTimeDTO();
        assertThat(openingTimeDTO1).isNotEqualTo(openingTimeDTO2);
        openingTimeDTO2.setId(openingTimeDTO1.getId());
        assertThat(openingTimeDTO1).isEqualTo(openingTimeDTO2);
        openingTimeDTO2.setId(2L);
        assertThat(openingTimeDTO1).isNotEqualTo(openingTimeDTO2);
        openingTimeDTO1.setId(null);
        assertThat(openingTimeDTO1).isNotEqualTo(openingTimeDTO2);
    }
}
