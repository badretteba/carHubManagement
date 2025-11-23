package com.renault.repository;

import com.renault.domain.OpeningTime;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the OpeningTime entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OpeningTimeRepository extends JpaRepository<OpeningTime, Long> {}
