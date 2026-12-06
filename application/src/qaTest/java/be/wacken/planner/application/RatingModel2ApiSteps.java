package be.wacken.planner.application;

import io.cucumber.java.en.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Asserts actual named SQL/HTTP fixture observations; does not emulate archive/acceptance rules. */
public final class RatingModel2ApiSteps {
    private String selected;
    private Map<String,String> observed;
    @Given("the authoritative model2 observation {word}")
    public void observation(String name){selected=name;}
    @When("the fresh real rating gate observations are loaded")
    public void load()throws Exception{
        var result=BackendContractSteps.systemContract("verify-rating-state.sh");assertEquals(0,result.exitCode(),result.output());
        assertTrue(result.output().contains("Current v2 HTTP policy passed"),"The current HTTP/concurrency controls must execute");
        Map<String,Map<String,String>> reports=new LinkedHashMap<>();
        for(String line:result.output().split("\\R")){
            int marker=line.indexOf("WACKEN_BDD|");if(marker<0)continue;String[] parts=line.substring(marker).split("\\|",-1);assertTrue(parts.length>=3,line);
            Map<String,String> values=new LinkedHashMap<>();for(int i=2;i<parts.length;i++){int equal=parts[i].indexOf('=');assertTrue(equal>0,line);assertNull(values.put(parts[i].substring(0,equal),parts[i].substring(equal+1)),"Duplicate observation field");}
            assertNull(reports.put(parts[1],Map.copyOf(values)),"Duplicate authoritative case identity");
        }
        observed=reports.get(selected);assertNotNull(observed,"Missing fresh authoritative observation: "+selected);
    }
    @Then("observation overall is {word} intent is {word} performance is {word}")
    public void roles(String overall,String intent,String performance){metric("overall",overall);metric("intent",intent);metric("performance",performance);}
    @Then("the observation has {int} pending proposals with proposed value {word}")
    public void pending(int count,String proposed){metric("proposals",Integer.toString(count));metric("proposal",proposed);}
    @Then("observation metric {word} equals {word}")
    public void metric(String name,String value){assertTrue(observed.containsKey(name),selected+" lacks "+name);assertEquals(value,observed.get(name),selected+" / "+name);}
}
