package be.wacken.planner;

/** Shared display vocabulary; rating validity and lifecycle remain domain-owned. */
final class RatingValueText {
    enum Role { FESTIVAL_INTENT, OVERALL_OPINION, PERFORMANCE_QUALITY }
    private RatingValueText() { }

    static String describe(int value) {
        return describe(value,Role.FESTIVAL_INTENT);
    }

    static String describe(int value,Role role) {
        java.util.Objects.requireNonNull(role);
        if(role==Role.PERFORMANCE_QUALITY)return switch(value){
            case 1->"1 · Poor performance";case 2->"2 · Fair performance";case 3->"3 · Good performance";
            case 4->"4 · Great performance";case 5->"5 · Outstanding performance";default->"Unrated";
        };
        if(role==Role.OVERALL_OPINION)return switch(value){
            case 1->"1 · Not for me";case 2->"2 · Little overall interest";case 3->"3 · Like this band";
            case 4->"4 · Really like this band";case 5->"5 · Love this band";default->"Unrated";
        };
        return switch(value) {
            case 1 -> "1 · Veto";
            case 2 -> "2 · Low interest";
            case 3 -> "3 · Optional";
            case 4 -> "4 · Strong choice";
            case 5 -> "5 · Must see";
            default -> "Unrated";
        };
    }
}
