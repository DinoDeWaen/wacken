package be.wacken.planner;

import static org.junit.Assert.*;
import org.junit.Test;

public final class MusicLinksReviewContentTest {
    @Test public void approvalExplainsTheNextRequiredStep() {
        assertEquals("Choose a verified identity before saving.", MusicLinksReviewContent.saveHelp(false, false, false));
        assertEquals("Check the identity evidence before saving.", MusicLinksReviewContent.saveHelp(false, true, false));
        assertEquals("Ready to save verified missing links.", MusicLinksReviewContent.saveHelp(false, true, true));
    }

    @Test public void aRunningOperationExplainsWhyApprovalMustWait() {
        assertEquals("Wait for the current search or save to finish.", MusicLinksReviewContent.saveHelp(true, true, true));
        assertEquals("Wait for the current search or save to finish.", MusicLinksReviewContent.saveHelp(true, false, false));
    }

    @Test public void unavailableIdentityExplainsVerificationAndARecoveryStep() {
        String help=MusicLinksReviewContent.choiceHelp(false, false, false);
        assertTrue(help.contains("not verified"));
        assertTrue(help.contains("Refine"));
        assertTrue(help.contains("cannot"));
        assertTrue(MusicLinksReviewContent.choiceHelp(false, true, false).contains("Retry"));
        assertEquals("Wait for the current search or save to finish.", MusicLinksReviewContent.choiceHelp(true, true, true));
        assertEquals("Select this verified identity, then check its evidence below.", MusicLinksReviewContent.choiceHelp(false, true, true));
    }
    @Test public void acknowledgementExplainsWhyItCannotYetBeChecked() {
        assertEquals("Select a verified identity above to enable this checkbox.", MusicLinksReviewContent.acknowledgementHelp(false, false));
        assertEquals("Wait for the current search or save to finish.", MusicLinksReviewContent.acknowledgementHelp(true, true));
        assertEquals("Check this box only after inspecting the selected identity sources.", MusicLinksReviewContent.acknowledgementHelp(false, true));
    }
    @Test public void providerHelpExplainsBuildOwnershipAndSeparateVerification() {
        String help=MusicLinksReviewContent.providerSetupHelp();
        assertTrue(help.contains("app maintainer"));assertTrue(help.contains("Settings"));
        assertTrue(help.contains("configured update"));assertTrue(help.contains("MusicBrainz and Wikidata"));
        assertTrue(help.contains("does not verify"));
        assertFalse(help.contains("CLIENT_SECRET"));assertFalse(help.contains("API_KEY"));
    }
}
