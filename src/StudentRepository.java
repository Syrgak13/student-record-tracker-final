import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StudentRepository {
    private final Path dataFile;
    private final List<Student> students = new ArrayList<>();

    public StudentRepository(Path dataFile) {
        this.dataFile = dataFile;
    }

    public Path getDataFile() {
        return dataFile;
    }

    public void load() throws IOException {
        ensureDataFileExists();
        ReadResult readResult = readStudents(dataFile, FileFormat.CSV);
        students.clear();
        students.addAll(readResult.students());
        sortStudents();
    }

    public List<Student> findAll() {
        return List.copyOf(students);
    }

    public Optional<Student> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }

        String normalizedId = id.trim().toUpperCase();
        return students.stream()
                .filter(student -> student.getId().equalsIgnoreCase(normalizedId))
                .findFirst();
    }

    public String generateNextId() {
        int nextNumber = students.stream()
                .map(Student::getId)
                .filter(id -> id.matches("STU-\\d{4}"))
                .mapToInt(id -> Integer.parseInt(id.substring(4)))
                .max()
                .orElse(0) + 1;
        return "STU-%04d".formatted(nextNumber);
    }

    public void add(Student student) throws IOException {
        if (findById(student.getId()).isPresent()) {
            throw new IllegalArgumentException("A student with ID " + student.getId() + " already exists.");
        }
        students.add(student);
        sortStudents();
        save();
    }

    public void save() throws IOException {
        new CsvStudentExporter().export(students, dataFile);
    }

    public boolean delete(String id) throws IOException {
        boolean removed = students.removeIf(student -> student.getId().equalsIgnoreCase(id.trim()));
        if (removed) {
            save();
        }
        return removed;
    }

    public ImportResult importFrom(Path source, FileFormat format) throws IOException {
        if (!Files.exists(source)) {
            throw new IOException("Import file does not exist: " + source);
        }

        ReadResult readResult = readStudents(source, format);
        int added = 0;
        int updated = 0;

        for (Student importedStudent : readResult.students()) {
            Optional<Student> existingStudent = findById(importedStudent.getId());
            if (existingStudent.isPresent()) {
                int index = students.indexOf(existingStudent.get());
                students.set(index, importedStudent);
                updated++;
            } else {
                students.add(importedStudent);
                added++;
            }
        }

        sortStudents();
        save();
        return new ImportResult(added, updated, readResult.skipped());
    }

    public void exportTo(Path destination, FileFormat format) throws IOException {
        StudentExporter exporter = switch (format) {
            case CSV -> new CsvStudentExporter();
            case JSON -> new JsonStudentExporter();
        };
        exporter.export(findAll(), destination);
    }

    private void ensureDataFileExists() throws IOException {
        Path parent = dataFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(dataFile)) {
            save();
        }
    }

    private void sortStudents() {
        students.sort(Comparator.comparing(Student::getId));
    }

    private ReadResult readStudents(Path source, FileFormat format) throws IOException {
        return switch (format) {
            case CSV -> readStudentsFromCsv(source);
            case JSON -> readStudentsFromJson(source);
        };
    }

    private ReadResult readStudentsFromCsv(Path source) throws IOException {
        List<String> lines = Files.readAllLines(source, StandardCharsets.UTF_8);
        List<Student> parsedStudents = new ArrayList<>();
        int skipped = 0;
        int startIndex = 0;
        List<String> header = StudentFileMapper.CSV_HEADER;

        if (!lines.isEmpty()) {
            List<String> firstRow = CsvUtil.parseLine(lines.getFirst());
            if (!firstRow.isEmpty() && StudentFileMapper.normalizeKey(firstRow.getFirst()).equals("id")) {
                header = firstRow.stream().map(StudentFileMapper::normalizeKey).toList();
                startIndex = 1;
            }
        }

        for (int index = startIndex; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                continue;
            }
            try {
                Map<String, String> values = StudentFileMapper.mapCsvRow(header, CsvUtil.parseLine(line));
                parsedStudents.add(StudentFileMapper.fromMap(values));
            } catch (IllegalArgumentException exception) {
                skipped++;
            }
        }

        return new ReadResult(parsedStudents, skipped);
    }

    private ReadResult readStudentsFromJson(Path source) throws IOException {
        String json = Files.readString(source, StandardCharsets.UTF_8);
        List<Map<String, String>> values = JsonUtil.parseArrayOfObjects(json);
        List<Student> parsedStudents = new ArrayList<>();
        int skipped = 0;

        for (Map<String, String> row : values) {
            Map<String, String> normalizedRow = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : row.entrySet()) {
                normalizedRow.put(StudentFileMapper.normalizeKey(entry.getKey()), entry.getValue());
            }
            try {
                parsedStudents.add(StudentFileMapper.fromMap(normalizedRow));
            } catch (IllegalArgumentException exception) {
                skipped++;
            }
        }

        return new ReadResult(parsedStudents, skipped);
    }

    private record ReadResult(List<Student> students, int skipped) {
    }
}
