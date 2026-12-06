package be.wacken.planner;

import static org.junit.Assert.*;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import be.wacken.planner.persistence.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;

/** One offline real-view smoke; policy/retry/conflict combinations are JVM tests. */
public final class OpinionReviewAndroidSmokeTest {
    @Test public void explicitKeepAtDoubleFontRetainsOneReviewThroughThemeAndRecreation()throws Exception{
        var instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();var database=WackenDatabase.get(context);var sessions=new AuthSessionStore(context);var previous=sessions.load();Object previousMode=AppearanceController.store(context).getAll().get(AppearanceController.MODE);
        String member="review-ui-"+UUID.randomUUID(),id="review-band-"+UUID.randomUUID(),name="Own long reviewed band name "+UUID.randomUUID(),proposalId=UUID.randomUUID().toString(),event=UUID.randomUUID().toString();var now=Instant.parse("2026-12-06T08:00:00Z");var band=new CanonicalBand(id,new Band(name));
        var proposal=new OpinionProposal(proposalId,member,band,Rating.of(3),Rating.of(4),7,8,9,"festival","Original archived festival",event,true);
        Activity[] current=new Activity[1];
        try{
            database.opinions().saveReference(new RoomCanonicalBandReference(id,name));database.ratingStates().saveCurrent(RoomPersonalBandRating.from(new PersonalBandRating(member,band.band(),Rating.of(3),OpinionSource.legacy("festival","Original archived festival",event),now,7),id));
            var cached=new RoomCachedOpinionProposal();cached.userName=member;cached.proposalId=proposalId;cached.bandId=id;cached.bandName=name;cached.sourceOrder=9;cached.payloadJson=OpinionReviewPersistence.proposal(proposal).toString();database.opinions().saveProposal(cached);
            sessions.save(new AuthSession("offline-fixture","offline-fixture",member,"review@example.invalid",Long.MAX_VALUE,"00000000-0000-0000-0000-000000000001","member"));
            current[0]=instrumentation.startActivitySync(new Intent(context,OpinionReviewActivity.class).putExtra(NativeUiTestRunner.FONT_SCALE,2f).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));instrumentation.waitForIdleSync();
            assertTrue(database.opinions().batches(member).isEmpty());
            instrumentation.runOnMainSync(()->((ListView)current[0].getWindow().getDecorView().findViewWithTag("opinion-review-list")).setSelection(1));instrumentation.waitForIdleSync();
            instrumentation.runOnMainSync(()->{View keep=current[0].getWindow().getDecorView().findViewWithTag("review-keep:"+proposalId);assertNotNull(keep);assertTrue(keep.getMinimumHeight()>=WackenTheme.dp(current[0],48));keep.performClick();});instrumentation.waitForIdleSync();
            String operation=database.opinions().batches(member).get(0).operationId;Activity old=current[0];instrumentation.runOnMainSync(()->{AppearanceController.choose(old,AppearancePreference.LIGHT);old.recreate();});
            long deadline=android.os.SystemClock.uptimeMillis()+15000;var restored=new AtomicBoolean();
            while(android.os.SystemClock.uptimeMillis()<deadline&&!restored.get()){
                instrumentation.runOnMainSync(()->{for(Activity activity:ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))if(activity instanceof OpinionReviewActivity&&activity!=old){current[0]=activity;restored.set(true);}});if(!restored.get())Thread.sleep(50);
            }
            assertTrue(restored.get());instrumentation.runOnMainSync(()->{assertTrue(current[0].getResources().getConfiguration().fontScale>=1.99f);AppearanceController.choose(current[0],AppearancePreference.DARK);});
            assertEquals(1,database.opinions().batches(member).size());assertEquals(operation,database.opinions().batches(member).get(0).operationId);assertEquals(3,database.ratingStates().current(member,name).value);
        }finally{
            if(current[0]!=null)instrumentation.runOnMainSync(current[0]::finish);
            database.runInTransaction(()->{var sql=database.getOpenHelper().getWritableDatabase();for(String table:List.of("cached_opinion_proposals","opinion_review_batches","personal_band_ratings"))sql.execSQL("DELETE FROM "+table+" WHERE userName=?",new Object[]{member});sql.execSQL("DELETE FROM canonical_band_references WHERE bandId=?",new Object[]{id});});sessions.save(previous);
            var edit=AppearanceController.store(context).edit();if(previousMode instanceof String mode)edit.putString(AppearanceController.MODE,mode);else edit.remove(AppearanceController.MODE);edit.commit();
        }
    }
}
