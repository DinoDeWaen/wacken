package be.wacken.planner;

/** Presentation copy for the review steps; verification remains application-owned. */
final class MusicLinksReviewContent {
    private MusicLinksReviewContent() {}

    static String saveHelp(boolean busy, boolean selected, boolean acknowledged) {
        if (busy) return "Wait for the current search or save to finish.";
        if (!selected) return "Choose a verified identity before saving.";
        if (!acknowledged) return "Check the identity evidence before saving.";
        return "Ready to save verified missing links.";
    }

    static String choiceHelp(boolean busy, boolean verified, boolean reviewReady) {
        if (busy) return saveHelp(true, false, false);
        if (!verified) return "This identity is not verified and cannot be selected. Inspect its sources. Refine the artist identity or retry the search; unverified links stay empty.";
        if (!reviewReady) return "Retry the search to finish checking the sources before selecting this identity.";
        return "Select this verified identity, then check its evidence below.";
    }

    static String acknowledgementHelp(boolean busy, boolean selected) {
        if (busy) return saveHelp(true, false, false);
        if (!selected) return "Select a verified identity above to enable this checkbox.";
        return "Check this box only after inspecting the selected identity sources.";
    }

    static String providerSetupHelp() {
        return "YouTube and Spotify search are optional. Configuration is supplied by the app maintainer when building the app; there is no provider setup or sign-in in Settings. "
                + "If search is unavailable in this build, ask the app maintainer for a configured update. MusicBrainz and Wikidata public identity checks still run without those providers. "
                + "Provider availability does not verify a band or its links. Only verified missing profiles can be approved.";
    }
}
