package com.renault.service.mapper;

import com.renault.domain.Garage;
import com.renault.domain.Vehicle;
import com.renault.service.dto.GarageDTO;
import com.renault.service.dto.VehicleDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Vehicle} and its DTO {@link VehicleDTO}.
 */
@Mapper(componentModel = "spring")
public interface VehicleMapper extends EntityMapper<VehicleDTO, Vehicle> {

    // ENTITY → DTO
    @Mapping(source = "garage.id", target = "garageId")
    VehicleDTO toDto(Vehicle entity);

    // DTO → ENTITY
    @Mapping(source = "garageId", target = "garage")
    Vehicle toEntity(VehicleDTO dto);

    // helper to convert id → garage
    default Garage map(Long id) {
        if (id == null) return null;
        Garage g = new Garage();
        g.setId(id);
        return g;
    }
}


