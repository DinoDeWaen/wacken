package be.wacken.planner;
import java.nio.file.*;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;
public final class ExportFileWriterTest {
    @Test public void anEarlierGrantedExportPathCannotExposeAnotherMembersLaterExport()throws Exception{
        Path cache=Files.createTempDirectory("wacken-export-test-");
        File a=ExportFileWriter.write(cache.toFile(),"ratings.csv","member A");
        File b=ExportFileWriter.write(cache.toFile(),"ratings.csv","member B");
        assertNotEquals(a.getCanonicalPath(),b.getCanonicalPath());
        assertEquals("ratings.csv",a.getName());assertEquals("ratings.csv",b.getName());
        assertEquals("member A",new String(Files.readAllBytes(a.toPath()),java.nio.charset.StandardCharsets.UTF_8));assertEquals("member B",new String(Files.readAllBytes(b.toPath()),java.nio.charset.StandardCharsets.UTF_8));
        assertTrue(a.toPath().startsWith(cache.resolve("exports")));assertTrue(b.toPath().startsWith(cache.resolve("exports")));
    }
}
