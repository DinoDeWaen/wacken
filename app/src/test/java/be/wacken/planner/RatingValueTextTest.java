package be.wacken.planner;

import org.junit.Test;
import static org.junit.Assert.*;

public final class RatingValueTextTest {
    @Test public void eachPlanningValueKeepsTheApprovedMeaningAcrossPresentations() {
        String[] expected={"Unrated","1 · Veto","2 · Low interest","3 · Optional","4 · Strong choice","5 · Must see"};
        for(int value=0;value<expected.length;value++) {
            assertEquals(expected[value],RatingValueText.describe(value));
            assertEquals("Planning: "+expected[value],LineupPresentation.planningLabel(value));
        }
    }
    @org.junit.Test public void performanceAndOverallLabelsDoNotBorrowFestivalIntentSemantics(){
        for(int value=1;value<=5;value++){
            String quality=RatingValueText.describe(value,RatingValueText.Role.PERFORMANCE_QUALITY);
            org.junit.Assert.assertTrue(quality.startsWith(value+" · "));org.junit.Assert.assertTrue(quality.toLowerCase(java.util.Locale.ROOT).contains("performance"));org.junit.Assert.assertFalse(quality.contains("Veto"));org.junit.Assert.assertFalse(quality.contains("Must see"));
            String overall=RatingValueText.describe(value,RatingValueText.Role.OVERALL_OPINION);org.junit.Assert.assertTrue(overall.startsWith(value+" · "));org.junit.Assert.assertFalse(overall.contains("Veto"));org.junit.Assert.assertFalse(overall.contains("Must see"));
        }
        org.junit.Assert.assertEquals("5 · Must see",RatingValueText.describe(5));org.junit.Assert.assertEquals("Unrated",RatingValueText.describe(0,RatingValueText.Role.PERFORMANCE_QUALITY));
    }

}
