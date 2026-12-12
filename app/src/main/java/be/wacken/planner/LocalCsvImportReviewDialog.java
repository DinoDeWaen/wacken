package be.wacken.planner;

import android.app.*;
import android.view.*;
import android.widget.*;
import be.wacken.planner.application.*;
import java.util.*;
import java.util.function.*;

/** A staged, local-only review; retained state holds data and work, never an Activity. */
final class LocalCsvImportReviewDialog {
    static final class State {
        final FestivalCsvFiles files;
        final Supplier<ReviewFestivalCsvUseCase> factory;
        final Set<String> accepted=new LinkedHashSet<>();
        final Map<String,String> identityChoices=new LinkedHashMap<>();
        volatile ReviewFestivalCsvUseCase app;
        volatile ReviewFestivalCsvUseCase.Review review;
        volatile ImportFestivalCsvResult result;
        volatile List<String> messages=List.of("Reading selected files…");
        volatile boolean busy,applying,closed;
        int firstRow,rowTop;
        volatile Runnable changed;
        State(FestivalCsvFiles files,Supplier<ReviewFestivalCsvUseCase> factory){this.files=files;this.factory=factory;}
        void notifyUi(){Runnable callback=changed;if(callback!=null)callback.run();}
        void load() {
            if(busy||closed)return;busy=true;result=null;messages=List.of("Reading selected files…");notifyUi();
            new Thread(()->{
                try {if(app==null)app=factory.get();review=app.review(files);messages=List.of("Choose each change to accept. Unchecked rows stay unchanged.");}
                catch(RuntimeException failure){messages=List.of(message(failure));}
                finally {busy=false;notifyUi();}
            },"review-local-csv").start();
        }
        void apply() {
            if(busy||closed||review==null)return;
            Set<String> choices=Set.copyOf(accepted);busy=true;applying=true;result=null;
            messages=List.of("Validating and saving accepted local changes…");notifyUi();
            new Thread(()->{
                try {result=app.apply(review,choices);messages=result.success()?List.of("Accepted local changes saved."):result.errors();}
                catch(RuntimeException failure){result=ImportFestivalCsvResult.failure(List.of(message(failure)));messages=result.errors();}
                finally {applying=false;busy=false;notifyUi();}
            },"apply-local-csv").start();
        }
        void resolveIdentities() {
            if(busy||closed||review==null)return;
            var current=review;Map<String,String> choices=Map.copyOf(identityChoices);
            busy=true;result=null;accepted.clear();messages=List.of("Reviewing the selected band identities…");notifyUi();
            new Thread(()->{
                try {review=app.resolveIdentities(current,choices);messages=List.of("Choose each lineup change to accept. Unchecked rows stay unchanged.");}
                catch(RuntimeException failure){messages=List.of(message(failure));}
                finally {busy=false;notifyUi();}
            },"resolve-local-csv-identities").start();
        }
        private static String message(RuntimeException error){return error.getMessage()==null?"Could not review or save this import. Existing data was kept.":error.getMessage();}
    }
    private final Activity activity;
    final State state;
    private final Consumer<ImportFestivalCsvResult> complete;
    private AlertDialog dialog;
    private ListView list;
    private TextView status;
    private LinearLayout identities;
    private Button identityConfirm;
    private final Runnable changed;
    private ReviewFestivalCsvUseCase.Review rendered;
    private boolean renderedBusy;
    LocalCsvImportReviewDialog(Activity activity,State state,Consumer<ImportFestivalCsvResult> complete) {
        this.activity=activity;this.state=state;this.complete=complete;
        this.changed=()->activity.runOnUiThread(()->{if(!activity.isFinishing()&&!activity.isDestroyed())render();});
    }
    void show() {
        LinearLayout panel=new LinearLayout(activity);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12),dp(8),dp(12),dp(8));WackenTheme.backgroundColor(panel, WackenTheme.BACKGROUND);
        TextView scope=label("Local CSV review. Shared data may refresh this cache on the next sync. Ratings and archived data are kept.",WackenTheme.MUTED);
        panel.addView(scope);status=label("",WackenTheme.TEXT);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);panel.addView(status);
        identities=new LinearLayout(activity);identities.setOrientation(LinearLayout.VERTICAL);panel.addView(identities);
        identityConfirm=WackenTheme.actionButton(activity,"Review lineup changes",WackenTheme.ButtonStyle.PREMIUM,null);
        identityConfirm.setOnClickListener(v->state.resolveIdentities());panel.addView(identityConfirm);
        list=new ListView(activity);panel.addView(list,new LinearLayout.LayoutParams(-1,dp(Math.max(120,Math.min(340,activity.getResources().getConfiguration().screenHeightDp/3)))));
        ScrollView body=new ScrollView(activity);body.addView(panel);
        dialog=new AlertDialog.Builder(activity).setTitle("Review local festival changes").setView(body)
            .setPositiveButton("Apply accepted changes",null).setNeutralButton("Reload review",null)
            .setNegativeButton("Cancel",(d,w)->cancel()).setOnCancelListener(d->cancel()).create();
        dialog.setOnShowListener(d->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->state.apply());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{
                state.accepted.clear();state.identityChoices.clear();state.review=null;state.load();
            });render();
        });
        state.changed=changed;dialog.show();WackenTheme.dialog(dialog);
        list.post(()->list.setSelectionFromTop(state.firstRow,state.rowTop));
        if(state.review==null&&!state.busy)state.load();else render();
    }
    void detach(boolean finishing) {
        if(list!=null){state.firstRow=list.getFirstVisiblePosition();state.rowTop=list.getChildCount()==0?0:list.getChildAt(0).getTop();}
        if(state.changed==changed)state.changed=null;
        if(finishing&&!state.applying)state.closed=true;
        if(dialog!=null)dialog.dismiss();
    }
    private void cancel() {
        if(state.applying)return;
        state.closed=true;state.changed=null;complete.accept(null);
    }
    private void render() {
        if(dialog==null||!dialog.isShowing())return;
        if(state.result!=null&&state.result.success()) {
            state.closed=true;state.changed=null;dialog.dismiss();complete.accept(state.result);return;
        }
        if(rendered!=state.review||renderedBusy!=state.busy) {
            int position=list.getFirstVisiblePosition();
            rendered=state.review;renderedBusy=state.busy;list.setAdapter(new Rows());list.setSelection(position);
            renderIdentities();
        }
        status.setText((state.review==null?"":state.review.festivalName()+" · "+state.accepted.size()+" accepted\n")+String.join("\n",state.messages));
        dialog.setCancelable(!state.applying);
        Button apply=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        boolean pending=state.review!=null&&!state.review.pendingIdentities().isEmpty();
        boolean unchanged=state.review!=null&&!pending&&state.review.changes().isEmpty();
        if(apply!=null){apply.setText(unchanged?"Done":"Apply accepted changes");apply.setEnabled(!state.busy&&state.review!=null&&!pending&&(unchanged||!state.accepted.isEmpty()));}
        if(unchanged)status.setText(state.review.festivalName()+" · No changes. Canonical identities and ratings are unchanged.");
        identityConfirm.setVisibility(pending?View.VISIBLE:View.GONE);
        identityConfirm.setEnabled(pending&&!state.busy&&state.review.pendingIdentities().stream().allMatch(p->state.identityChoices.containsKey(p.uploadedName())));
        Button reload=dialog.getButton(AlertDialog.BUTTON_NEUTRAL);if(reload!=null)reload.setEnabled(!state.busy);
        Button cancel=dialog.getButton(AlertDialog.BUTTON_NEGATIVE);if(cancel!=null)cancel.setEnabled(!state.applying);
        list.setEnabled(!state.busy);
    }
    private void renderIdentities() {
        identities.removeAllViews();
        if(state.review==null)return;
        for(var proposal:state.review.pendingIdentities()) {
            LinearLayout row=new LinearLayout(activity);row.setOrientation(LinearLayout.VERTICAL);
            row.addView(label("Review identity: "+proposal.uploadedName(),WackenTheme.TEXT));
            Spinner choose=new Spinner(activity);choose.setContentDescription("Band identity for "+proposal.uploadedName());
            List<String> options=new ArrayList<>();
            options.add("Choose a match…");options.add("Create separate band: "+proposal.uploadedName());
            proposal.suggestions().forEach(b->options.add(b.band().name()));WackenTheme.reviewOptions(choose,options);
            int selected=0;
            if(state.identityChoices.containsKey(proposal.uploadedName())) {
                String name=state.identityChoices.get(proposal.uploadedName());selected=name.isEmpty()?1:options.indexOf(name);
            }
            choose.setSelection(Math.max(0,selected));choose.setEnabled(!state.busy);row.addView(choose);
            row.addView(label("Suggestions and remembered aliases need your confirmation. Existing metadata and ratings stay with the selected band.",WackenTheme.MUTED));
            choose.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
                public void onNothingSelected(AdapterView<?> parent){}
                public void onItemSelected(AdapterView<?> parent,View view,int index,long id){
                    if(state.busy)return;
                    if(index==0)state.identityChoices.remove(proposal.uploadedName());
                    else state.identityChoices.put(proposal.uploadedName(),index==1?"":proposal.suggestions().get(index-2).band().name());
                    render();
                }
            });identities.addView(row);
        }
    }
    private final class Rows extends BaseAdapter {
        public int getCount(){return state.review==null?0:state.review.changes().size();}
        public Object getItem(int position){return state.review.changes().get(position);}
        public long getItemId(int position){return position;}
        public View getView(int position,View reused,ViewGroup parent) {
            var row=(ReviewFestivalCsvUseCase.Change)getItem(position);
            LinearLayout view=new LinearLayout(activity);view.setOrientation(LinearLayout.VERTICAL);
            view.setPadding(dp(8),dp(6),dp(8),dp(10));WackenTheme.backgroundColor(view, WackenTheme.PANEL);
            CheckBox accept=new CheckBox(activity);accept.setText("Accept "+row.operation()+" · "+row.kind()+" · "+row.identity());
            WackenTheme.reviewChoice(accept);accept.setContentDescription("Accept "+row.key());
            accept.setChecked(state.accepted.contains(row.key()));accept.setEnabled(row.valid()&&!state.busy);
            accept.setOnCheckedChangeListener((button,checked)->{
                if(state.busy||!row.valid())return;
                if(checked)state.accepted.add(row.key());else state.accepted.remove(row.key());render();
            });view.addView(accept);
            view.addView(label("Before: "+describe(row.before()),WackenTheme.MUTED));
            view.addView(label("After: "+describe(row.after()),WackenTheme.TEXT));
            view.addView(label(row.valid()?"Valid row. References and overlaps are checked with all accepted changes."
                :"Invalid: "+String.join("; ",row.errors()),row.valid()?WackenTheme.MUTED:WackenTheme.RED));
            return view;
        }
    }
    private static String describe(Map<String,String> fields) {
        if(fields.isEmpty())return "absent";
        List<String> values=new ArrayList<>();fields.forEach((name,value)->{if(!value.isBlank())values.add(name+"="+value);});
        return String.join("; ",values);
    }
    private TextView label(String text,int color){TextView view=new TextView(activity);view.setText(text);view.setTextSize(16);WackenTheme.textColor(view,color);view.setPadding(0,dp(4),0,dp(4));return view;}
    private int dp(int value){return (int)(value*activity.getResources().getDisplayMetrics().density);}
}
