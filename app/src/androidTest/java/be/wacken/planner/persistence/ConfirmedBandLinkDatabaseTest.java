package be.wacken.planner.persistence;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;
import androidx.room.Room;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class ConfirmedBandLinkDatabaseTest {
    @Test public void acknowledgedLinkSurvivesClosingAndReopeningRoom() {
        var context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String name="confirmed-link-reopen-test.db";
        context.deleteDatabase(name);
        var first=Room.databaseBuilder(context,WackenDatabase.class,name).allowMainThreadQueries().build();
        try {
            first.confirmedBandLinks().save(new RoomConfirmedBandLink("operation","festival","Imported","Uploaded",
                    "Canonical","CONFIRMED","2026-12-14T12:00:00Z"));
        } finally { first.close(); }
        var reopened=Room.databaseBuilder(context,WackenDatabase.class,name).allowMainThreadQueries().build();
        try {
            var links=reopened.confirmedBandLinks().findByFestival("festival");
            assertEquals(1,links.size());
            assertEquals("Canonical",links.get(0).targetBandName);
            assertEquals("Uploaded",links.get(0).uploadedDisplayName);
        } finally {
            reopened.close();
            context.deleteDatabase(name);
        }
    }

    @Test public void versionThirteenMigrationAddsDurableLinkLedgerWithoutDroppingPendingWork() {
        var context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String name="confirmed-link-migration-test.db";
        context.deleteDatabase(name);
        var helper=new FrameworkSQLiteOpenHelperFactory().create(SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(name).callback(new SupportSQLiteOpenHelper.Callback(13) {
                    @Override public void onCreate(SupportSQLiteDatabase sql) {
                        sql.execSQL("CREATE TABLE retained_pending (id TEXT NOT NULL PRIMARY KEY,value TEXT NOT NULL)");
                        sql.execSQL("INSERT INTO retained_pending VALUES('operation','awaiting retry')");
                    }
                    @Override public void onUpgrade(SupportSQLiteDatabase db,int oldVersion,int newVersion) { }
                }).build());
        try {
            SupportSQLiteDatabase sql=helper.getWritableDatabase();
            WackenDatabase.MIGRATION_13_14.migrate(sql);
            try(var rows=sql.query("SELECT value FROM retained_pending WHERE id='operation'")) {
                assertTrue(rows.moveToFirst());
                assertEquals("awaiting retry",rows.getString(0));
            }
            try(var rows=sql.query("SELECT count(*) FROM sqlite_master WHERE type='table' AND name='confirmed_band_links'")) {
                assertTrue(rows.moveToFirst());
                assertEquals(1,rows.getInt(0));
            }
            try(var rows=sql.query("SELECT count(*) FROM sqlite_master WHERE type='index' AND name IN("+
                    "'index_confirmed_band_links_festivalId_sourceBandName','index_confirmed_band_links_festivalId_status')")) {
                assertTrue(rows.moveToFirst());
                assertEquals(2,rows.getInt(0));
            }
        } finally {
            helper.close();
            context.deleteDatabase(name);
        }
    }
}
