package com.university.oodbms.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;

/**
 * OODBMS concept: OBJECT IDENTITY (OID).
 * Every persistent object owns a globally unique OID that is generated when the object is created
 * (even before it is stored) and never depends on attribute values. Two objects with identical
 * state are still two different objects.
 * Also carries a version number used for optimistic concurrency control.
 */
@MappedSuperclass
public abstract class BaseObject {

    @Id
    @Column(name = "oid", length = 36, nullable = false, updatable = false)
    private String oid = UUID.randomUUID().toString();

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public String getOid() {
        return oid;
    }

    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** Equality is based on identity (OID), never on attribute values. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BaseObject)) {
            return false;
        }
        return getOid().equals(((BaseObject) o).getOid());
    }

    @Override
    public int hashCode() {
        return getOid().hashCode();
    }
}
