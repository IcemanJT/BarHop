package com.barhop.backend.bar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BarRepository extends JpaRepository<Bar, Long> {

    /** Bars that have coordinates, used as candidates for the nearby search. */
    @Query("SELECT b FROM Bar b WHERE b.latitude IS NOT NULL AND b.longitude IS NOT NULL")
    List<Bar> findAllWithCoordinates();

    List<Bar> findByOwnerId(Long ownerId);
}
