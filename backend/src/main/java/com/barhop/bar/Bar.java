package com.barhop.bar;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * STUB — Person 2 (bars module) owns this entity.
 *
 * Person 2: add fields here and expand via a new Flyway migration:
 *   - description, address, latitude, longitude, openingHours
 *   - replace ownerId (Long) with @ManyToOne User owner if needed
 *
 * Do NOT rename the table or remove existing columns.
 */
@Entity
@Table(name = "bars")
@Getter
@Setter
@NoArgsConstructor
public class Bar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    /**
     * Plain Long instead of @ManyToOne to avoid coupling with the User entity stub.
     * Person 2: replace with @ManyToOne User owner when implementing the full module.
     */
    @Column(name = "owner_id")
    private Long ownerId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
