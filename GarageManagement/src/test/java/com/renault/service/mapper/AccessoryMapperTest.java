package com.renault.service.mapper;

import static com.renault.domain.AccessoryAsserts.*;
import static com.renault.domain.AccessoryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccessoryMapperTest {

    private AccessoryMapper accessoryMapper;

    @BeforeEach
    void setUp() {
        accessoryMapper = new AccessoryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAccessorySample1();
        var actual = accessoryMapper.toEntity(accessoryMapper.toDto(expected));
        assertAccessoryAllPropertiesEquals(expected, actual);
    }
}
