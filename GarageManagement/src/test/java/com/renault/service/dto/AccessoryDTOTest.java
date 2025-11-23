package com.renault.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.renault.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AccessoryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AccessoryDTO.class);
        AccessoryDTO accessoryDTO1 = new AccessoryDTO();
        accessoryDTO1.setId(1L);
        AccessoryDTO accessoryDTO2 = new AccessoryDTO();
        assertThat(accessoryDTO1).isNotEqualTo(accessoryDTO2);
        accessoryDTO2.setId(accessoryDTO1.getId());
        assertThat(accessoryDTO1).isEqualTo(accessoryDTO2);
        accessoryDTO2.setId(2L);
        assertThat(accessoryDTO1).isNotEqualTo(accessoryDTO2);
        accessoryDTO1.setId(null);
        assertThat(accessoryDTO1).isNotEqualTo(accessoryDTO2);
    }
}
