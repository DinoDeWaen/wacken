package be.wacken.planner.application;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/** Runs fresh isolated SQL/HTTP contracts once per script in this Cucumber JVM. */
public final class BackendContractSteps {
    private int exitCode;
    private String output;

    record ContractResult(int exitCode,String output) {}
    private static final java.util.Map<String,ContractResult> RESULTS=new java.util.HashMap<>();
    static synchronized ContractResult systemContract(String script) throws Exception {
        var previous=RESULTS.get(script);if(previous!=null)return previous;
        int exitCode;String output;
        Path root=Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (root != null && !Files.isRegularFile(root.resolve("scripts/"+script))) root=root.getParent();
        assertNotNull(root,"Repository contract script must exist");
        Path log=Files.createTempFile("wacken-bdd-contract-", ".log");
        try {
            ProcessBuilder builder=new ProcessBuilder("bash",root.resolve("scripts/"+script).toString())
                    .directory(root.toFile()).redirectErrorStream(true).redirectOutput(log.toFile());
            builder.environment().put("JAVA_HOME",System.getProperty("java.home"));
            Process process=builder.start();
            try {
                if (!process.waitFor(600,TimeUnit.SECONDS)) {
                    process.destroy();
                    if (!process.waitFor(10,TimeUnit.SECONDS)) process.destroyForcibly();
                    fail("Isolated system contract timed out");
                }
                exitCode=process.exitValue();
            } finally { if (process.isAlive()) process.destroyForcibly(); }
            output=Files.readString(log,StandardCharsets.UTF_8);
            // The outer evidence collector redacts the retained command output.
            System.out.println(output);
            var result=new ContractResult(exitCode,output);RESULTS.put(script,result);return result;
        } finally { Files.deleteIfExists(log); }
    }
    private void execute(String script)throws Exception{var result=systemContract(script);exitCode=result.exitCode();output=result.output();}
    @When("the isolated real festival creation contract is executed")
    public void creation() throws Exception { execute("verify-festival-creation.sh"); }
    @When("the isolated real rating lifecycle contract is executed")
    public void rating() throws Exception { execute("verify-rating-state.sh"); }
    @Then("every existing creation SQL and HTTP assertion passes")
    public void creationPassed() { assertEquals(0,exitCode,output); assertTrue(output.contains("Real PostgreSQL/PostgREST creation gate passed"),output); }
    @Then("every existing rating SQL and HTTP assertion passes")
    public void ratingPassed() { assertEquals(0,exitCode,output); assertTrue(output.contains("Integrated lifecycle passed"),output); }
}
