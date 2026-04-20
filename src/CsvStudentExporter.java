import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvStudentExporter implements StudentExporter {
    @Override
    public void export(List<Student> students, Path destination) throws IOException {
        Path parent = destination.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write(CsvUtil.toCsvLine(StudentFileMapper.CSV_HEADER));
            writer.newLine();
            for (Student student : students) {
                writer.write(CsvUtil.toCsvLine(StudentFileMapper.toCsvRecord(student)));
                writer.newLine();
            }
        }
    }
}
