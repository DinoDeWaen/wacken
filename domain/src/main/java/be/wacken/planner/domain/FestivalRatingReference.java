package be.wacken.planner.domain;

/** Stable identity of one member's assessment of a canonical band at a festival. */
public record FestivalRatingReference(String userName, String festivalId, String bandId) {
    public FestivalRatingReference {
        userName = required(userName);
        festivalId = required(festivalId);
        bandId = required(bandId);
    }

    private static String required(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("Rating member, festival and canonical band are required.");
        }
        return value.trim();
    }
}
