import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        StudentRepository repository = new StudentRepository(resolveDataFile());
        StudentTrackerApp app = new StudentTrackerApp(repository);
        app.start();
    }

    private static Path resolveDataFile() {
        String configuredFile = System.getProperty("student.data.file");
        if (configuredFile == null || configuredFile.isBlank()) {
            configuredFile = System.getenv("STUDENT_TRACKER_DATA_FILE");
        }

        if (configuredFile == null || configuredFile.isBlank()) {
            return Path.of("data", "students.csv");
        }

        return Path.of(configuredFile);
    }
}
