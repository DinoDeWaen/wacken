package be.wacken.planner;

import android.app.*;
import android.view.*;
import android.widget.*;
import be.wacken.planner.application.*;
import java.util.*;
import java.util.function.*;

/** A staged review; retained state holds data and work, never an Activity. */
final class LocalCsvImportReviewDialog {
    private static void diagnostic(String event,String detail) {
        try {android.util.Log.i("WackenCsvImport","event="+event+" "+detail);}
        catch(RuntimeException ignored) { /* Diagnostics must not interrupt import. */ }
    }
    static final class State {
        final FestivalCsvFiles files;
        final Supplier<ReviewFestivalCsvUseCase> factory;
        final ReviewFestivalCsvUseCase.SharedCommit sharedCommit;
        final Set<String> accepted=new LinkedHashSet<>();
        volatile ReviewFestivalCsvUseCase app;
        volatile ReviewFestivalCsvUseCase.Review review;
        volatile ImportFestivalCsvResult result;
        volatile List<String> messages=List.of("Reading selected files…");
        volatile boolean busy,applying,closed;
        int firstRow,rowTop;
        String section;
        volatile Runnable changed;
        State(FestivalCsvFiles files,Supplier<ReviewFestivalCsvUseCase> factory){this(files,factory,null);}
        State(FestivalCsvFiles files,Supplier<ReviewFestivalCsvUseCase> factory,ReviewFestivalCsvUseCase.SharedCommit sharedCommit){
            this.files=files;this.factory=factory;this.sharedCommit=sharedCommit;
        }
        void notifyUi(){Runnable callback=changed;if(callback!=null)callback.run();}
        void logReview() {
            if(review==null)return;
            long invalid=review.changes().stream().filter(row->!row.valid()).count();
            diagnostic("review", "changes="+review.changes().size()+" invalid="+invalid
                +" unresolved="+review.unresolvedLinks().size());
            if(!review.unresolvedLinks().isEmpty()) {
                try {
                    var rows=FestivalCsvReader.rows("bands.csv",files.bandsCsv());
                    for(var link:review.unresolvedLinks()) {
                        int number=rows.stream().filter(row->row.value("name").equals(link.uploadedName()))
                            .mapToInt(FestivalCsvReader.Row::rowNumber).findFirst().orElse(-1);
                        diagnostic("identity_choice_required","csv_row="+number+" candidates="+link.suggestions().size());
                    }
                } catch(RuntimeException error) {diagnostic("diagnostic_parse_failed","type="+error.getClass().getSimpleName());}
            }
        }
        void load() {
            if(busy||closed)return;busy=true;result=null;messages=List.of("Reading selected files…");notifyUi();
            new Thread(()->{
                try {if(app==null)app=factory.get();review=app.review(files);logReview();messages=List.of(review.unresolvedLinks().isEmpty()
                    ?"Open a count to review details. Unchecked changes stay unchanged.":"Resolve bands to link to finalize the added and removed counts.");}
                catch(RuntimeException failure){diagnostic("review_failed","type="+failure.getClass().getSimpleName());messages=List.of(message(failure));}
                finally {busy=false;notifyUi();}
            },"review-local-csv").start();
        }
        void apply() {
            if(busy||closed||review==null)return;
            Set<String> choices=Set.copyOf(accepted);busy=true;applying=true;result=null;
            messages=List.of("Validating and saving accepted local changes…");notifyUi();
            new Thread(()->{
                try {result=sharedCommit==null?app.apply(review,choices):app.applyShared(review,choices,sharedCommit);diagnostic("apply_result","success="+result.success()+" errors="+result.errors().size());messages=result.success()?List.of("Accepted changes saved."):List.of("Import blocked. Open issues to review.");}
                catch(RuntimeException failure){diagnostic("apply_failed","type="+failure.getClass().getSimpleName());result=ImportFestivalCsvResult.failure(List.of(message(failure)));messages=List.of("Import blocked. Open issues to review.");}
                finally {applying=false;busy=false;notifyUi();}
            },"apply-local-csv").start();
        }
        void applyAll() {
            if(busy||closed||review==null||!review.unresolvedLinks().isEmpty()||review.changes().stream().anyMatch(row->!row.valid()))return;
            accepted.clear();review.changes().forEach(row->accepted.add(row.key()));apply();
        }
        void resolve(String uploadedName,Optional<String> selected) {
            if(busy||closed||review==null)return;
            if(review.decisions().containsKey(uploadedName)&&review.decisions().get(uploadedName).equals(selected))return;
            busy=true;accepted.clear();result=null;notifyUi();
            new Thread(()->{
                try {review=app.resolve(review,uploadedName,selected);logReview();messages=List.of(review.unresolvedLinks().isEmpty()
                    ?"Choices updated. Review the final changes before importing.":"Choose a match or keep separate for each band to link.");}
                catch(RuntimeException failure){diagnostic("resolve_failed","type="+failure.getClass().getSimpleName());messages=List.of(message(failure));}
                finally {busy=false;notifyUi();}
            },"resolve-local-csv-band").start();
        }
        private static String message(RuntimeException error){return error.getMessage()==null?"Could not review or save this import. Existing data was kept.":error.getMessage();}
    }
    private final Activity activity;
    final State state;
    private final Consumer<ImportFestivalCsvResult> complete;
    private AlertDialog dialog;
    private ListView list;
    private LinearLayout panel;
    private final Map<String,Button> categories=new LinkedHashMap<>();
    private TextView status;
    private final Runnable changed;
    private ReviewFestivalCsvUseCase.Review rendered;
    private boolean renderedBusy;
    LocalCsvImportReviewDialog(Activity activity,State state,Consumer<ImportFestivalCsvResult> complete) {
        this.activity=activity;this.state=state;this.complete=complete;
        this.changed=()->activity.runOnUiThread(()->{if(!activity.isFinishing()&&!activity.isDestroyed())render();});
    }
    void show() {
        panel=new LinearLayout(activity);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12),dp(8),dp(12),dp(8));WackenTheme.backgroundColor(panel, WackenTheme.BACKGROUND);
        TextView scope=label("Festival lineup changes · Ratings are kept",WackenTheme.MUTED);
        panel.addView(scope);status=label("",WackenTheme.TEXT);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);panel.addView(status);
        status.setMaxLines(3);
        LinearLayout counts=new LinearLayout(activity);
        for(String section:List.of("ADD","REMOVE","LINK","CHANGE","INVALID")) {
            Button button=WackenTheme.actionButton(activity,"",WackenTheme.ButtonStyle.SECONDARY,null);button.setTag("csv-"+section);
            button.setTextSize(14);button.setSingleLine(false);button.setMinHeight(dp(48));
            button.setOnClickListener(v->{state.section=section.equals(state.section)?null:section;list.setAdapter(new Rows());render();});
            categories.put(section,button);counts.addView(button,new LinearLayout.LayoutParams(0,-2,1));
        }
        panel.addView(counts);
        list=new ListView(activity);panel.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        dialog=new AlertDialog.Builder(activity).setTitle("CSV summary").setView(panel)
            .setPositiveButton("Import confirmed",null).setNeutralButton("Import all",null)
            .setNegativeButton("Cancel",(d,w)->cancel()).setOnCancelListener(d->cancel()).create();
        dialog.setOnShowListener(d->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->state.apply());
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->state.applyAll());render();
        });
        state.changed=changed;dialog.show();WackenTheme.dialog(dialog);
        // The platform button panel can keep a horizontal height constraint after
        // theming stacks its buttons. Own the footer so all three actions fit.
        LinearLayout actions=new LinearLayout(activity);actions.setOrientation(LinearLayout.VERTICAL);
        for(int role:new int[]{AlertDialog.BUTTON_NEUTRAL,AlertDialog.BUTTON_POSITIVE,AlertDialog.BUTTON_NEGATIVE}) {
            Button action=dialog.getButton(role);ViewGroup previous=(ViewGroup)action.getParent();
            previous.removeView(action);previous.setVisibility(View.GONE);
            actions.addView(action,new LinearLayout.LayoutParams(-1,-2));
        }
        panel.addView(actions);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
        if(android.os.Build.VERSION.SDK_INT>=35) {
            View content=dialog.findViewById(android.R.id.content);
            content.setOnApplyWindowInsetsListener((view,insets)->{
                var safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                view.setPadding(safe.left,safe.top,safe.right,safe.bottom);return WindowInsets.CONSUMED;
            });
            content.requestApplyInsets();
        }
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
        }
        status.setText((state.review==null?"":state.review.festivalName()+" · "+state.accepted.size()+" confirmed\n")+String.join("\n",state.messages));
        for(var entry:categories.entrySet()) {
            String section=entry.getKey();long count=state.review==null?0:section.equals("LINK")?state.review.unresolvedLinks().size():state.review.changes().stream().filter(row->inSection(row,section)).count();
            if(section.equals("INVALID")&&state.result!=null&&!state.result.success())count+=state.result.errors().size();
            String label=switch(section){case "ADD"->"added";case "REMOVE"->"removed";case "LINK"->"to link";case "CHANGE"->"updated";default->"issues";};
            entry.getValue().setText(count+" "+label);entry.getValue().setEnabled(!state.busy&&(count>0||section.equals("LINK")&&state.review!=null&&!state.review.links().isEmpty()));
            entry.getValue().setVisibility(count==0&&(section.equals("CHANGE")||section.equals("INVALID"))?View.GONE:View.VISIBLE);
            entry.getValue().setSelected(section.equals(state.section));
        }
        list.setVisibility(state.section==null?View.GONE:View.VISIBLE);
        dialog.setCancelable(!state.applying);
        Button apply=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if(apply!=null)apply.setEnabled(!state.busy&&state.review!=null&&state.review.unresolvedLinks().isEmpty()&&!state.accepted.isEmpty());
        Button all=dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        if(all!=null)all.setEnabled(!state.busy&&state.review!=null&&state.review.unresolvedLinks().isEmpty()&&state.review.changes().stream().allMatch(row->row.valid()));
        Button cancel=dialog.getButton(AlertDialog.BUTTON_NEGATIVE);if(cancel!=null)cancel.setEnabled(!state.applying);
        list.setEnabled(!state.busy);
    }
    private static boolean inSection(ReviewFestivalCsvUseCase.Change row,String section) {
        return section.equals("INVALID")?!row.valid():row.valid()&&row.operation().equals(section);
    }
    private final class Rows extends BaseAdapter {
        private final List<?> rows=detailRows();
        public int getCount(){return rows.size();}
        public Object getItem(int position){return rows.get(position);}
        public long getItemId(int position){return position;}
        public View getView(int position,View reused,ViewGroup parent) {
            if(getItem(position) instanceof String error)return label(error,WackenTheme.RED);
            if(getItem(position) instanceof ReviewFestivalBandsUseCase.Proposal proposal)return linkRow(proposal);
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
            if(!row.before().isEmpty())view.addView(label("Before: "+describe(row.before()),WackenTheme.MUTED));
            if(!row.after().isEmpty())view.addView(label("After: "+describe(row.after()),WackenTheme.TEXT));
            if(!row.valid())view.addView(label("Invalid: "+String.join("; ",row.errors()),WackenTheme.RED));
            return view;
        }
    }
    private List<?> detailRows() {
        if(state.review==null)return List.of();
        if("LINK".equals(state.section))return state.review.links();
        List<Object> rows=new ArrayList<>(state.review.changes().stream().filter(row->state.section==null||inSection(row,state.section)).toList());
        if("INVALID".equals(state.section)&&state.result!=null&&!state.result.success())rows.addAll(state.result.errors());
        return rows;
    }
    private View linkRow(ReviewFestivalBandsUseCase.Proposal proposal) {
        LinearLayout row=new LinearLayout(activity);row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(8),dp(8),dp(8),dp(12));
        row.addView(label(proposal.uploadedName(),WackenTheme.TEXT));
        row.addView(label("Choose a match or keep this band separate.",WackenTheme.MUTED));
        List<String> options=new ArrayList<>(List.of("Choose…","Keep separate"));
        proposal.suggestions().forEach(b->options.add(b.band().name()));
        Spinner selector=new Spinner(activity);selector.setTag("csv-link-choice");
        selector.setContentDescription("Band identity for "+proposal.uploadedName());
        WackenTheme.reviewOptions(selector,options);selector.setEnabled(!state.busy);
        Optional<String> decision=state.review.decisions().get(proposal.uploadedName());
        if(decision!=null)selector.setSelection(decision.isEmpty()?1:2+java.util.stream.IntStream.range(0,proposal.suggestions().size())
            .filter(i->proposal.suggestions().get(i).id().equals(decision.get())).findFirst().orElseThrow());
        selector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> parent) {}
            public void onItemSelected(AdapterView<?> parent,View view,int index,long id) {
                if(index>0)state.resolve(proposal.uploadedName(),index==1?Optional.empty():Optional.of(proposal.suggestions().get(index-2).id()));
            }
        });
        row.addView(selector);return row;
    }
    private static String describe(Map<String,String> fields) {
        if(fields.isEmpty())return "absent";
        List<String> values=new ArrayList<>();fields.forEach((name,value)->{if(!value.isBlank())values.add(name+"="+value);});
        return String.join("; ",values);
    }
    private TextView label(String text,int color){TextView view=new TextView(activity);view.setText(text);view.setTextSize(16);WackenTheme.textColor(view,color);view.setPadding(0,dp(4),0,dp(4));return view;}
    private int dp(int value){return (int)(value*activity.getResources().getDisplayMetrics().density);}
}
