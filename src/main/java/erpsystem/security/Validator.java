package erpsystem.security;

import erpsystem.AppException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Checks what people type before it reaches the database. */
public final class Validator {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("H:mm");

    private Validator() {
    }

    /** Required text, no longer than its database column. */
    public static String text(String label, String value, int maxLength) throws AppException {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new AppException(label + " is required.");
        }
        if (trimmed.length() > maxLength) {
            throw new AppException(label + " must be " + maxLength + " characters or fewer.");
        }
        // Swing treats text starting with <html> as a web page, so tags are not allowed.
        if (trimmed.contains("<") || trimmed.contains(">")) {
            throw new AppException(label + " must not contain < or >.");
        }
        return trimmed;
    }

    public static int number(String label, String value, int min, int max) throws AppException {
        String trimmed = text(label, value, 20);
        try {
            int number = Integer.parseInt(trimmed);
            if (number >= min && number <= max) {
                return number;
            }
        } catch (NumberFormatException notANumber) {
            // reported below
        }
        throw new AppException(label + " must be a whole number from " + min + " to " + max + ".");
    }

    public static String username(String value) throws AppException {
        String username = text("Username", value, 50);
        if (!username.matches("[A-Za-z0-9._-]{3,}")) {
            throw new AppException("Username needs at least 3 characters: letters, numbers, dot, dash or underscore.");
        }
        return username;
    }

    public static String email(String value) throws AppException {
        String email = text("Email", value, 100);
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new AppException("Enter a valid email address.");
        }
        return email;
    }

    public static String phone(String value) throws AppException {
        String phone = text("Phone", value, 15);
        if (!phone.matches("\\+?[0-9]{7,14}")) {
            throw new AppException("Enter a valid phone number, using digits only.");
        }
        return phone;
    }

    /** A 24-hour time such as 9:00 or 14:30. */
    public static LocalTime time(String label, String value) throws AppException {
        try {
            return LocalTime.parse(text(label, value, 5), TIME);
        } catch (DateTimeParseException badTime) {
            throw new AppException(label + " must be a 24-hour time such as 09:00 or 14:30.");
        }
    }
}
