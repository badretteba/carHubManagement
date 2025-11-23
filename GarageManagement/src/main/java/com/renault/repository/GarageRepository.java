package com.renault.repository;

import com.renault.domain.Garage;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the Garage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GarageRepository extends JpaRepository<Garage, Long> {
    @Query("""
        SELECT DISTINCT g FROM Garage g
        JOIN g.vehicles v
        LEFT JOIN v.accessories a
        WHERE (:brand IS NULL OR v.brand = :brand)
          AND (:accessoryName IS NULL OR a.name = :accessoryName)
    """)
    List<Garage> searchGarages(@Param("brand") String brand,
                               @Param("accessoryName") String accessoryName);
}
