package be.wacken.planner.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.base.DescribedPredicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.ToolProvider;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class HexagonalArchitectureTest {
    private static final String ROOT = "be.wacken.planner";

    @Test
    void allJvmMainClassesRespectHexagonalBoundaries() throws Exception {
        List<Path> directories = new ArrayList<>();
        for (String module : List.of("domain", "application", "infrastructure")) {
            String configured = System.getProperty("architecture." + module + ".classes");
            assertNotNull(configured, "Gradle must provide main outputs for " + module);
            List<Path> paths = Arrays.stream(configured.split(File.pathSeparator)).map(Path::of).toList();
            JavaClasses imported = importCompleteMainOutputs(paths);
            assertTrue(imported.stream().allMatch(c -> c.getPackageName().equals(ROOT + "." + module)
                            || c.getPackageName().startsWith(ROOT + "." + module + ".")),
                    "Unexpected package in " + module + " main output");
            directories.addAll(paths);
        }
        JavaClasses production = importCompleteMainOutputs(directories);
        assertFalse(production.contain(getClass()), "Tests must not be in the production import");
        rules(ROOT).forEach(rule -> rule.check(production));
        contextRules(ROOT).forEach(rule -> rule.check(production));
    }

    @Test
    void missingOrEmptyOutputsCannotPass(@TempDir Path empty) {
        assertThrows(AssertionError.class, () -> importCompleteMainOutputs(List.of(empty.resolve("missing"))));
        assertThrows(AssertionError.class, () -> importCompleteMainOutputs(List.of(empty)));
        assertThrows(AssertionError.class, () -> importCompleteMainOutputs(List.of()));
    }

    @Test
    void invalidDependenciesAndLayerCycleAreRejected(@TempDir Path work) throws Exception {
        JavaClasses fixtures = compileFixtures(work, Map.of(
                "domain/Model", "public class Model { fixture.infrastructure.Adapter adapter; javax.sql.DataSource database; }",
                "application/UseCase", "public class UseCase { fixture.domain.Model model; fixture.infrastructure.Adapter adapter; }",
                "infrastructure/Adapter", "public class Adapter { fixture.application.UseCase useCase; fixture.Screen screen; }",
                "Screen", "public class Screen {}"));
        List<ArchRule> rules = rules("fixture");
        assertEquals(4, rules.size(), "Every production rule needs a negative control");
        for (ArchRule rule : rules) {
            AssertionError failure = assertThrows(AssertionError.class, () -> rule.check(fixtures), rule.getDescription());
            assertTrue(failure.getMessage().contains("fixture."), failure.getMessage());
        }
    }

    @Test
    void inwardDependenciesRemainAllowed(@TempDir Path work) throws Exception {
        JavaClasses fixtures = compileFixtures(work, Map.of(
                "domain/Model", "public class Model { java.time.Instant time; java.util.UUID id; }",
                "application/UseCase", "public class UseCase { fixture.domain.Model model; java.io.IOException failure; }",
                "infrastructure/Adapter", "public class Adapter { fixture.application.UseCase useCase; java.nio.file.Path file; }"));
        rules("fixture").forEach(rule -> rule.check(fixtures));
    }

    @Test
    void frameworkAndNetworkMechanismsCannotLeakInward(@TempDir Path work) throws Exception {
        JavaClasses fixtures = compileFixtures(work, Map.of(
                "domain/Model", "public class Model { javax.sql.DataSource database; }",
                "application/UseCase", "public class UseCase { java.net.Socket connection; }",
                "infrastructure/Adapter", "public class Adapter { fixture.Screen screen; }",
                "Screen", "public class Screen {}"));
        var rules = rules("fixture");
        for (int index = 0; index < 3; index++) {
            ArchRule rule = rules.get(index);
            assertThrows(AssertionError.class, () -> rule.check(fixtures), rule.getDescription());
        }
    }

    @Test
    void foreignRepositoriesAreRejectedForEveryOwnedContext(@TempDir Path work) throws Exception {
        Map<String,String> ownership = Map.of(
                "catalog", "PersonalBandRatingRepository",
                "preferences", "BandRepository",
                "festival", "PersonalBandRatingRepository",
                "planning", "FestivalRepository");
        for (var entry : ownership.entrySet()) {
            Map<String,String> sources = contextFixtures();
            sources.put("application/" + entry.getKey() + "/internal/Client",
                    "public class Client { fixture.domain." + entry.getValue() + " repository; }");
            JavaClasses fixtures = compileFixtures(work.resolve(entry.getKey()), sources);
            AssertionError error = assertThrows(AssertionError.class,
                    () -> contextRules("fixture").forEach(rule -> rule.check(fixtures)), entry.getKey());
            assertTrue(error.getMessage().contains("fixture.application." + entry.getKey()), error.getMessage());
        }
    }

    @Test
    void foreignInternalsCannotBeReachedThroughLegacyOrAnotherContext(@TempDir Path work) throws Exception {
        for (String consumer : List.of("Legacy", "planning/internal/Client")) {
            Map<String,String> sources = contextFixtures();
            sources.put("application/" + consumer,
                    "public class " + consumer.substring(consumer.lastIndexOf('/') + 1)
                    + " { fixture.application.catalog.internal.Catalog implementation; }");
            JavaClasses fixtures = compileFixtures(work.resolve(consumer.replace('/', '_')), sources);
            assertThrows(AssertionError.class,
                    () -> contextRules("fixture").forEach(rule -> rule.check(fixtures)));
        }
    }

    @Test
    void publicContextContractsAndExplicitCompositionPass(@TempDir Path work) throws Exception {
        JavaClasses fixtures = compileFixtures(work, contextFixtures());
        contextRules("fixture").forEach(rule -> rule.check(fixtures));
    }

    @Test
    void newFlatApplicationClientsCannotBypassRepositoryOwnership(@TempDir Path work) throws Exception {
        Map<String,String> sources = contextFixtures();
        sources.put("application/festival/internal/Experience", "public class Experience {}");
        sources.put("application/UnownedReader",
                "public class UnownedReader { fixture.domain.PersonalBandRatingRepository opinions; }");
        JavaClasses fixtures = compileFixtures(work, sources);
        AssertionError error = assertThrows(AssertionError.class,
                () -> contextRules("fixture").forEach(rule -> rule.check(fixtures)));
        assertTrue(error.getMessage().contains("UnownedReader"), error.getMessage());
    }

    private static Map<String,String> contextFixtures() {
        Map<String,String> sources = new java.util.LinkedHashMap<>();
        sources.put("domain/BandRepository", "public interface BandRepository {}");
        sources.put("domain/PersonalBandRatingRepository", "public interface PersonalBandRatingRepository {}");
        sources.put("domain/FestivalRepository", "public interface FestivalRepository {}");
        sources.put("application/ViewBandRatingContextUseCase", "public class ViewBandRatingContextUseCase { fixture.domain.PersonalBandRatingRepository legacy; }");
        sources.put("application/FestivalBandCatalog", "public interface FestivalBandCatalog { record Snapshot(java.util.List<String> bands) {} }");
        sources.put("application/catalog/api/Catalog", "public interface Catalog { fixture.application.FestivalBandCatalog.Snapshot load(); }");
        sources.put("application/preferences/api/Opinions", "public interface Opinions {}");
        sources.put("application/festival/api/Intent", "public interface Intent {}");
        sources.put("application/catalog/internal/Catalog", "public class Catalog { fixture.domain.BandRepository own; }");
        sources.put("application/preferences/internal/Opinions", "public class Opinions { fixture.domain.PersonalBandRatingRepository own; }");
        sources.put("application/festival/internal/Experience", "public class Experience { fixture.domain.FestivalRepository own; fixture.application.preferences.api.Opinions opinions; fixture.application.catalog.api.Catalog catalog; public int size() { return catalog.load().bands().size(); } }");
        sources.put("application/planning/internal/Planning", "public class Planning { fixture.application.festival.api.Intent intent; }");
        sources.put("application/assembly/Wiring", "public class Wiring { fixture.application.catalog.internal.Catalog catalog; fixture.application.preferences.internal.Opinions opinions; fixture.application.festival.internal.Experience experience; fixture.application.planning.internal.Planning planning; }");
        return sources;
    }

    // Reviewed compiled references retained only for named compatibility clients.
    // New callers or additional caller/port pairs require an explicit ownership decision.
    private static final Map<String,Set<String>> LEGACY_STORAGE_ACCESS = Map.ofEntries(
            Map.entry("ActiveFestivalAfterRatingRepository", Set.of("domain.FestivalAfterRatingRepository", "domain.FestivalRepository", "domain.RealRatingRepository")),
            Map.entry("ActiveFestivalRatingRepository", Set.of("domain.FestivalPlanningRatingRepository", "domain.FestivalRepository", "domain.RatingRepository")),
            Map.entry("AddFestivalUseCase", Set.of("application.FestivalCreationGateway")),
            Map.entry("ApplyBandMetadataProposalsUseCase", Set.of("domain.BandRepository")),
            Map.entry("ArchiveActiveFestivalUseCase", Set.of("application.FestivalArchiveGateway", "domain.FestivalRepository")),
            Map.entry("ArchivedRatingCorrectionUseCase", Set.of("application.ArchivedRatingCorrectionGateway", "domain.FestivalLineupRepository", "domain.FestivalRepository")),
            Map.entry("DeleteFestivalUseCase", Set.of("domain.FestivalRepository")),
            Map.entry("EffectiveRatingResolver", Set.of("domain.RatingRepository")),
            Map.entry("EnrichBandMetadataFromCatalogUseCase", Set.of("domain.BandRepository")),
            Map.entry("ExportRatingCorrectionsCsvUseCase", Set.of("domain.RatingCorrectionRepository")),
            Map.entry("ExportRatingLifecycleCsvUseCase", Set.of("domain.BandRepository", "domain.FestivalAfterRatingRepository", "domain.FestivalLineupRepository", "domain.FestivalPlanningRatingRepository", "domain.FestivalRepository", "domain.PersonalBandRatingHistoryRepository", "domain.PersonalBandRatingRepository", "domain.RatingCorrectionRepository")),
            Map.entry("ExportRatingsCsvUseCase", Set.of("domain.BandRepository", "domain.PerformanceRepository", "domain.RatingRepository", "domain.RealRatingRepository")),
            Map.entry("FestivalAfterRatingView", Set.of("domain.FestivalAfterRatingRepository", "domain.RealRatingRepository")),
            Map.entry("FestivalBandCatalog$Snapshot", Set.of("application.FestivalBandCatalog")),
            Map.entry("FestivalPlanningRatingView", Set.of("domain.FestivalLineupRepository", "domain.FestivalPlanningRatingRepository", "domain.FestivalRepository", "domain.RatingRepository")),
            Map.entry("FindBandMusicLinksUseCase", Set.of("domain.BandRepository", "domain.FestivalLineupRepository")),
            Map.entry("GenerateSharedScheduleUseCase", Set.of("domain.PerformanceRepository", "domain.RatingRepository", "domain.StageDistanceRepository")),
            Map.entry("ImportInitialBandListUseCase", Set.of("domain.BandRepository")),
            Map.entry("LinkImportedBandUseCase", Set.of("domain.BandRepository", "domain.FestivalLineupRepository", "domain.FestivalRepository")),
            Map.entry("ListActiveFestivalBandsUseCase", Set.of("domain.FestivalLineupRepository", "domain.FestivalRepository", "domain.PerformanceRepository", "domain.RatingRepository")),
            Map.entry("ListArchivedFestivalBandsUseCase", Set.of("domain.FestivalLineupRepository", "domain.FestivalPlanningRatingRepository", "domain.PerformanceRepository", "domain.PersonalBandRatingHistoryRepository", "domain.RealRatingRepository")),
            Map.entry("ListBandsUseCase", Set.of("domain.BandRepository", "domain.PerformanceRepository", "domain.RatingRepository")),
            Map.entry("RateBandUseCase", Set.of("domain.RatingRepository")),
            Map.entry("RateRealBandUseCase", Set.of("domain.RealRatingRepository")),
            Map.entry("RecordFestivalAfterRatingUseCase", Set.of("domain.FestivalAfterRatingRepository", "domain.FestivalLineupRepository", "domain.FestivalRepository")),
            Map.entry("RecordPersonalBandRatingUseCase", Set.of("domain.FestivalRepository", "domain.PersonalBandRatingHistoryRepository", "domain.RealRatingRepository")),
            Map.entry("RecoverPendingPlanningRatingUseCase", Set.of("domain.FestivalRepository")),
            Map.entry("RenameActiveFestivalUseCase", Set.of("domain.FestivalRepository")),
            Map.entry("ReviewFestivalBandsUseCase", Set.of("application.FestivalBandCatalog")),
            Map.entry("ReviewFestivalCsvUseCase", Set.of("domain.BandRepository", "domain.FestivalLineupRepository", "domain.FestivalRepository", "domain.FoodOptionRepository", "domain.PerformanceRepository", "domain.StageDistanceRepository", "domain.StageRepository")),
            Map.entry("ReviewImportedBandLinksUseCase", Set.of("domain.BandRepository", "domain.FestivalLineupRepository", "domain.FestivalRepository")),
            Map.entry("SearchBandMetadataUseCase", Set.of("domain.BandRepository")),
            Map.entry("ShowBandDetailUseCase$EmptyFestivalRepository", Set.of("domain.FestivalRepository")),
            Map.entry("ShowBandDetailUseCase$EmptyPersonalRatingHistoryRepository", Set.of("domain.PersonalBandRatingHistoryRepository")),
            Map.entry("ShowBandDetailUseCase$EmptyRealRatingRepository", Set.of("domain.RealRatingRepository")),
            Map.entry("ShowBandDetailUseCase", Set.of("domain.BandRepository", "domain.FestivalRepository", "domain.PersonalBandRatingHistoryRepository", "domain.RatingRepository", "domain.RealRatingRepository")),
            Map.entry("ShowFestivalStartUseCase", Set.of("domain.FestivalRepository")),
            Map.entry("ViewArchivedFestivalHistoryUseCase$EmptyRealRatingRepository", Set.of("domain.RealRatingRepository")),
            Map.entry("ViewArchivedFestivalHistoryUseCase", Set.of("domain.FestivalLineupRepository", "domain.FestivalPlanningRatingRepository", "domain.FestivalRepository", "domain.PersonalBandRatingHistoryRepository", "domain.RealRatingRepository")),
            Map.entry("ViewBandRatingContextUseCase", Set.of("domain.BandRepository", "domain.FestivalAfterRatingRepository", "domain.FestivalLineupRepository", "domain.FestivalPlanningRatingRepository", "domain.FestivalRepository", "domain.PersonalBandRatingRepository")));

    private static List<ArchRule> contextRules(String root) {
        List<ArchRule> checks = new ArrayList<>();
        for (String owner : List.of("catalog", "preferences", "festival", "planning")) {
            String context = root + ".application." + owner;
            checks.add(classes().that().resideInAPackage(context + "..")
                    .should().onlyDependOnClassesThat(DescribedPredicate.describe(
                            "own implementation, published collaborators and owned storage ports",
                            target -> allowedContextDependency(root, owner, target.getName())))
                    .because(owner + " owns its business access; foreign internals and repositories are hidden"));
            checks.add(classes().that().resideInAPackage(context + ".internal..")
                    .should().onlyHaveDependentClassesThat(DescribedPredicate.describe(
                            "the owning context or explicit application assembly",
                            caller -> caller.getPackageName().startsWith(context + ".")
                                    || caller.getPackageName().equals(root + ".application.assembly")))
                    .because("legacy entry points and adapters must use public contracts, not implementations"));
        }
        checks.add(classes().that().resideInAPackage(root + ".application..")
                .should(new ArchCondition<JavaClass>("keep legacy storage access limited to reviewed caller/port pairs") {
                    @Override public void check(JavaClass caller, ConditionEvents events) {
                        String prefix = root + ".application.";
                        String relative = caller.getName().substring(prefix.length());
                        boolean owned = List.of("catalog.", "preferences.", "festival.", "planning.", "assembly.")
                                .stream().anyMatch(relative::startsWith);
                        if (owned) return;
                        for (var dependency : caller.getDirectDependenciesFromSelf()) {
                            String target = dependency.getTargetClass().getName();
                            if (isStorageType(root, target)
                                    && !LEGACY_STORAGE_ACCESS.getOrDefault(relative, Set.of())
                                            .contains(target.substring(root.length() + 1))) {
                                events.add(SimpleConditionEvent.violated(caller,
                                        dependency.getDescription() + " introduces unreviewed legacy storage access"));
                            }
                        }
                    }
                }).because("new application clients must use context APIs instead of inheriting a blanket legacy exemption"));
        return checks;
    }

    private static boolean isStorageType(String root, String target) {
        if (!target.startsWith(root + ".")) return false;
        String relative = target.substring(root.length() + 1);
        if (relative.contains("$")) return false;
        return (relative.startsWith("domain.") && relative.endsWith("Repository"))
                || (relative.startsWith("application.") && relative.endsWith("Gateway"))
                || Set.of("application.FestivalBandCatalog", "application.ActiveFestivalRatingRepository",
                        "application.ActiveFestivalAfterRatingRepository", "application.FestivalPlanningRatingView",
                        "application.FestivalAfterRatingView").contains(relative);
    }

    private static boolean allowedContextDependency(String root, String owner, String target) {
        String application = root + ".application.";
        // This existing immutable result is public data, not access to its enclosing catalog port.
        if (target.equals(application + "FestivalBandCatalog$Snapshot"))
            return owner.equals("catalog") || owner.equals("festival");
        String top = target.contains("$") ? target.substring(0, target.indexOf('$')) : target;
        String simple = top.substring(top.lastIndexOf('.') + 1);
        if (top.startsWith(root + ".domain.")) {
            String repositoryOwner = switch (simple) {
                case "BandRepository" -> "catalog";
                case "PersonalBandRatingRepository" -> "preferences";
                case "FestivalRepository", "FestivalLineupRepository", "FestivalPlanningRatingRepository",
                     "FestivalAfterRatingRepository", "PersonalBandRatingHistoryRepository",
                     "RatingCorrectionRepository", "RealRatingRepository", "PerformanceRepository",
                     "RatingRepository", "StageDistanceRepository", "StageRepository",
                     "FoodOptionRepository" -> "festival";
                default -> simple.endsWith("Repository") ? "unassigned" : "";
            };
            return repositoryOwner.isEmpty() || repositoryOwner.equals(owner);
        }
        if (!top.startsWith(application)) return true; // Layer checks still enforce inward/JDK dependencies.
        if (top.startsWith(application + owner + ".")) return true;
        Map<String,Set<String>> collaborators = Map.of(
                "catalog", Set.of(), "preferences", Set.of(),
                "festival", Set.of("catalog", "preferences"), "planning", Set.of("festival"));
        for (String other : collaborators.get(owner)) {
            if (top.startsWith(application + other + ".api.")) return true;
        }
        if (Set.of("ImportInitialBandListResult", "AddFestivalResult", "FestivalStartState",
                "PersonRatingStars", "SharedSchedule", "SharedScheduleStatus", "ScheduleDay",
                "TimelineSlot", "ScheduleDecisionCandidate").contains(simple)
                && top.equals(application + simple)) return true;
        return switch (simple) {
            case "FestivalBandCatalog" -> owner.equals("catalog");
            case "FestivalCreationGateway", "FestivalArchiveGateway", "ArchivedRatingCorrectionGateway" -> owner.equals("festival");
            default -> false;
        };
    }

    private static JavaClasses importCompleteMainOutputs(List<Path> paths) throws Exception {
        assertFalse(paths.isEmpty(), "No main output directories configured");
        Set<String> expected = new java.util.HashSet<>();
        for (Path path : paths) {
            assertTrue(Files.isDirectory(path), "Missing compiled main directory: " + path);
            try (var files = Files.walk(path)) {
                Set<String> names = files.filter(p -> p.toString().endsWith(".class"))
                        .map(path::relativize).map(Path::toString)
                        .map(p -> p.substring(0, p.length() - 6).replace(File.separatorChar, '.'))
                        .collect(Collectors.toSet());
                assertFalse(names.isEmpty(), "Empty compiled main directory: " + path);
                assertTrue(java.util.Collections.disjoint(expected, names), "Duplicate class across outputs: " + path);
                expected.addAll(names);
            }
        }
        JavaClasses imported = new ClassFileImporter().importPaths(paths);
        assertEquals(expected, imported.stream().map(c -> c.getName()).collect(Collectors.toSet()),
                "ArchUnit must import every main class, including nested classes");
        return imported;
    }

    private static JavaClasses compileFixtures(Path work, Map<String, String> sources) throws Exception {
        Path output = Files.createDirectories(work.resolve("classes"));
        List<String> arguments = new ArrayList<>(List.of("--release", "17", "-d", output.toString()));
        for (var entry : sources.entrySet()) {
            String name = entry.getKey();
            int slash = name.lastIndexOf('/');
            String packageName = slash < 0 ? "fixture" : "fixture." + name.substring(0, slash).replace('/', '.');
            Path source = work.resolve("src").resolve(name + ".java");
            Files.createDirectories(source.getParent());
            Files.writeString(source, "package " + packageName + ";\n" + entry.getValue());
            arguments.add(source.toString());
        }
        var compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Architecture fixture tests require a JDK");
        assertEquals(0, compiler.run(null, null, null, arguments.toArray(String[]::new)), "Fixture compilation failed");
        return new ClassFileImporter().importPath(output);
    }

    private static List<ArchRule> rules(String root) {
        String domain = root + ".domain..";
        String application = root + ".application..";
        String infrastructure = root + ".infrastructure..";
        var domainDependencies = com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage(
                domain, "java.lang..", "java.util..", "java.time..", "java.math..", "java.text..");
        var applicationDependencies = domainDependencies.or(
                com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage(application))
                .or(DescribedPredicate.describe("URI value or IOException port failure", c ->
                        c.getName().equals("java.net.URI") || c.getName().equals("java.io.IOException")));
        return List.of(
                classes().that().resideInAPackage(domain).should().onlyDependOnClassesThat(domainDependencies)
                        .because("domain policy must remain independent of adapters and frameworks"),
                classes().that().resideInAPackage(application).should().onlyDependOnClassesThat(applicationDependencies)
                        .because("use cases depend on domain and JDK values, not adapter mechanisms"),
                classes().that().resideInAPackage(infrastructure).should().onlyDependOnClassesThat(
                        DescribedPredicate.describe("JVM adapters, inner layers or non-Android external libraries", c -> {
                            String name = c.getPackageName();
                            boolean projectClass = name.equals(root) || name.startsWith(root + ".");
                            boolean jvmLayer = List.of("domain", "application", "infrastructure").stream()
                                    .anyMatch(layer -> name.equals(root + "." + layer) || name.startsWith(root + "." + layer + "."));
                            return (!projectClass || jvmLayer) && !name.equals("android") && !name.startsWith("android.")
                                    && !name.equals("androidx") && !name.startsWith("androidx.");
                        })).because("JVM adapters must not depend on Android UI or Room"),
                slices().matching(root + ".(*)..").should().beFreeOfCycles()
                        .because("dependencies between JVM layers must be acyclic"));
    }
}
