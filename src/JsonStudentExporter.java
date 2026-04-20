import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class JsonStudentExporter implements StudentExporter {
    @Override
    public void export(List<Student> students, Path destination) throws IOException {
        Path parent = destination.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write("[");
            writer.newLine();

            for (int studentIndex = 0; studentIndex < students.size(); studentIndex++) {
                Map<String, String> values = StudentFileMapper.toMap(students.get(studentIndex));
                writer.write("  {");
                writer.newLine();

                int fieldIndex = 0;
                for (Map.Entry<String, String> entry : values.entrySet()) {
                    boolean numericField = entry.getKey().equals("gpa") || entry.getKey().equals("attendance_percentage");
                    writer.write("    " + JsonUtil.quote(entry.getKey()) + ": ");
                    writer.write(numericField ? entry.getValue() : JsonUtil.quote(entry.getValue()));
                    if (fieldIndex < values.size() - 1) {
                        writer.write(",");
                    }
                    writer.newLine();
                    fieldIndex++;
                }

                writer.write("  }");
                if (studentIndex < students.size() - 1) {
                    writer.write(",");
                }
                writer.newLine();
            }

            writer.write("]");
            writer.newLine();
        }
    }
}
