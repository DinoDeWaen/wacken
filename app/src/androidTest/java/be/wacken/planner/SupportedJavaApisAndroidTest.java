package be.wacken.planner;

import androidx.test.platform.app.InstrumentationRegistry;
import be.wacken.planner.domain.*;
import be.wacken.planner.infrastructure.FileBackedBandRepository;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public final class SupportedJavaApisAndroidTest {
    @Test public void appAndInstrumentationShareJava8DesugaredHelpers() throws Exception {
        assertEquals(Optional.of("PRESENT"),Optional.of("present").map(String::toUpperCase).filter("PRESENT"::equals));
        Map<String,String> values=new HashMap<>();
        assertEquals("value",values.computeIfAbsent("key",ignored->"value"));
        java.util.concurrent.ConcurrentMap<String,String> concurrentValues=new java.util.concurrent.ConcurrentHashMap<>();
        assertEquals("value",concurrentValues.computeIfAbsent("key",ignored->"value"));
        Map<String,String> synchronizedValues=Collections.synchronizedMap(new HashMap<>());
        synchronizedValues.put("key","value");
        assertEquals("value",synchronizedValues.get("key"));
        assertEquals(Map.of("key","value"),Map.of("key","value").entrySet().stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey,Map.Entry::getValue)));
        assertEquals(List.of("A","b"),List.of("b","A").stream().sorted(Comparator.comparing((String value)->value,String.CASE_INSENSITIVE_ORDER).thenComparing(value->value,String.CASE_INSENSITIVE_ORDER)).collect(java.util.stream.Collectors.toList()));
        assertEquals(List.of("B","a","bb"),List.of("bb","a","B").stream().sorted(Comparator.comparingInt(String::length).thenComparing(value->value)).collect(java.util.stream.Collectors.toList()));
        assertEquals(List.of("a","b","aa"),List.of("b","aa","a").stream().sorted(Comparator.comparingInt(String::length).thenComparingInt(value->value.charAt(0))).collect(java.util.stream.Collectors.toList()));
        assertEquals(List.of("b","A"),List.of("A","b").stream().sorted(Comparator.comparing((String value)->value,String.CASE_INSENSITIVE_ORDER).reversed()).collect(java.util.stream.Collectors.toList()));
        assertEquals(Optional.of("fallback"),Optional.<String>empty().or(()->Optional.of("fallback")));
        assertEquals("fallback",Optional.<String>empty().orElseGet(()->"fallback"));
        try { Optional.<String>empty().orElseThrow(IllegalStateException::new); fail("Expected empty Optional to throw"); }
        catch(IllegalStateException expected) { assertNotNull(expected); }
        assertEquals(Optional.of("present!"),Optional.of("present").flatMap(value->Optional.of(value+"!")));
        assertEquals(List.of("present"),Optional.of("present").stream().collect(java.util.stream.Collectors.toList()));
        String encoded=java.util.Base64.getUrlEncoder().withoutPadding().encodeToString("value".getBytes(StandardCharsets.UTF_8));
        assertEquals("value",new String(java.util.Base64.getUrlDecoder().decode(encoded),StandardCharsets.UTF_8));
        List<String> presentValues=new ArrayList<>();
        Optional.of("present").ifPresent(presentValues::add);
        assertEquals(List.of("present"),presentValues);
        Optional.<String>empty().ifPresentOrElse(presentValues::add,()->presentValues.add("empty"));
        assertEquals(List.of("present","empty"),presentValues);
        assertEquals(new TreeSet<>(List.of("A","b")),List.of("A","b").stream().collect(java.util.stream.Collectors.toCollection(TreeSet::new)));
        assertEquals(List.of("A","B"),List.of("a","b").stream().collect(java.util.stream.Collectors.mapping(String::toUpperCase,java.util.stream.Collectors.toList())));
        assertEquals(Map.of("a",List.of("a","a"),"b",List.of("b")),List.of("a","b","a").stream().collect(java.util.stream.Collectors.groupingBy(value->value,LinkedHashMap::new,java.util.stream.Collectors.toList())));
        assertEquals(Map.of("a",List.of("a","a"),"b",List.of("b")),List.of("a","b","a").stream().collect(java.util.stream.Collectors.groupingBy(value->value,java.util.stream.Collectors.toList())));
        assertEquals(new HashSet<>(List.of("a","b")),List.of("a","b").stream().collect(java.util.stream.Collectors.toSet()));
        assertEquals(Long.valueOf(2),List.of("a","b").stream().collect(java.util.stream.Collectors.counting()));
        assertEquals("2026-01-02",java.time.LocalDate.of(2026,1,2).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        assertEquals("Friday 2026-01-02",java.time.LocalDate.of(2026,1,2).format(java.time.format.DateTimeFormatter.ofPattern("EEEE yyyy-MM-dd",Locale.ENGLISH)));
        assertTrue(java.time.LocalDate.of(2026,1,2).isAfter(java.time.LocalDate.of(2026,1,1)));
        assertEquals(java.time.LocalDate.of(2026,1,2),java.time.LocalDate.parse("2026-01-02"));
        assertTrue(java.time.LocalDateTime.of(2026,1,2,2,0).isAfter(java.time.LocalDateTime.of(2026,1,2,1,0)));
        assertEquals(java.time.LocalDateTime.of(2026,1,2,14,30),java.time.LocalDateTime.parse("2026-01-02T14:30"));
        assertEquals("14:30",java.time.LocalDateTime.of(2026,1,2,14,30).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
        java.time.LocalDateTime localTime=java.time.LocalDateTime.of(2026,1,2,14,30);
        assertEquals(java.time.LocalDateTime.of(2026,1,2,14,40),localTime.plus(java.time.Duration.ofMinutes(10)));
        assertEquals(java.time.LocalDateTime.of(2026,1,2,14,20),localTime.minus(java.time.Duration.ofMinutes(10)));
        assertEquals(java.time.Duration.ofSeconds(1800),java.time.Duration.ofMinutes(30));
        assertEquals(60,java.time.Duration.between(java.time.LocalTime.of(1,0),java.time.LocalTime.of(2,0)).toMinutes());
        assertEquals(java.time.Duration.ofMinutes(15),java.time.Duration.ofMinutes(30).dividedBy(2));
        assertEquals(42L,java.util.OptionalLong.of(42L).orElseThrow());
        assertTrue(java.time.LocalTime.of(1,0).isBefore(java.time.LocalTime.of(2,0)));
        assertEquals(2,java.util.stream.IntStream.of(1,2).max().orElse(0));
        assertTrue(java.util.Objects.nonNull("value"));
        assertFalse(java.util.Objects.nonNull(null));
        assertEquals(1L,Arrays.asList("value",null).stream().filter(java.util.Objects::nonNull).count());
        java.nio.file.Path apiDirectory=Files.createTempDirectory(InstrumentationRegistry.getInstrumentation().getTargetContext().getFilesDir().toPath(),"api check ");
        try {
            java.nio.file.Path nested=apiDirectory.resolve("created");Files.createDirectories(nested);assertTrue(Files.isDirectory(nested));
            java.nio.file.Path apiFile=apiDirectory.resolve("lines.txt");Files.write(apiFile,List.of("value"),StandardCharsets.UTF_8);
            assertFalse(Files.notExists(apiFile));
            assertEquals(List.of("value"),Files.readAllLines(apiFile,StandardCharsets.UTF_8));
            assertEquals("value\n",new String(Files.readAllBytes(apiFile),StandardCharsets.UTF_8));
            java.nio.file.Path copiedFile=apiDirectory.resolve("copy.txt");Files.copy(apiFile,copiedFile,StandardCopyOption.REPLACE_EXISTING);
            assertEquals("value\n",new String(Files.readAllBytes(copiedFile),StandardCharsets.UTF_8));
        }
        finally { deleteRecursively(apiDirectory.toFile()); }
    }
    @Test public void appPrivateTsvStorageRoundTripsMetadataWithoutChangingExistingHistory() throws Exception {
        var context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        Path root=Files.createTempDirectory(context.getFilesDir().toPath(),"compatibility ü ");
        try {
            Path history=root.resolve("personal-history.tsv");Files.write(history,"member\tBjörk\t4".getBytes(StandardCharsets.UTF_8));
            var repository=new FileBackedBandRepository(root);
            Band band=new Band("Björk & 雪",Optional.of("Original biography"),Optional.empty(),Optional.empty(),Optional.empty());
            repository.save(band);
            assertEquals(Optional.of(band),new FileBackedBandRepository(root).findByName(band.name()));
            assertEquals("member\tBjörk\t4",new String(Files.readAllBytes(history),StandardCharsets.UTF_8));
        } finally {
            deleteRecursively(root.toFile());
        }
    }
    private static void deleteRecursively(java.io.File file) {
        java.io.File[] children=file.listFiles();
        if(children!=null)for(java.io.File child:children)deleteRecursively(child);
        if(file.exists()&&!file.delete())throw new AssertionError("Could not delete test file: "+file);
    }
    @Test public void actualMusicLookupUsesCompatibleUtf8QueryEncoding() throws Exception {
        List<String> requests=new ArrayList<>();
        var provider=new YouTubeMetadataProvider("key&+",path->{requests.add(path);return "{\"items\":[]}";});
        assertTrue(provider.search("Björk & 雪/+?").isEmpty());
        assertEquals(List.of("/search?part=snippet&q=Bj%C3%B6rk+%26+%E9%9B%AA%2F%2B%3F&type=channel&maxResults=5&key=key%26%2B"),requests);
    }
}
