package be.wacken.planner;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import be.wacken.planner.domain.Band;
import be.wacken.planner.domain.Festival;
import be.wacken.planner.persistence.*;
import java.util.List;
import java.util.Optional;
import org.junit.*;
import static org.junit.Assert.*;

/** Real Settings entry and signed-in repository wiring, with disposable offline data. */
public final class BandLinkingAndroidTest {
    private static final String FESTIVAL="task246-linking", IMPORTED="Halestorm", TARGET="HALESTORM";
    private final Instrumentation ui=InstrumentationRegistry.getInstrumentation();
    private WackenDatabase db;
    private AuthSession previous;
    private List<RoomFestival> festivals;
    private Optional<Band> imported, target;
    private Activity settings, review;
    private Object previousAppearance;

    @Before public void seed() {
        db=WackenDatabase.get(ui.getTargetContext());
        previous=new AuthSessionStore(ui.getTargetContext()).load();
        previousAppearance=AppearanceController.store(ui.getTargetContext()).getAll().get(AppearanceController.MODE);
        festivals=db.festivals().findAll();
        imported=new RoomBandRepository(db).findByName(IMPORTED);
        target=new RoomBandRepository(db).findByName(TARGET);
        assertTrue(festivals.stream().noneMatch(f->f.id.equals(FESTIVAL)));
        for(RoomFestival f:festivals)db.festivals().save(new RoomFestival(f.id,f.name,"ARCHIVED"));
        new RoomFestivalRepository(db).save(Festival.active(FESTIVAL,"Linking regression festival"));
        new RoomBandRepository(db).save(new Band(IMPORTED));
        new RoomBandRepository(db).save(new Band(TARGET));
        db.festivalLineups().saveAll(List.of(new RoomFestivalLineupEntry(FESTIVAL,IMPORTED,IMPORTED)));
        new AuthSessionStore(ui.getTargetContext()).save(new AuthSession("offline-fixture","offline-fixture",
                "task246","fixture@example.invalid",Long.MAX_VALUE,"task246","member"));
    }

    @After public void restore() {
        ui.runOnMainSync(()->{if(review!=null)review.finish();if(settings!=null)settings.finish();});
        db.festivalLineups().deleteByFestival(FESTIVAL);
        db.festivals().deleteById(FESTIVAL);db.festivals().saveAll(festivals);
        restoreBand(IMPORTED,imported);restoreBand(TARGET,target);
        new AuthSessionStore(ui.getTargetContext()).save(previous);
        var preference=AppearanceController.store(ui.getTargetContext()).edit();
        if(previousAppearance instanceof String mode)preference.putString(AppearanceController.MODE,mode);
        else preference.remove(AppearanceController.MODE);
        preference.commit();
    }

    @Test public void approvingHalestormOfflineReportsFailureWithoutCrashingOrHidingWork() {
        openReview();
        ui.runOnMainSync(()->find(review.getWindow().getDecorView(),"Link selected match").performClick());
        awaitNotice("Link could not be confirmed.");
        assertEquals("A failed link must preserve unresolved work",IMPORTED,
                db.festivalLineups().findByFestival(FESTIVAL).get(0).bandName);
        ui.runOnMainSync(()->assertTrue(find(review.getWindow().getDecorView(),"Link selected match").isEnabled()));
    }

