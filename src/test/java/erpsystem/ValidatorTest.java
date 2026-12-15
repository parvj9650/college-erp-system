package erpsystem;

import erpsystem.model.ClassTiming;
import erpsystem.security.Validator;
import erpsystem.ui.Dialogs;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.sql.SQLException;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {
    private static void refused(Executable check) {
        assertThrows(AppException.class, check);
    }

    @Test
    void textIsTrimmedAndLimited() throws Exception {
        assertEquals("CSE", Validator.text("Department", "  CSE ", 10));
        refused(() -> Validator.text("Name", "   ", 10));
        refused(() -> Validator.text("Name", null, 10));
        refused(() -> Validator.text("Name", "a".repeat(11), 10));
        refused(() -> Validator.text("Name", "<html><img src='http://example.com/x'>", 100));
    }

    @Test
    void numbersMustBeInRange() throws Exception {
        assertEquals(4, Validator.number("Credits", " 4 ", 1, 20));
        refused(() -> Validator.number("Credits", "0", 1, 20));
        refused(() -> Validator.number("Credits", "four", 1, 20));
        refused(() -> Validator.number("Credits", "99999999999", 1, 20));
    }

    @Test
    void contactDetailsAreChecked() throws Exception {
        assertEquals("a.b@example.com", Validator.email("a.b@example.com"));
        refused(() -> Validator.email("not-an-email"));
        refused(() -> Validator.email("a@b"));
        assertEquals("+910000000001", Validator.phone("+910000000001"));
        refused(() -> Validator.phone("12345"));
        refused(() -> Validator.phone("98765abcde"));
        assertEquals("new.user_1", Validator.username("new.user_1"));
        refused(() -> Validator.username("ab"));
        refused(() -> Validator.username("two words"));
    }

    @Test
    void timesAreChecked() throws Exception {
        assertEquals(LocalTime.of(9, 0), Validator.time("Start", "9:00"));
        refused(() -> Validator.time("Start", "25:00"));
        refused(() -> Validator.time("Start", "9am"));
        refused(() -> ClassTiming.fromForm("Monday", "10:00", "10:00", "A-1"));
        refused(() -> ClassTiming.fromForm("Someday", "10:00", "11:00", "A-1"));
    }

    @Test
    void databaseDetailsNeverReachTheScreen() {
        assertEquals("shown as it is", Dialogs.messageFor(new AppException("shown as it is")));
        assertTrue(Dialogs.messageFor(new SQLException("link failure at 10.0.0.5", "08S01"))
                .startsWith("Cannot connect to the database"));
        assertEquals("Something went wrong. Please try again.",
                Dialogs.messageFor(new SQLException("secret table details", "HY000")));
    }
}
