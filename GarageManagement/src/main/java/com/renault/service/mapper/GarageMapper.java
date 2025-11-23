package com.renault.service.mapper;

import com.renault.domain.Garage;
import com.renault.service.dto.GarageDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Garage} and its DTO {@link GarageDTO}.
 */
@Mapper(componentModel = "spring", uses = {OpeningTimeMapper.class, VehicleMapper.class})
public interface GarageMapper extends EntityMapper<GarageDTO, Garage> {

    @Mapping(target = "openingTimes", source = "openingTimes")
    @Mapping(target = "vehicles", source = "vehicles")
    GarageDTO toDto(Garage garage);

    @Mapping(target = "openingTimes", source = "openingTimes")
    @Mapping(target = "vehicles", ignore = true) // optional: avoid overwriting vehicles when mapping DTO -> entity
    Garage toEntity(GarageDTO dto);

}
