package com.renault.repository;

import com.renault.domain.Vehicle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class VehicleRepositoryWithBagRelationshipsImpl implements VehicleRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String VEHICLES_PARAMETER = "vehicles";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Vehicle> fetchBagRelationships(Optional<Vehicle> vehicle) {
        return vehicle.map(this::fetchGarages);
    }

    @Override
    public Page<Vehicle> fetchBagRelationships(Page<Vehicle> vehicles) {
        return new PageImpl<>(fetchBagRelationships(vehicles.getContent()), vehicles.getPageable(), vehicles.getTotalElements());
    }

    @Override
    public List<Vehicle> fetchBagRelationships(List<Vehicle> vehicles) {
        return Optional.of(vehicles).map(this::fetchGarages).orElse(Collections.emptyList());
    }

    Vehicle fetchGarages(Vehicle result) {
        return entityManager
            .createQuery("select vehicle from Vehicle vehicle left join fetch vehicle.garages where vehicle.id = :id", Vehicle.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Vehicle> fetchGarages(List<Vehicle> vehicles) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, vehicles.size()).forEach(index -> order.put(vehicles.get(index).getId(), index));
        List<Vehicle> result = entityManager
            .createQuery("select vehicle from Vehicle vehicle left join fetch vehicle.garages where vehicle in :vehicles", Vehicle.class)
            .setParameter(VEHICLES_PARAMETER, vehicles)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
