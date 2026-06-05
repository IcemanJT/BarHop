package com.barhop.bar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BarRepository extends JpaRepository<Bar, Long> {
    // Person 2: add methods as needed, e.g.:
    // List<Bar> findByOwnerId(Long ownerId);
    // List<Bar> findByLatitudeBetweenAndLongitudeBetween(...);
}
