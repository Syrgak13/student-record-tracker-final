import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

public class StudentTrackerApp {
    private static final DateTimeFormatter SESSION_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final StudentRepository repository;
    private final Scanner scanner;

    public StudentTrackerApp(StudentRepository repository) {
        this.repository = repository;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        try {
            repository.load();
            System.out.println("Student Record Tracker");
            System.out.println("Session time: " + LocalDateTime.now().format(SESSION_FORMAT));
            System.out.println("Data file: " + repository.getDataFile());
            System.out.println("Loaded records: " + repository.findAll().size());
        } catch (IOException exception) {
            System.out.println("Could not load student data: " + exception.getMessage());
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option");
            try {
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> viewAllStudents();
                    case "3" -> searchStudent();
                    case "4" -> updateStudent();
                    case "5" -> deleteStudent();
                    case "6" -> importStudents();
                    case "7" -> exportStudents();
                    case "8" -> saveNow();
                    case "0" -> running = exitApplication();
                    default -> System.out.println("Invalid menu option. Please choose 0-8.");
                }
            } catch (IOException exception) {
                System.out.println("File error: " + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                System.out.println("Input error: " + exception.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Main Menu =====");
        System.out.println("1. Add student record");
        System.out.println("2. View all student records");
        System.out.println("3. Search student by ID");
        System.out.println("4. Update student record");
        System.out.println("5. Delete student record");
        System.out.println("6. Import records from CSV/JSON");
        System.out.println("7. Export records to CSV/JSON");
        System.out.println("8. Save records");
        System.out.println("0. Exit");
    }

    private void addStudent() throws IOException {
        System.out.println();
        System.out.println("Add Student Record");
        String id = repository.generateNextId();
        System.out.println("Generated ID: " + id);

        Student student = new Student(
                id,
                askRequired("First name"),
                askRequired("Last name"),
                askEmail("Email"),
                askPhone("Phone"),
                askRequired("Address"),
                askDate("Date of birth (YYYY-MM-DD)"),
                askRequired("Grade level"),
                askRequired("Class/group"),
                askDouble("GPA (0.0 - 4.0)", 0.0, 4.0),
                askDouble("Attendance percentage (0 - 100)", 0.0, 100.0),
                askRequired("Guardian name"),
                askPhone("Guardian phone"),
                prompt("Notes (optional)")
        );

        repository.add(student);
        System.out.println("Student record created and saved.");
    }

    private void viewAllStudents() {
        List<Student> students = repository.findAll();
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.println();
        System.out.println("Student Records");
        System.out.println(String.format("%-10s %-22s %-8s %-12s %-7s %-9s %-14s", "ID", "Name", "Grade", "Class", "GPA", "Attend", "Standing"));
        System.out.println("-".repeat(92));

        List<Person> people = new ArrayList<>(students);
        for (Person person : people) {
            System.out.println(person.toDisplayRow());
        }
    }

    private void searchStudent() {
        Student student = askExistingStudent("Student ID to search");
        if (student != null) {
            System.out.println();
            System.out.println(student.toDetailedString());
        }
    }

    private void updateStudent() throws IOException {
        Student student = askExistingStudent("Student ID to update");
        if (student == null) {
            return;
        }

        System.out.println("Press Enter to keep the current value.");
        String firstName = askWithDefault("First name", student.getFirstName(), value -> InputValidator.requireNonBlank(value, "First name"));
        String lastName = askWithDefault("Last name", student.getLastName(), value -> InputValidator.requireNonBlank(value, "Last name"));
        String email = askWithDefault("Email", student.getEmail(), InputValidator::requireEmail);
        String phone = askWithDefault("Phone", student.getPhone(), value -> InputValidator.requirePhone(value, "Phone"));
        String address = askWithDefault("Address", student.getAddress(), value -> InputValidator.requireNonBlank(value, "Address"));
        String dateOfBirth = askWithDefault("Date of birth", student.getDateOfBirth(), value -> InputValidator.requireIsoDate(value, "Date of birth"));
        String gradeLevel = askWithDefault("Grade level", student.getGradeLevel(), value -> InputValidator.requireNonBlank(value, "Grade level"));
        String classGroup = askWithDefault("Class/group", student.getClassGroup(), value -> InputValidator.requireNonBlank(value, "Class/group"));
        double gpa = askDoubleWithDefault("GPA", student.getGpa(), 0.0, 4.0);
        double attendance = askDoubleWithDefault("Attendance percentage", student.getAttendancePercentage(), 0.0, 100.0);
        String guardianName = askWithDefault("Guardian name", student.getGuardianName(), value -> InputValidator.requireNonBlank(value, "Guardian name"));
        String guardianPhone = askWithDefault("Guardian phone", student.getGuardianPhone(), value -> InputValidator.requirePhone(value, "Guardian phone"));
        String notes = askOptionalWithDefault("Notes", student.getNotes());

        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPhone(phone);
        student.setAddress(address);
        student.setDateOfBirth(dateOfBirth);
        student.setGradeLevel(gradeLevel);
        student.setClassGroup(classGroup);
        student.setGpa(gpa);
        student.setAttendancePercentage(attendance);
        student.setGuardianName(guardianName);
        student.setGuardianPhone(guardianPhone);
        student.setNotes(notes);

        repository.save();
        System.out.println("Student record updated and saved.");
    }

    private void deleteStudent() throws IOException {
        Student student = askExistingStudent("Student ID to delete");
        if (student == null) {
            return;
        }

        System.out.println(student.toDisplayRow());
        String answer = prompt("Delete this record? Type YES to confirm");
        if ("YES".equalsIgnoreCase(answer.trim())) {
            repository.delete(student.getId());
            System.out.println("Student record deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private void importStudents() throws IOException {
        Path source = Path.of(askRequired("Import file path"));
        FileFormat format = askFormat("Import format (csv/json, blank = use file extension)", FileFormat.fromPath(source));
        ImportResult result = repository.importFrom(source, format);
        System.out.println("Import finished. Added: " + result.getAdded() + ", updated: " + result.getUpdated() + ", skipped: " + result.getSkipped() + ".");
    }

    private void exportStudents() throws IOException {
        FileFormat format = askFormat("Export format (csv/json)", Optional.empty());
        Path defaultPath = Path.of("exports", "students_export." + format.getExtension());
        String destinationInput = prompt("Export file path (blank = " + defaultPath + ")");
        Path destination = destinationInput.isBlank() ? defaultPath : Path.of(destinationInput);
        repository.exportTo(destination, format);
        System.out.println("Export complete: " + destination);
    }

    private void saveNow() throws IOException {
        repository.save();
        System.out.println("Records saved to " + repository.getDataFile() + ".");
    }

    private boolean exitApplication() throws IOException {
        repository.save();
        System.out.println("Records saved. Goodbye.");
        return false;
    }

    private Student askExistingStudent(String label) {
        String id = askRequired(label);
        Optional<Student> student = repository.findById(id);
        if (student.isEmpty()) {
            System.out.println("No student found with ID " + id.trim().toUpperCase() + ".");
            return null;
        }
        return student.get();
    }

    private FileFormat askFormat(String label, Optional<FileFormat> defaultFormat) {
        while (true) {
            String value = prompt(label);
            if (value.isBlank() && defaultFormat.isPresent()) {
                return defaultFormat.get();
            }

            Optional<FileFormat> format = FileFormat.fromInput(value);
            if (format.isPresent()) {
                return format.get();
            }

            System.out.println("Please enter csv or json.");
        }
    }

    private String askRequired(String label) {
        while (true) {
            try {
                return InputValidator.requireNonBlank(prompt(label), label);
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private String askEmail(String label) {
        while (true) {
            try {
                return InputValidator.requireEmail(prompt(label));
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private String askPhone(String label) {
        while (true) {
            try {
                return InputValidator.requirePhone(prompt(label), label);
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private String askDate(String label) {
        while (true) {
            try {
                return InputValidator.requireIsoDate(prompt(label), label);
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private double askDouble(String label, double min, double max) {
        while (true) {
            String value = prompt(label);
            try {
                return InputValidator.requireRange(Double.parseDouble(value), min, max, label);
            } catch (NumberFormatException exception) {
                System.out.println(label + " must be a valid number.");
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private String askWithDefault(String label, String currentValue, Function<String, String> validator) {
        while (true) {
            String value = prompt(label + " [" + currentValue + "]");
            if (value.isBlank()) {
                return currentValue;
            }
            try {
                return validator.apply(value);
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private String askOptionalWithDefault(String label, String currentValue) {
        String value = prompt(label + " [" + (currentValue.isBlank() ? "none" : currentValue) + "]");
        return value.isBlank() ? currentValue : InputValidator.optional(value);
    }

    private double askDoubleWithDefault(String label, double currentValue, double min, double max) {
        while (true) {
            String value = prompt(label + " [" + currentValue + "]");
            if (value.isBlank()) {
                return currentValue;
            }
            try {
                return InputValidator.requireRange(Double.parseDouble(value), min, max, label);
            } catch (NumberFormatException exception) {
                System.out.println(label + " must be a valid number.");
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }
}
