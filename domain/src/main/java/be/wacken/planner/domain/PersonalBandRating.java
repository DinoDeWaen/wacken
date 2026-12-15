package be.wacken.planner.domain;

import java.time.Instant;
import java.util.Objects;

/** Accepted personal opinion; typed source distinguishes direct and performance-derived values. */
public record PersonalBandRating(String userName, Band band, Rating rating, OpinionSource source,
                                 Instant establishedAt, long revision) {
    public PersonalBandRating(String userName,Band band,Rating rating,String sourceFestivalId,
                              String sourceFestivalName,String sourceEventId,Instant establishedAt) {
        this(userName,band,rating,OpinionSource.legacy(sourceFestivalId,sourceFestivalName,sourceEventId),establishedAt,0);
    }
    public PersonalBandRating {
        if(userName==null||userName.isBlank())throw new DomainValidationException("An opinion requires its member.");
        Objects.requireNonNull(band,"band");Objects.requireNonNull(rating,"rating");
        Objects.requireNonNull(source,"source");Objects.requireNonNull(establishedAt,"establishedAt");
        if(rating.value()==0)throw new DomainValidationException("An empty assessment cannot establish a band opinion.");
        if(revision<0)throw new DomainValidationException("An opinion revision cannot be negative.");
    }
    public static PersonalBandRating direct(String user,Band band,Rating rating,String operationId,
                                            Instant recordedAt,Instant establishedAt,long revision) {
        return new PersonalBandRating(user,band,rating,OpinionSource.direct(operationId,recordedAt),establishedAt,revision);
    }
    /** Legacy CSV/read callers represent an absent source as blank, never a fictional festival. */
    public String sourceFestivalId(){return source.festivalId().orElse("");}
    public String sourceFestivalName(){return source.festivalName().orElse("");}
    public String sourceEventId(){return source.eventId().orElse("");}
}
