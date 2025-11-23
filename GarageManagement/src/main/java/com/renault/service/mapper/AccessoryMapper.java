package com.renault.service.mapper;

import com.renault.domain.Accessory;
import com.renault.domain.Vehicle;
import com.renault.service.dto.AccessoryDTO;
import com.renault.service.dto.VehicleDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Accessory} and its DTO {@link AccessoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface AccessoryMapper extends EntityMapper<AccessoryDTO, Accessory> {

    // ENTITY → DTO
    @Mapping(source = "vehicle.id", target = "vehicleId")
    @Mapping(source = "vehicle", target = "vehicle")
    AccessoryDTO toDto(Accessory entity);

    // DTO → ENTITY
    @Mapping(source = "vehicleId", target = "vehicle")
    Accessory toEntity(AccessoryDTO dto);

    // helper (required by MapStruct)
    default Vehicle map(Long id) {
        if (id == null) return null;
        Vehicle v = new Vehicle();
        v.setId(id);
        return v;
    }
}

