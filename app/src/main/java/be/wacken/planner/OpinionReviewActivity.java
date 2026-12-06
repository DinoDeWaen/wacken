package be.wacken.planner;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import be.wacken.planner.application.preferences.api.*;

/** One own review list. Cached view/recreation never sends a decision; retry is always explicit. */
public final class OpinionReviewActivity extends Activity {
    private OpinionServices services;
    private ListView list;
    private BaseAdapter adapter;
    private TextView status;
    private Button acceptAll,retry,dismiss,refresh;
    private OpinionReviewPresentation.Snapshot snapshot;
    private boolean working;
    private String feedback="Cached opinion changes. Refresh to check current opinions and performances.";
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);AppearanceController.attach(this);
        try{services=new OpinionServices(this);}catch(RuntimeException error){startActivity(new Intent(this,LoginActivity.class));finish();return;}
        if(saved!=null&&!services.member().equals(saved.getString("member"))){finish();return;}
        if(saved!=null)feedback=saved.getBoolean("working")?"Previous decision could not be confirmed on this screen. Original reviewed choices are retained; refresh or explicitly retry.":saved.getString("feedback",feedback);
        list=new ListView(this);list.setTag("opinion-review-list");list.setDivider(null);WackenTheme.backgroundColor(list,WackenTheme.BACKGROUND);
        var header=column();header.setPadding(dp(16),dp(16),dp(16),dp(12));header.addView(text("Review overall opinions",28));header.addView(text("Performance quality suggests a change to your overall taste. Accept or keep each opinion; intent stays unchanged.",16));header.addView(WackenTheme.appearanceChoices(this));
        status=text(feedback,16);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);header.addView(status);
        refresh=button("Refresh current review",v->work(()->services.refreshReview(),"Current review refreshed. No decisions were sent."));header.addView(refresh);
        acceptAll=button("Accept all reviewed",v->{
            if(working||snapshot==null)return;var reviewed=snapshot.eligibleReviewed();if(reviewed.isEmpty())return;
            try{services.retainAcceptAll(reviewed);work(()->services.submitReview(),"Review processed. Check each outcome below.");}catch(RuntimeException error){show(error.getMessage());render();}
        });acceptAll.setTag("review-accept-all");header.addView(acceptAll);
        retry=button("Retry retained review",v->work(()->services.submitReview(),"Retained review processed. Check each outcome below."));retry.setTag("review-retry");header.addView(retry);
        dismiss=button("Close reviewed outcomes",v->{if(working)return;try{services.dismissReview();show("Reviewed outcomes closed. Other pending changes can now be reviewed.");render();}catch(RuntimeException error){show(error.getMessage());}});header.addView(dismiss);
        header.addView(button("Back",v->finish()));list.addHeaderView(header,null,false);
        adapter=new BaseAdapter(){
            public int getCount(){return snapshot==null?0:snapshot.rows().size();}public Object getItem(int position){return snapshot.rows().get(position);}public long getItemId(int position){return position;}
            public View getView(int position,View reused,ViewGroup parent){return row(snapshot.rows().get(position));}
        };list.setAdapter(adapter);setContentView(list);render();
        if(saved!=null){int position=saved.getInt("position"),top=saved.getInt("top");list.post(()->list.setSelectionFromTop(position,top));}
    }
    @Override protected void onResume(){super.onResume();if(services!=null&&!services.actorMatches())finish();}
    @Override protected void onRestart(){super.onRestart();render();}
    @Override protected void onSaveInstanceState(Bundle state){if(services!=null)state.putString("member",services.member());state.putString("feedback",feedback);state.putBoolean("working",working);if(list!=null){state.putInt("position",list.getFirstVisiblePosition());View first=list.getChildAt(0);state.putInt("top",first==null?0:first.getTop());}super.onSaveInstanceState(state);}
    private void render(){
        if(services==null||adapter==null||!services.actorMatches())return;
        try{
            snapshot=services.reviewSnapshot();int count=snapshot.eligibleReviewed().size();
            acceptAll.setText("Accept all reviewed ("+count+")");acceptAll.setEnabled(!working&&count>0&&!snapshot.retained());acceptAll.setVisibility(snapshot.retained()?View.GONE:View.VISIBLE);
            retry.setVisibility(snapshot.retained()?View.VISIBLE:View.GONE);retry.setEnabled(!working&&snapshot.retryable());dismiss.setVisibility(snapshot.retained()?View.VISIBLE:View.GONE);dismiss.setEnabled(!working&&snapshot.dismissible());refresh.setEnabled(!working);
            String context=snapshot.retained()?"Retained original review. New arrivals are available after these outcomes are closed.":snapshot.rows().isEmpty()?"No cached pending opinion changes. Refresh after archiving a festival.":snapshot.rows().size()+" proposed changes · "+count+" eligible in this reviewed snapshot.";
            status.setText(feedback+"\n"+context);adapter.notifyDataSetChanged();
        }catch(RuntimeException error){show(error.getMessage());acceptAll.setEnabled(false);retry.setEnabled(false);dismiss.setEnabled(false);}
    }
    private View row(OpinionReviewPresentation.Row row){
        var panel=column();panel.setPadding(dp(16),dp(12),dp(16),dp(16));panel.setBackground(WackenTheme.panelBackground(this,WackenTheme.PANEL,WackenTheme.GRID,6));var p=row.proposal();
        panel.addView(text(p.band().band().name(),22));panel.addView(text("Current accepted overall: "+row.opinion().accepted().map(r->Integer.toString(r.rating().value())).orElse("not rated"),18));
        row.opinion().pending().ifPresent(local->panel.addView(text("Local overall: "+local.rating().value()+" · pending sync or reconciliation",16)));
        panel.addView(text("Proposed overall: "+p.proposedRating().value()+" / 5",18));panel.addView(text("Performance quality: "+p.proposedRating().value()+" / 5 · "+p.sourceFestivalName(),16));panel.addView(text(row.outcome(),16));
        if(!snapshot.retained()){
            var accept=button("Accept proposed overall",v->decide(p,OpinionReview.Decision.ACCEPT));accept.setTag("review-accept:"+p.proposalId());accept.setContentDescription("Accept overall "+p.proposedRating().value()+" for "+p.band().band().name());accept.setEnabled(!working&&row.eligible());panel.addView(accept);
            var keep=button("Keep current overall",v->decide(p,OpinionReview.Decision.KEEP));keep.setTag("review-keep:"+p.proposalId());keep.setContentDescription("Keep current overall opinion for "+p.band().band().name());keep.setEnabled(!working&&row.eligible());panel.addView(keep);
        }
        return panel;
    }
    private void decide(OpinionProposal proposal,OpinionReview.Decision decision){if(working)return;try{services.retainDecision(proposal,decision);work(()->services.submitReview(),"Review processed. Check the confirmed or conflicting outcome below.");}catch(RuntimeException error){show(error.getMessage());render();}}
    private interface Work{void run()throws Exception;}
    private void work(Work action,String success){
        if(working||!services.actorMatches())return;working=true;show("Working. Original reviewed choices are retained until confirmation.");render();
        new Thread(()->{String message;try{action.run();message=success;}catch(Exception error){message="Review could not finish. Retained choices and any confirmed outcomes are kept. "+error.getMessage();}String result=message;
            runOnUiThread(()->{if(isFinishing()||isDestroyed()||!services.actorMatches())return;working=false;show(result);render();});},"opinion-review").start();
    }
    private void show(String value){feedback=value==null?"Retained review is available for recovery.":value;if(status!=null)status.setText(feedback);}
    private LinearLayout column(){var layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);return layout;}
    private TextView text(String value,int size){var view=new TextView(this);view.setText(value);view.setTextSize(size);WackenTheme.textColor(view,WackenTheme.TEXT);view.setPadding(0,dp(6),0,dp(6));return view;}
    private Button button(String label,View.OnClickListener action){var view=WackenTheme.actionButton(this,label,WackenTheme.ButtonStyle.SECONDARY,action);view.setMinHeight(dp(48));view.setMinimumHeight(dp(48));view.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));return view;}
    private int dp(int value){return WackenTheme.dp(this,value);}
}
