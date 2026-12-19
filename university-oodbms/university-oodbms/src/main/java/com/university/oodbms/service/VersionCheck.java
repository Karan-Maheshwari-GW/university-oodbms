package com.university.oodbms.service;

import com.university.oodbms.domain.BaseObject;
import com.university.oodbms.exception.ConflictException;

/** Optimistic concurrency control: reject updates made against a stale copy of an object. */
final class VersionCheck {
    private VersionCheck() {
    }

    static void verify(BaseObject entity, Long requestedVersion) {
        if (requestedVersion != null && !requestedVersion.equals(entity.getVersion())) {
            throw new ConflictException("Stale version " + requestedVersion + " for OID " + entity.getOid()
                    + " (current version is " + entity.getVersion() + "). Reload the object and retry.");
        }
    }
}
