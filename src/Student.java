import java.util.Locale;

public class Student extends Person {
    private String dateOfBirth;
    private String gradeLevel;
    private String classGroup;
    private double gpa;
    private double attendancePercentage;
    private String guardianName;
    private String guardianPhone;
    private String notes;

    public Student(String id, String firstName, String lastName, String email, String phone, String address,
                   String dateOfBirth, String gradeLevel, String classGroup, double gpa,
                   double attendancePercentage, String guardianName, String guardianPhone, String notes) {
        super(id, firstName, lastName, email, phone, address);
        setDateOfBirth(dateOfBirth);
        setGradeLevel(gradeLevel);
        setClassGroup(classGroup);
        setGpa(gpa);
        setAttendancePercentage(attendancePercentage);
        setGuardianName(guardianName);
        setGuardianPhone(guardianPhone);
        setNotes(notes);
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public final void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = InputValidator.requireIsoDate(dateOfBirth, "Date of birth");
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public final void setGradeLevel(String gradeLevel) {
        this.gradeLevel = InputValidator.requireNonBlank(gradeLevel, "Grade level");
    }

    public String getClassGroup() {
        return classGroup;
    }

    public final void setClassGroup(String classGroup) {
        this.classGroup = InputValidator.requireNonBlank(classGroup, "Class/group");
    }

    public double getGpa() {
        return gpa;
    }

    public final void setGpa(double gpa) {
        this.gpa = InputValidator.requireRange(gpa, 0.0, 4.0, "GPA");
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }

    public final void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = InputValidator.requireRange(attendancePercentage, 0.0, 100.0, "Attendance percentage");
    }

    public String getGuardianName() {
        return guardianName;
    }

    public final void setGuardianName(String guardianName) {
        this.guardianName = InputValidator.requireNonBlank(guardianName, "Guardian name");
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public final void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = InputValidator.requirePhone(guardianPhone, "Guardian phone");
    }

    public String getNotes() {
        return notes;
    }

    public final void setNotes(String notes) {
        this.notes = InputValidator.optional(notes);
    }

    @Override
    public String getRoleName() {
        return "Student";
    }

    public String getAcademicStanding() {
        if (gpa >= 3.50 && attendancePercentage >= 90.0) {
            return "Excellent";
        }
        if (gpa >= 2.50 && attendancePercentage >= 75.0) {
            return "Good";
        }
        return "Needs support";
    }

    @Override
    public String toDisplayRow() {
        String attendanceText = String.format(Locale.US, "%.1f%%", attendancePercentage);
        return String.format(Locale.US, "%-10s %-22s %-8s %-12s %-7.2f %-9s %-14s",
                getId(), getFullName(), gradeLevel, classGroup, gpa, attendanceText, getAcademicStanding());
    }

    @Override
    public String toDetailedString() {
        return """
                ID: %s
                Name: %s
                Email: %s
                Phone: %s
                Address: %s
                Date of birth: %s
                Grade level: %s
                Class/group: %s
                GPA: %.2f
                Attendance: %.1f%%
                Academic standing: %s
                Guardian: %s
                Guardian phone: %s
                Notes: %s
                """.formatted(getId(), getFullName(), getEmail(), getPhone(), getAddress(), dateOfBirth,
                gradeLevel, classGroup, gpa, attendancePercentage, getAcademicStanding(), guardianName,
                guardianPhone, notes.isBlank() ? "None" : notes);
    }
}
