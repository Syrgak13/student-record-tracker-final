import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface StudentExporter {
    void export(List<Student> students, Path destination) throws IOException;
}
