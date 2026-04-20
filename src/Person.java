public abstract class Person {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;

    protected Person(String id, String firstName, String lastName, String email, String phone, String address) {
        setId(id);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
        setAddress(address);
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) {
        String cleanId = InputValidator.requireNonBlank(id, "Student ID").toUpperCase();
        if (!cleanId.matches("[A-Z0-9_-]{3,20}")) {
            throw new IllegalArgumentException("Student ID must contain 3-20 letters, numbers, underscores, or hyphens.");
        }
        this.id = cleanId;
    }

    public String getFirstName() {
        return firstName;
    }

    public final void setFirstName(String firstName) {
        this.firstName = InputValidator.requireNonBlank(firstName, "First name");
    }

    public String getLastName() {
        return lastName;
    }

    public final void setLastName(String lastName) {
        this.lastName = InputValidator.requireNonBlank(lastName, "Last name");
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        this.email = InputValidator.requireEmail(email);
    }

    public String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) {
        this.phone = InputValidator.requirePhone(phone, "Phone");
    }

    public String getAddress() {
        return address;
    }

    public final void setAddress(String address) {
        this.address = InputValidator.requireNonBlank(address, "Address");
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public abstract String getRoleName();

    public String toDisplayRow() {
        return String.format("%-10s %-22s %-12s %-28s %-16s", id, getFullName(), getRoleName(), email, phone);
    }

    public String toDetailedString() {
        return """
                ID: %s
                Name: %s
                Role: %s
                Email: %s
                Phone: %s
                Address: %s
                """.formatted(id, getFullName(), getRoleName(), email, phone, address);
    }
}
