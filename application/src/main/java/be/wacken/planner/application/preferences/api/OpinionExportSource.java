package be.wacken.planner.application.preferences.api;

import be.wacken.planner.domain.*;
import java.util.*;

/** Own cached opinion facts for reporting; no network, source inference or opinion mutation. */
@FunctionalInterface
public interface OpinionExportSource {
    Snapshot readOwn(String member);
    enum ProposalStatus { PENDING, ACCEPTED, KEPT, CONFLICT, SUPERSEDED }
    record Accepted(PersonalBandRating opinion,Optional<String> canonicalBandId) {
        public Accepted {Objects.requireNonNull(opinion);Objects.requireNonNull(canonicalBandId);if(canonicalBandId.isPresent()&&canonicalBandId.orElseThrow().isBlank())throw new DomainValidationException("An unknown export identity must remain absent.");}
    }
    record Proposal(OpinionProposal proposal,ProposalStatus status,String syncStatus,
                    Optional<String> decisionOperationId,OptionalLong appliedOpinionRevision) {
        public Proposal {Objects.requireNonNull(proposal);Objects.requireNonNull(status);Objects.requireNonNull(decisionOperationId);Objects.requireNonNull(appliedOpinionRevision);
            if(syncStatus==null||syncStatus.isBlank()||(appliedOpinionRevision.isPresent()&&appliedOpinionRevision.getAsLong()<0))throw new DomainValidationException("Opinion export state is invalid.");
            decisionOperationId=decisionOperationId.map(id->UUID.fromString(id).toString());}
    }
    record Snapshot(List<CanonicalBand> canonicalBands,List<Accepted> accepted,
                    List<PendingOpinionOperation> directOperations,List<Proposal> proposals) {
        public Snapshot {canonicalBands=List.copyOf(canonicalBands);accepted=List.copyOf(accepted);directOperations=List.copyOf(directOperations);proposals=List.copyOf(proposals);}
    }
}
