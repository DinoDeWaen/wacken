package be.wacken.planner.application;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** A server-acknowledged imported-spelling to canonical-band relationship. */
public record ConfirmedBandLink(UUID operationId, String festivalId, String sourceBandName,
                                String uploadedDisplayName, String targetBandName, Instant confirmedAt) {
    public ConfirmedBandLink {
        Objects.requireNonNull(operationId, "operationId must not be null");
        festivalId = required(festivalId, "festivalId must not be blank");
        sourceBandName = required(sourceBandName, "sourceBandName must not be blank");
        uploadedDisplayName = required(uploadedDisplayName, "uploadedDisplayName must not be blank");
        targetBandName = required(targetBandName, "targetBandName must not be blank");
        Objects.requireNonNull(confirmedAt, "confirmedAt must not be null");
    }

    private static String required(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
