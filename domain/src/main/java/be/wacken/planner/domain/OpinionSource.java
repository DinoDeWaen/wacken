package be.wacken.planner.domain;

import java.time.Instant;
import java.util.*;

/** Typed provenance: a direct opinion never pretends to come from a festival. */
public record OpinionSource(Kind kind, Optional<String> festivalId, Optional<String> festivalName,
                            Optional<String> eventId, OptionalLong assessmentRevision,
                            Optional<String> operationId, Optional<Instant> recordedAt) {
    public enum Kind { LEGACY, DIRECT, ARCHIVE }
    public OpinionSource {
        Objects.requireNonNull(kind);Objects.requireNonNull(festivalId);Objects.requireNonNull(festivalName);
        Objects.requireNonNull(eventId);Objects.requireNonNull(assessmentRevision);
        Objects.requireNonNull(operationId);Objects.requireNonNull(recordedAt);
        if(kind==Kind.DIRECT){
            if(festivalId.isPresent()||festivalName.isPresent()||eventId.isPresent()||assessmentRevision.isPresent()
                    ||operationId.isEmpty()||recordedAt.isEmpty())
                throw new DomainValidationException("A direct opinion requires its operation and date, without a festival source.");
            operationId=Optional.of(UUID.fromString(operationId.orElseThrow()).toString());
        }else if(festivalId.isEmpty()||festivalId.orElseThrow().isBlank()||eventId.isEmpty()||eventId.orElseThrow().isBlank()){
            throw new DomainValidationException("A derived band opinion requires its festival and source event.");
        }
        if(assessmentRevision.isPresent()&&assessmentRevision.getAsLong()<0)
            throw new DomainValidationException("An assessment revision cannot be negative.");
        if(kind==Kind.ARCHIVE&&assessmentRevision.isEmpty())
            throw new DomainValidationException("An archive opinion requires its reviewed assessment revision.");
    }
    public static OpinionSource legacy(String festivalId,String festivalName,String eventId) {
        return new OpinionSource(Kind.LEGACY,Optional.ofNullable(festivalId),Optional.ofNullable(festivalName),
                Optional.ofNullable(eventId),OptionalLong.empty(),Optional.empty(),Optional.empty());
    }
    public static OpinionSource direct(String operationId,Instant recordedAt) {
        return new OpinionSource(Kind.DIRECT,Optional.empty(),Optional.empty(),Optional.empty(),OptionalLong.empty(),
                Optional.ofNullable(operationId),Optional.ofNullable(recordedAt));
    }
}
