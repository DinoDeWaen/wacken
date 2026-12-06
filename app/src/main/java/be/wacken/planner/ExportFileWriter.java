package be.wacken.planner;
import java.io.*;
import java.nio.charset.StandardCharsets;
/** Each granted URI addresses an immutable export, never a later member's file. */
final class ExportFileWriter {
    private ExportFileWriter(){}
    static File write(File cache,String name,String csv)throws IOException {
        File directory=new File(new File(cache,"exports"),java.util.UUID.randomUUID().toString());
        if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Export directory could not be created.");
        File file=new File(directory,name);
        try(FileOutputStream output=new FileOutputStream(file)){output.write(csv.getBytes(StandardCharsets.UTF_8));}
        return file;
    }
}
