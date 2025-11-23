package com.renault.service.mapper;

import static com.renault.domain.OpeningTimeAsserts.*;
import static com.renault.domain.OpeningTimeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OpeningTimeMapperTest {

    private OpeningTimeMapper openingTimeMapper;

    @BeforeEach
    void setUp() {
        openingTimeMapper = new OpeningTimeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getOpeningTimeSample1();
        var actual = openingTimeMapper.toEntity(openingTimeMapper.toDto(expected));
        assertOpeningTimeAllPropertiesEquals(expected, actual);
    }
}
