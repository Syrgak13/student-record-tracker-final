import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class StudentFileMapper {
    public static final List<String> CSV_HEADER = List.of(
            "id",
            "first_name",
            "last_name",
            "email",
            "phone",
            "address",
            "date_of_birth",
            "grade_level",
            "class_group",
            "gpa",
            "attendance_percentage",
            "guardian_name",
            "guardian_phone",
            "notes"
    );

    private StudentFileMapper() {
    }

    public static List<String> toCsvRecord(Student student) {
        return List.of(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getPhone(),
                student.getAddress(),
                student.getDateOfBirth(),
                student.getGradeLevel(),
                student.getClassGroup(),
                String.format(Locale.US, "%.2f", student.getGpa()),
                String.format(Locale.US, "%.1f", student.getAttendancePercentage()),
                student.getGuardianName(),
                student.getGuardianPhone(),
                student.getNotes()
        );
    }

    public static Map<String, String> toMap(Student student) {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> record = toCsvRecord(student);
        for (int index = 0; index < CSV_HEADER.size(); index++) {
            values.put(CSV_HEADER.get(index), record.get(index));
        }
        return values;
    }

    public static Student fromMap(Map<String, String> values) {
        return new Student(
                require(values, "id"),
                require(values, "first_name"),
                require(values, "last_name"),
                require(values, "email"),
                require(values, "phone"),
                require(values, "address"),
                require(values, "date_of_birth"),
                require(values, "grade_level"),
                require(values, "class_group"),
                parseDouble(require(values, "gpa"), "GPA"),
                parseDouble(require(values, "attendance_percentage"), "Attendance percentage"),
                require(values, "guardian_name"),
                require(values, "guardian_phone"),
                values.getOrDefault("notes", "")
        );
    }

    public static Map<String, String> mapCsvRow(List<String> header, List<String> row) {
        Map<String, String> values = new LinkedHashMap<>();
        for (int index = 0; index < header.size(); index++) {
            String key = normalizeKey(header.get(index));
            String value = index < row.size() ? row.get(index) : "";
            values.put(key, value);
        }
        return values;
    }

    public static String normalizeKey(String key) {
        return key == null ? "" : key.trim().toLowerCase(Locale.ROOT).replace(" ", "_");
    }

    private static String require(Map<String, String> values, String key) {
        String value = values.get(key);
        return InputValidator.requireNonBlank(value, key.replace("_", " "));
    }

    private static double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }
}
