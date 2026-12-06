package be.wacken.planner.application;

import be.wacken.planner.application.preferences.api.*;
import be.wacken.planner.domain.*;
import java.util.*;

/** Explicit schema3. Cached accepted, proposed and pending direct facts never share a row meaning. */
public final class ExportRatingsWithProposalsCsvUseCase {
    public static final String HEADER=ExportRatingLifecycleCsvUseCase.HEADER+",canonical_band_id,source_kind,opinion_revision,assessment_revision,proposal_id,proposed_rating,proposal_status,sync_status";
    private final ExportRatingLifecycleCsvUseCase lifecycle;
    private final OpinionExportSource source;
    public ExportRatingsWithProposalsCsvUseCase(ExportRatingLifecycleCsvUseCase lifecycle,OpinionExportSource source){this.lifecycle=Objects.requireNonNull(lifecycle);this.source=Objects.requireNonNull(source);}
    public String export(String member){
        if(member==null||member.isBlank())throw new DomainValidationException("Sign in to export your cached rating roles.");
        var facts=source.readOwn(member);var original=lifecycle.records(member);List<String[]> rows=new ArrayList<>();
        Map<String,String[]> metadata=new HashMap<>();for(var row:original)if(member.equals(row[2]))metadata.putIfAbsent(row[3],row);
        Map<String,String> ids=new HashMap<>();Set<String> ambiguous=new HashSet<>();
        for(var band:facts.canonicalBands())if(ids.containsKey(band.band().name())&&!ids.get(band.band().name()).equals(band.id()))ambiguous.add(band.band().name());else ids.put(band.band().name(),band.id());
        for(var row:original){
            if(!member.equals(row[2])||row[1].equals("ESTABLISHED_BAND"))continue;
            var expanded=Arrays.copyOf(row,30);Arrays.fill(expanded,22,30,"");expanded[0]="3";
            expanded[1]=switch(row[1]){case "FESTIVAL_PLANNING"->"FESTIVAL_INTENT";case "FESTIVAL_AFTER"->"PERFORMANCE_ASSESSMENT";default->row[1];};
            expanded[22]=ambiguous.contains(row[3])?"":ids.getOrDefault(row[3],"");expanded[29]="CACHED";rows.add(expanded);
        }
        var ownProposals=facts.proposals().stream().filter(p->member.equals(p.proposal().member())).toList();
        var ownOperations=facts.directOperations().stream().filter(p->member.equals(p.userName())).toList();
        Set<String> eventIds=new HashSet<>();
        for(var fact:facts.accepted()){
            var opinion=fact.opinion();if(!member.equals(opinion.userName()))continue;
            var row=blank("OVERALL_BAND",member,opinion.band().name(),metadata);row[8]=Integer.toString(opinion.rating().value());
            row[9]=opinion.sourceFestivalId();row[10]=opinion.sourceFestivalName();row[11]=opinion.sourceEventId();row[13]=ExportRatingLifecycleCsvUseCase.date(opinion.establishedAt());row[22]=fact.canonicalBandId().orElse("");
            row[23]=opinion.source().kind().name();row[24]=Long.toString(opinion.revision());row[25]=opinion.source().assessmentRevision().isPresent()?Long.toString(opinion.source().assessmentRevision().getAsLong()):"";
            row[12]=opinion.source().recordedAt().map(ExportRatingLifecycleCsvUseCase::date).orElse("");row[18]=opinion.source().operationId().orElse("");row[29]="CACHED";
            if(fact.canonicalBandId().isPresent()&&ownProposals.stream().anyMatch(p->p.proposal().band().id().equals(fact.canonicalBandId().orElseThrow())&&p.appliedOpinionRevision().isPresent()&&p.appliedOpinionRevision().getAsLong()>opinion.revision()))row[29]="AWAITING_REFRESH";
            rows.add(row);
            if(opinion.source().kind()==OpinionSource.Kind.DIRECT){
                String operation=opinion.source().operationId().orElseThrow();
                if(ownOperations.stream().noneMatch(p->p.operationId().equals(operation))&&eventIds.add(operation)){
                    var event=blank("OPINION_EVENT",member,opinion.band().name(),metadata);event[8]=Integer.toString(opinion.rating().value());event[12]=opinion.source().recordedAt().map(ExportRatingLifecycleCsvUseCase::date).orElse("");event[18]=operation;event[22]=row[22];event[23]="DIRECT";event[24]=row[24];event[29]="SYNCED";rows.add(event);
                }
            }
        }
        for(var operation:ownOperations){
            if(!eventIds.add(operation.operationId()))continue;
            var row=blank("OPINION_EVENT",member,operation.bandName(),metadata);row[8]=Integer.toString(operation.rating().value());row[12]=ExportRatingLifecycleCsvUseCase.date(operation.recordedAt());row[18]=operation.operationId();row[22]=operation.bandId();row[23]="DIRECT";
            row[24]=operation.appliedRevision().isPresent()?Long.toString(operation.appliedRevision().getAsLong()):"";
            row[29]=switch(operation.status()){case PENDING->operation.attempted()?"UNCERTAIN":"PENDING";case ACKNOWLEDGED->"ACKNOWLEDGED_AWAITING_REFRESH";case CONFLICT->"CONFLICT";case RESOLVED->operation.appliedRevision().isPresent()?"SYNCED":"NOT_APPLIED";};rows.add(row);
        }
        for(var fact:ownProposals){
            var p=fact.proposal();var row=blank("PROPOSED_OPINION",member,p.band().band().name(),metadata);row[4]=p.sourceFestivalId();row[7]=p.sourceFestivalName();row[9]=p.sourceFestivalId();row[10]=p.sourceFestivalName();row[11]=p.sourceEventId();
            original.stream().filter(r->member.equals(r[2])&&p.band().band().name().equals(r[3])&&p.sourceFestivalId().equals(r[4])).findFirst().ifPresent(r->{row[5]=r[5];row[6]=r[6];});
            original.stream().filter(r->member.equals(r[2])&&p.band().band().name().equals(r[3])&&p.sourceEventId().equals(r[18])&&(r[1].equals("FESTIVAL_AFTER")||r[1].equals("HISTORY_AFTER"))).findFirst().ifPresent(r->row[12]=r[12]);
            row[18]=fact.decisionOperationId().orElse("");row[22]=p.band().id();row[23]="ARCHIVE";row[24]=Long.toString(p.expectedOpinionRevision());row[25]=Long.toString(p.assessmentRevision());row[26]=p.proposalId();row[27]=Integer.toString(p.proposedRating().value());row[28]=fact.status().name();row[29]=fact.syncStatus();rows.add(row);
        }
        var encoded=rows.stream().map(ExportRatingLifecycleCsvUseCase::encode).sorted().toList();return HEADER+"\n"+String.join("\n",encoded)+(encoded.isEmpty()?"":"\n");
    }
    private static String[] blank(String kind,String member,String band,Map<String,String[]> metadata){var row=new String[30];Arrays.fill(row,"");row[0]="3";row[1]=kind;row[2]=member;row[3]=band;var known=metadata.get(band);if(known!=null){row[20]=known[20];row[21]=known[21];}return row;}
}
