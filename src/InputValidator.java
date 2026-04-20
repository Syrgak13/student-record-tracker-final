import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class InputValidator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+0-9()\\-\\s]+$");

    private InputValidator() {
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String optional(String value) {
        return value == null ? "" : value.trim();
    }

    public static String requireEmail(String email) {
        String cleanEmail = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Email must be in a valid format, for example name@example.com.");
        }
        return cleanEmail.toLowerCase();
    }

    public static String requirePhone(String phone, String fieldName) {
        String cleanPhone = requireNonBlank(phone, fieldName);
        String digitsOnly = cleanPhone.replaceAll("\\D", "");
        if (!PHONE_PATTERN.matcher(cleanPhone).matches() || digitsOnly.length() < 7 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException(fieldName + " must contain 7-15 digits and may include +, spaces, hyphens, or parentheses.");
        }
        return cleanPhone;
    }

    public static String requireIsoDate(String value, String fieldName) {
        String cleanDate = requireNonBlank(value, fieldName);
        try {
            LocalDate.parse(cleanDate);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(fieldName + " must use YYYY-MM-DD format.");
        }
        return cleanDate;
    }

    public static double requireRange(double value, double min, double max, String fieldName) {
        if (Double.isNaN(value) || value < min || value > max) {
            throw new IllegalArgumentException(fieldName + " must be between " + min + " and " + max + ".");
        }
        return value;
    }
}
