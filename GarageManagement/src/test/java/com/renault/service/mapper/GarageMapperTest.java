package com.renault.service.mapper;

import static com.renault.domain.GarageAsserts.*;
import static com.renault.domain.GarageTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GarageMapperTest {

    private GarageMapper garageMapper;

    @BeforeEach
    void setUp() {
        garageMapper = new GarageMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGarageSample1();
        var actual = garageMapper.toEntity(garageMapper.toDto(expected));
        assertGarageAllPropertiesEquals(expected, actual);
    }
}
