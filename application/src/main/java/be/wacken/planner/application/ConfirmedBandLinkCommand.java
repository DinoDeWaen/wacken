package be.wacken.planner.application;

import java.util.Objects;
import java.util.UUID;

/** An explicit, festival-scoped request to reuse an existing canonical band. */
public record ConfirmedBandLinkCommand(UUID operationId, String festivalId, String sourceBandName,
                                       String uploadedDisplayName, String targetBandName) {
    public ConfirmedBandLinkCommand {
        Objects.requireNonNull(operationId, "operationId must not be null");
        festivalId = required(festivalId, "festivalId must not be blank");
        sourceBandName = required(sourceBandName, "sourceBandName must not be blank");
        uploadedDisplayName = required(uploadedDisplayName, "uploadedDisplayName must not be blank");
        targetBandName = required(targetBandName, "targetBandName must not be blank");
    }

    private static String required(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
