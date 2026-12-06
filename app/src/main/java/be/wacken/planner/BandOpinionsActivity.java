package be.wacken.planner;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.view.View;
import android.widget.*;
import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.util.*;

/** Own overall opinions, independently of any festival selection. Only explicit actions mutate. */
public final class BandOpinionsActivity extends Activity {
    static final String EXTRA_BAND_ID="opinionBandId",EXTRA_BAND_NAME="opinionBandName";
    private OpinionServices services;
    private ScrollView scroll;
    private LinearLayout rows;
    private TextView status;
    private String selected="",query="",feedback="Cached overall opinions. Changes stay pending until sync is confirmed.";
    private boolean working;
    private int visibleLimit=50;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);AppearanceController.attach(this);
        try{services=new OpinionServices(this);}catch(DomainValidationException error){startActivity(new Intent(this,LoginActivity.class));finish();return;}
        if(saved!=null&&!services.member().equals(saved.getString("member"))){finish();return;}
        selected=getIntent().getStringExtra(EXTRA_BAND_ID);if(selected==null)selected="";
        if(selected.isEmpty()){String name=getIntent().getStringExtra(EXTRA_BAND_NAME);if(name!=null)query=name;}
        if(saved!=null){selected=saved.getString("selected",selected);query=saved.getString("query","");visibleLimit=saved.getInt("limit",50);
            feedback=saved.getBoolean("working")?"Previous sync could not be confirmed. Pending opinions are retained; retry when ready.":saved.getString("feedback",feedback);}
        scroll=new ScrollView(this);WackenTheme.backgroundColor(scroll,WackenTheme.BACKGROUND);
        var screen=column();screen.setPadding(dp(16),dp(16),dp(16),dp(16));scroll.addView(screen);
        screen.addView(text("Band opinions",28));
        screen.addView(text("Your overall taste, rated 1–5. Festival intent and performance quality are separate.",16));
        screen.addView(WackenTheme.appearanceChoices(this));
        var search=new EditText(this);search.setSingleLine(true);search.setHint("Search bands");search.setContentDescription("Search overall band opinions");
        WackenTheme.textColor(search,WackenTheme.TEXT);search.setText(query);screen.addView(search);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){query=s.toString();visibleLimit=50;render();}public void afterTextChanged(Editable s){}});
        status=text(feedback,16);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);screen.addView(status);
        screen.addView(button("Refresh accepted opinions",v->remote(()->services.refresh(),"Accepted opinions refreshed. Pending local edits were retained.")));
        screen.addView(button("Sync pending opinions",v->remote(()->services.sync(),"Sync completed. Review any retained conflicts below.")));
        screen.addView(button("Review proposed overall opinions",v->startActivity(new Intent(this,OpinionReviewActivity.class))));
        rows=column();screen.addView(rows);render();setContentView(scroll);
        if(saved!=null){int y=saved.getInt("scroll");scroll.post(()->scroll.scrollTo(0,y));}
    }
    @Override protected void onResume(){super.onResume();if(services!=null&&!services.actorMatches())finish();}
    @Override protected void onSaveInstanceState(Bundle state){if(services!=null)state.putString("member",services.member());state.putString("selected",selected);state.putString("query",query);state.putString("feedback",feedback);state.putBoolean("working",working);state.putInt("limit",visibleLimit);if(scroll!=null)state.putInt("scroll",scroll.getScrollY());super.onSaveInstanceState(state);}
    private void render(){
        if(rows==null||!services.actorMatches())return;rows.removeAllViews();
        try{
            var matches=services.catalog().stream().filter(b->b.band().name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))).toList();
            // A linked band remains visible even when it sorts beyond the first page.
            var ordered=new ArrayList<>(matches);ordered.sort(Comparator.comparing((CanonicalBand b)->!b.id().equals(selected)).thenComparing(b->b.band().name()).thenComparing(CanonicalBand::id));
            for(var band:ordered.stream().limit(visibleLimit).toList()){
                var row=column();row.setPadding(0,dp(12),0,dp(12));rows.addView(row);
                row.addView(button(band.band().name(),v->{selected=band.id();render();}));
                var state=services.view(band);
                row.addView(text("Accepted overall: "+state.accepted().map(r->Integer.toString(r.rating().value())).orElse("not rated"),18));
                state.accepted().ifPresent(r->row.addView(text(r.source().kind()==OpinionSource.Kind.DIRECT?"Source: Direct opinion":"Source: "+r.source().festivalName().orElse("Previous overall opinion"),14)));
                state.pending().ifPresent(p->row.addView(text(switch(p.status()){
                    case ACKNOWLEDGED->"Confirmed edit: "+p.rating().value()+" · refreshing accepted opinion";
                    case CONFLICT->"Conflict · local overall: "+p.rating().value();
                    default->"Pending sync · local overall: "+p.rating().value();},16)));
                if(band.id().equals(selected)){
                    if(state.conflict().isPresent()){
                        row.addView(text("A newer opinion was found. Refresh and explicitly choose which opinion to keep.",16));
                        row.addView(button("Use server opinion",v->remote(()->services.resolve(band,false),"Server opinion kept; local conflict resolved.")));
                        row.addView(button("Keep my local rating",v->remote(()->services.resolve(band,true),"Local rating reconciled; check its current sync state.")));
                    }else for(int rating=1;rating<=5;rating++){
                        final int value=rating;var choice=button("Overall "+RatingValueText.describe(rating,RatingValueText.Role.OVERALL_OPINION),v->{
                            if(working)return;
                            try{services.set(band,value);show("Pending sync. Your accepted overall opinion stays visible until confirmed.");render();}catch(RuntimeException error){show(error.getMessage());}
                        });
                        choice.setTag("opinion-rating:"+band.id()+":"+rating);choice.setContentDescription("Set overall opinion for "+band.band().name()+" to "+rating+" out of 5");choice.setEnabled(!working);row.addView(choice);
                    }
                }
            }
            if(matches.isEmpty())rows.addView(text("No cached bands. Refresh the catalog when connected to choose a band.",16));
            if(matches.size()>visibleLimit)rows.addView(button("Show more bands",v->{visibleLimit+=50;render();}));
        }catch(RuntimeException error){show(error.getMessage());}
    }
    private interface Work{void run()throws Exception;}
    private void remote(Work work,String success){
        if(working||!services.actorMatches())return;working=true;show("Syncing. Pending work is retained until confirmed.");render();
        new Thread(()->{String message;try{work.run();message=success;}catch(Exception error){message="Sync could not be confirmed. Pending work is retained. "+error.getMessage();}
            String result=message;runOnUiThread(()->{if(isFinishing()||isDestroyed()||!services.actorMatches())return;working=false;show(result);render();});},"band-opinion-sync").start();
    }
    private void show(String value){feedback=value==null?"Pending work is retained.":value;if(status!=null)status.setText(feedback);}
    private LinearLayout column(){var layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);return layout;}
    private TextView text(String value,int size){var view=new TextView(this);view.setText(value);view.setTextSize(size);WackenTheme.textColor(view,WackenTheme.TEXT);view.setPadding(0,dp(6),0,dp(6));return view;}
    private Button button(String label,View.OnClickListener action){var view=WackenTheme.actionButton(this,label,WackenTheme.ButtonStyle.SECONDARY,action);view.setMinHeight(dp(48));view.setMinimumHeight(dp(48));view.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));return view;}
    private int dp(int value){return WackenTheme.dp(this,value);}
}
