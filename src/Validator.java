import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Checks the text typed in the form and converts it to real values. */
public class Validator {
    // STRICT means impossible dates such as 2027-02-45 are rejected.
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static LocalDate parseDate(String value) throws ValidationException {
        try {
            LocalDate date = LocalDate.parse(value.trim(), DATE_FORMAT);
            if (date.isBefore(LocalDate.now())) {
                throw new ValidationException("Exam date cannot be in the past.");
            }
            return date;
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid date '" + value + "'. Use a real date like 2026-12-20.");
        }
    }

    public static LocalTime parseTime(String value, String fieldName) throws ValidationException {
        try {
            return LocalTime.parse(value.trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid " + fieldName + " '" + value + "'. Use HH:mm like 09:30.");
        }
    }

    public static int parseStudentCount(String value) throws ValidationException {
        try {
            int count = Integer.parseInt(value.trim());
            if (count < 1 || count > 500) throw new NumberFormatException();
            return count;
        } catch (NumberFormatException e) {
            throw new ValidationException("Number of students must be a whole number from 1 to 500.");
        }
    }
}
