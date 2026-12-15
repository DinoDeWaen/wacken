package be.wacken.planner;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.CanonicalBand;
import java.util.*;
import java.util.function.Function;

/** Pure review view state: original decisions and current opinions are always distinct. */
final class OpinionReviewPresentation {
    record Row(OpinionProposal proposal,OpinionEditing.State opinion,boolean eligible,String outcome) {}
    record Snapshot(List<Row> rows,boolean retained,boolean retryable,boolean dismissible) {
        Snapshot {rows=List.copyOf(rows);}
        List<OpinionProposal> eligibleReviewed(){return rows.stream().filter(Row::eligible).map(Row::proposal).toList();}
    }
    private OpinionReviewPresentation(){}
    static Snapshot present(List<OpinionProposal> proposals,List<OpinionReviewSync.Retained> retained,Function<CanonicalBand,OpinionEditing.State> opinions){
        var rows=new ArrayList<Row>();
        if(retained.isEmpty()){
            for(var p:List.copyOf(proposals)){
                var opinion=opinions.apply(p.band());
                boolean eligible=p.eligible()&&opinion.pending().isEmpty()&&opinion.conflict().isEmpty()
                    &&opinion.accepted().filter(r->r.userName().equals(p.member())&&r.band().equals(p.band().band())&&r.revision()==p.expectedOpinionRevision()&&r.rating().equals(p.expectedRating())).isPresent();
                rows.add(new Row(p,opinion,eligible,eligible?"Ready to review":"Refresh or resolve pending overall edits before deciding."));
            }
            return new Snapshot(rows,false,false,false);
        }
        boolean retry=false,dismiss=true;
        for(var batch:List.copyOf(retained)){
            retry|=batch.state()==OpinionReviewSync.State.READY||batch.state()==OpinionReviewSync.State.UNCERTAIN;
            dismiss&=batch.state()==OpinionReviewSync.State.REFRESHED;
            for(int i=0;i<batch.batch().choices().size();i++){
                var choice=batch.batch().choices().get(i);String outcome;
                if(batch.state()==OpinionReviewSync.State.READY)outcome="Not sent · retained "+(choice.decision()==OpinionReview.Decision.ACCEPT?"Accept":"Keep");
                else if(batch.state()==OpinionReviewSync.State.UNCERTAIN)outcome="Not confirmed · retry the retained review";
                else{
                    var result=batch.receipt().orElseThrow().outcomes().get(i);
                    outcome=switch(result.status()){
                        case APPLIED->"Accepted proposed overall "+choice.proposal().proposedRating().value()+" · confirmed remotely";
                        case KEPT->"Kept the reviewed overall opinion · confirmed remotely";
                        case CONFLICT->"Conflict · a newer opinion or performance was retained. Refresh before reviewing again.";
                    };
                    if(batch.state()!=OpinionReviewSync.State.REFRESHED)outcome+=" · current refresh or local reconciliation still required";
                }
                rows.add(new Row(choice.proposal(),opinions.apply(choice.proposal().band()),false,outcome));
            }
        }
        return new Snapshot(rows,true,retry,dismiss);
    }
}
