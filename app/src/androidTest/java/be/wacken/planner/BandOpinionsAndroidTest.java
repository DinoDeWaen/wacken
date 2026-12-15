package be.wacken.planner;

import static org.junit.Assert.*;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.*;
import be.wacken.planner.persistence.*;
import be.wacken.planner.domain.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.*;

/** Offline real-view checks: local opinion actions need no selected festival. */
public final class BandOpinionsAndroidTest {
    private Instrumentation instrumentation;
    private WackenDatabase database;
    private AuthSession previous;
    private List<RoomFestival> festivals;
    private Activity activity;
    private final String user="opinion-native-"+UUID.randomUUID();
    private final String id="opinion-band-"+UUID.randomUUID();
    private final String name="Overall opinion native band with a long readable canonical name "+UUID.randomUUID();
    private final String festival="opinion-festival-"+UUID.randomUUID();
    @Before public void fixture(){
        instrumentation=InstrumentationRegistry.getInstrumentation();var context=instrumentation.getTargetContext();database=WackenDatabase.get(context);
        var sessions=new AuthSessionStore(context);previous=sessions.load();festivals=database.festivals().findAll();
        database.runInTransaction(()->{
            for(var f:festivals)database.festivals().save(new RoomFestival(f.id,f.name,"ARCHIVED"));
            new RoomBandRepository(database).save(new Band(name));database.opinions().saveReference(new RoomCanonicalBandReference(id,name));
            database.ratingStates().saveCurrent(new RoomPersonalBandRating(user,name,3,"old-source","Original archive",UUID.randomUUID().toString(),"2026-08-01T12:00:00Z"));
            database.festivalPlanningRatings().save(new RoomFestivalPlanningRating("00000000-0000-0000-0000-000000000001",user,festival,name,5,"PENDING"));
            new RoomFestivalAfterRatingRepository(database).save(new FestivalAfterRating(UUID.randomUUID().toString(),user,festival,new Band(name),Rating.of(4),Instant.parse("2026-08-01T12:00:00Z")));
        });
        sessions.save(new AuthSession("offline-fixture","offline-fixture",user,"opinions@example.invalid",Long.MAX_VALUE,"00000000-0000-0000-0000-000000000001","member"));
    }
    @After public void restore(){
        if(activity!=null)instrumentation.runOnMainSync(activity::finish);
        database.runInTransaction(()->{
            var sql=database.getOpenHelper().getWritableDatabase();
            for(String table:List.of("personal_band_ratings","pending_opinion_operations","festival_planning_ratings","festival_after_ratings","personal_band_rating_events"))
                sql.execSQL("DELETE FROM "+table+" WHERE userName=?",new Object[]{user});
            sql.execSQL("DELETE FROM canonical_band_references WHERE bandId=?",new Object[]{id});
            sql.execSQL("DELETE FROM bands WHERE name=?",new Object[]{name});database.festivals().saveAll(festivals);
        });
        new AuthSessionStore(instrumentation.getTargetContext()).save(previous);
    }
    private void open(float scale){
        activity=instrumentation.startActivitySync(new Intent(instrumentation.getTargetContext(),BandOpinionsActivity.class)
            .putExtra(BandOpinionsActivity.EXTRA_BAND_ID,id).putExtra(BandOpinionsActivity.EXTRA_BAND_NAME,name)
            .putExtra(NativeUiTestRunner.FONT_SCALE,scale).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        instrumentation.waitForIdleSync();
    }
    @Test public void overallEditStaysPendingOfflineWithoutAnyActiveFestivalOrRatingSideEffects()throws Exception{
        open(1f);onUi(()->{
            View button=root().findViewWithTag("opinion-rating:"+id+":2");assertNotNull(button);
            assertTrue(button.getContentDescription().toString().contains("overall"));button.performClick();
        });
        await(()->database.opinions().latest(user,id)!=null);
        assertEquals(2,database.opinions().latest(user,id).value);assertEquals(3,database.ratingStates().current(user,name).value);
        assertEquals(5,database.festivalPlanningRatings().findExact("00000000-0000-0000-0000-000000000001",user,festival,name).value);
        assertEquals(4,database.ratingStates().after(user,festival,name).value);
        assertTrue(database.festivals().findAll().stream().noneMatch(f->f.status.equals("ACTIVE")));
        onUi(()->{assertNotNull(contains(root(),"Pending sync"));assertNotNull(contains(root(),"Accepted overall: 3"));});
    }
    @Test public void doubleFontThemeAndRecreationRetainTheDraftWithoutReplayingTheAction()throws Exception{
        open(2f);onUi(()->root().findViewWithTag("opinion-rating:"+id+":4").performClick());
        await(()->database.opinions().latest(user,id)!=null);String operation=database.opinions().latest(user,id).operationId;
        Object previousMode=AppearanceController.store(activity).getAll().get(AppearanceController.MODE);
        try{
            onUi(()->AppearanceController.choose(activity,AppearancePreference.LIGHT));
            Activity old=activity;onUi(old::recreate);
            await(()->{
                for(Activity candidate:ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))
                    if(candidate instanceof BandOpinionsActivity&&candidate!=old){activity=candidate;return true;}
                return false;
            });
            onUi(()->{
                assertTrue(activity.getResources().getConfiguration().fontScale>=1.99f);
                assertNotNull(contains(root(),"Pending sync"));
                View choice=root().findViewWithTag("opinion-rating:"+id+":4");assertNotNull(choice);
                assertTrue(choice.getMinimumHeight()>=WackenTheme.dp(activity,48));
                AppearanceController.choose(activity,AppearancePreference.DARK);
            });
            assertEquals(operation,database.opinions().latest(user,id).operationId);assertEquals(1,database.opinions().operations(user).size());
        }finally{onUi(()->{
            var edit=AppearanceController.store(instrumentation.getTargetContext()).edit();
            if(previousMode instanceof String mode)edit.putString(AppearanceController.MODE,mode);else edit.remove(AppearanceController.MODE);edit.commit();
        });}
    }
    @Test public void globalPendingSummaryIncludesTheIndependentOpinionQueue()throws Exception{
        var repositories=new AppRepositories(instrumentation.getTargetContext());
        int before=repositories.pendingSyncSummary().totalCount();
        open(1f);onUi(()->root().findViewWithTag("opinion-rating:"+id+":2").performClick());
        await(()->database.opinions().latest(user,id)!=null);
        assertEquals(before+1,repositories.pendingSyncSummary().totalCount());
    }
    @Test public void recreationAfterAccountSwitchCannotRestoreAnotherMembersEditor()throws Exception{
        open(1f);Activity old=activity;
        new AuthSessionStore(instrumentation.getTargetContext()).save(new AuthSession("other-token","other-refresh","other-member","other@example.invalid",Long.MAX_VALUE,"00000000-0000-0000-0000-000000000001","member"));
        onUi(old::recreate);await(old::isDestroyed);
        onUi(()->assertTrue(ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED).stream().noneMatch(a->a instanceof BandOpinionsActivity)));
        assertTrue(database.opinions().operations(user).isEmpty());
        assertTrue(database.opinions().operations("other-member").isEmpty());
    }
    @Test public void bandDetailOpensTheIndependentEditorWithoutChangingRatings()throws Exception{
        activity=instrumentation.startActivitySync(new Intent(instrumentation.getTargetContext(),BandDetailActivity.class).putExtra(BandDetailActivity.EXTRA_BAND_NAME,name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        instrumentation.waitForIdleSync();Activity detail=activity;
        onUi(()->{View action=root().findViewWithTag("edit-overall-opinion");assertNotNull(action);action.performClick();});
        await(()->{
            for(Activity candidate:ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))
                if(candidate instanceof BandOpinionsActivity){activity=candidate;return true;}
            return false;
        });
        onUi(()->assertNotNull(root().findViewWithTag("opinion-rating:"+id+":3")));
        assertTrue(database.opinions().operations(user).isEmpty());
        onUi(detail::finish);
    }
    private View root(){return activity.getWindow().getDecorView();}
    private static TextView contains(View view,String text){
        if(view instanceof TextView value&&value.getText().toString().contains(text))return value;
        if(view instanceof ViewGroup group)for(int i=0;i<group.getChildCount();i++){var found=contains(group.getChildAt(i),text);if(found!=null)return found;}
        return null;
    }
    private void onUi(Runnable action){instrumentation.runOnMainSync(action);instrumentation.waitForIdleSync();}
    private void await(java.util.concurrent.Callable<Boolean> condition)throws Exception{
        long end=android.os.SystemClock.uptimeMillis()+15000;
        while(android.os.SystemClock.uptimeMillis()<end){var ready=new AtomicReference<Boolean>(false);onUi(()->{try{ready.set(condition.call());}catch(Exception error){throw new AssertionError(error);}});if(ready.get())return;Thread.sleep(50);}
        fail("Opinion UI condition did not become true");
    }
}
