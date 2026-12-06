package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;

/** A durable local request; attempted data stays immutable across uncertain retry. */
public record PendingOpinionOperation(long sequence,String operationId,String userName,String bandId,String bandName,
        Rating rating,Instant recordedAt,OptionalLong expectedRevision,Optional<String> predecessorId,
        boolean attempted,Status status,OptionalLong appliedRevision) {
    public enum Status { PENDING, ACKNOWLEDGED, CONFLICT, RESOLVED }
    public PendingOpinionOperation {
        operationId=UUID.fromString(Objects.requireNonNull(operationId)).toString();
        if(userName==null||userName.isBlank()||bandId==null||bandId.isBlank()||bandName==null||bandName.isBlank())
            throw new DomainValidationException("An opinion operation requires its member and canonical band.");
        Objects.requireNonNull(rating);Objects.requireNonNull(recordedAt);Objects.requireNonNull(expectedRevision);
        Objects.requireNonNull(predecessorId);Objects.requireNonNull(status);Objects.requireNonNull(appliedRevision);
        if(rating.value()==0)throw new DomainValidationException("Choose an overall band rating1–5.");
        if(expectedRevision.isPresent()&&expectedRevision.getAsLong()< -1)
            throw new DomainValidationException("An expected opinion revision is invalid.");
        if(expectedRevision.isEmpty()&&(predecessorId.isEmpty()||attempted))
            throw new DomainValidationException("An unbound successor cannot be sent.");
        if(appliedRevision.isPresent()&&appliedRevision.getAsLong()<0)
            throw new DomainValidationException("An applied revision is invalid.");
        if(status==Status.ACKNOWLEDGED&&appliedRevision.isEmpty())
            throw new DomainValidationException("An acknowledgement requires its applied revision.");
    }
}
