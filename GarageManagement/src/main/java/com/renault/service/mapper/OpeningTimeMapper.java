package com.renault.service.mapper;

import com.renault.domain.Garage;
import com.renault.domain.OpeningTime;
import com.renault.service.dto.GarageDTO;
import com.renault.service.dto.OpeningTimeDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link OpeningTime} and its DTO {@link OpeningTimeDTO}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface OpeningTimeMapper extends EntityMapper<OpeningTimeDTO, OpeningTime> {

    @Mapping(source = "garage.id", target = "garageId")
    OpeningTimeDTO toDto(OpeningTime entity);

    @Mapping(source = "garageId", target = "garage")
    OpeningTime toEntity(OpeningTimeDTO dto);

    default Garage garageFromId(Long id) {
        if (id == null) {
            return null;
        }
        Garage garage = new Garage();
        garage.setId(id);
        return garage;
    }
}

