package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Champs techniques communs à toutes les tables :
 * - id BIGINT auto-incrémenté (plus de limite TINYINT/SMALLINT comme dans l'ancien modèle) ;
 * - dates de création / modification gérées par Hibernate (plus de triggers) ;
 * - version pour le verrouillage optimiste (plusieurs boutiques modifient les mêmes données).
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    // --- accesseurs ---

    public Long getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
