package com.renault.repository;

import com.renault.domain.Accessory;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Spring Data JPA repository for the Accessory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AccessoryRepository extends JpaRepository<Accessory, Long> {
    Page<Accessory> findByVehicleId(Long vehicleId, Pageable pageable);
}