    @Test public void slowFailureStaysResponsivePreventsDuplicatesAndSurvivesRecreation() throws Exception {
        openReview();
        java.util.concurrent.CountDownLatch entered=new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch release=new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger writes=new java.util.concurrent.atomic.AtomicInteger();
        var cache=new RoomFestivalLineupRepository(db);
        var source=new be.wacken.planner.domain.FestivalLineupRepository(){
            public List<be.wacken.planner.domain.FestivalLineupEntry> findByFestival(String id){return cache.findByFestival(id);}
            public void saveAllForFestival(String id,List<be.wacken.planner.domain.FestivalLineupEntry> entries){
                assertNotEquals("Remote work must leave the UI thread",android.os.Looper.getMainLooper(),android.os.Looper.myLooper());
                writes.incrementAndGet();entered.countDown();
                try {release.await(5,java.util.concurrent.TimeUnit.SECONDS);}catch(InterruptedException error){throw new RuntimeException(error);}
                throw new SupabaseSyncException("Controlled remote failure",null);
            }
        };
        var command=new be.wacken.planner.application.LinkImportedBandUseCase(
                new RoomFestivalRepository(db),source,new RoomBandRepository(db));
        java.lang.reflect.Field field=BandLinkReviewActivity.class.getDeclaredField("linkBand");field.setAccessible(true);field.set(review,command);
        try {
            ui.runOnMainSync(()->find(review.getWindow().getDecorView(),"Link selected match").performClick());
            assertTrue("Write must start without blocking native input",entered.await(5,java.util.concurrent.TimeUnit.SECONDS));
            ui.runOnMainSync(()->{
                View button=find(review.getWindow().getDecorView(),"Link selected match");
                assertFalse("Repeated approval must be disabled",button.isEnabled());button.performClick();
                find(review.getWindow().getDecorView(),"Back to settings").performClick();
                assertFalse("An approved in-flight write must remain observable",review.isFinishing());
                review.onBackPressed();
                assertFalse("Back must not abandon the in-flight result",review.isFinishing());
                AppearanceController.choose(review,AppearancePreference.LIGHT);
                review.recreate();
            });
            Activity old=review;review=null;awaitReview(old);
            ui.runOnMainSync(()->assertFalse(find(review.getWindow().getDecorView(),"Link selected match").isEnabled()));
            release.countDown();awaitNotice("Link could not be confirmed.");
            assertEquals(1,writes.get());
            assertEquals(IMPORTED,cache.findByFestival(FESTIVAL).get(0).band().name());
        } finally {release.countDown();}
    }

    private void openReview() {
        settings=ui.startActivitySync(new Intent(ui.getTargetContext(),SettingsActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        ui.runOnMainSync(()->find(settings.getWindow().getDecorView(),"Link imported bands").performClick());
        awaitReview(null);
        ui.runOnMainSync(()->{
            assertNotNull("Settings must open the actual linking review",review);
            assertNotNull(find(review.getWindow().getDecorView(),IMPORTED));
        });
    }

    private void awaitReview(Activity old) {
        long deadline=android.os.SystemClock.uptimeMillis()+5000;
        while(review==null&&android.os.SystemClock.uptimeMillis()<deadline){
            ui.runOnMainSync(()->{
                for(Activity a:ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED))
                    if(a instanceof BandLinkReviewActivity&&a!=old)review=a;
            });
            if(review==null)android.os.SystemClock.sleep(20);
        }
        assertNotNull("Expected resumed link review",review);
    }

    private void awaitNotice(String prefix) {
        java.util.concurrent.atomic.AtomicBoolean found=new java.util.concurrent.atomic.AtomicBoolean();
        long deadline=android.os.SystemClock.uptimeMillis()+10000;
        while(!found.get()&&android.os.SystemClock.uptimeMillis()<deadline){
            ui.runOnMainSync(()->found.set(contains(review.getWindow().getDecorView(),prefix)));
            if(!found.get())android.os.SystemClock.sleep(20);
        }
        assertTrue("Expected recovery feedback: "+prefix,found.get());
    }
    private static boolean contains(View root,String prefix) {
        if(root instanceof TextView text&&text.getText().toString().startsWith(prefix))return true;
        if(root instanceof ViewGroup group)for(int i=0;i<group.getChildCount();i++)if(contains(group.getChildAt(i),prefix))return true;
        return false;
    }

    private void restoreBand(String name,Optional<Band> old) {
        if(old.isPresent())new RoomBandRepository(db).save(old.get());
        else db.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM bands WHERE name = ?",new Object[]{name});
    }
    private static View find(View root,String text) {
        if(root instanceof TextView label&&text.contentEquals(label.getText()))return root;
        if(root instanceof ViewGroup group)for(int i=0;i<group.getChildCount();i++){
            View found=find(group.getChildAt(i),text);if(found!=null)return found;
        }
        return null;
    }
}
