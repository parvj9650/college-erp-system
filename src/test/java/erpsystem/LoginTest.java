package erpsystem;

import erpsystem.database.UserDAO;
import erpsystem.model.UserAccount;
import erpsystem.security.LoginService;
import erpsystem.security.Passwords;
import erpsystem.security.Role;
import erpsystem.security.UserSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest extends TestDatabase {
    private static final String WRONG = "Invalid username or password";

    @Test
    void everyDemoAccountLogsInWithItsRole() throws Exception {
        loginAdmin();
        assertEquals(Role.ADMIN, UserSession.role());
        loginFaculty(1);
        loginFaculty(2);
        assertEquals(Role.FACULTY, UserSession.role());
        loginStudent(1);
        loginStudent(2);
        assertEquals(Role.STUDENT, UserSession.role());
        assertEquals("student2", UserSession.username());
    }

    @Test
    void wrongPasswordAndUnknownUserGiveTheSameMessage() {
        assertRefused(WRONG, () -> LoginService.login("admin1", "nope"));
        assertRefused(WRONG, () -> LoginService.login("nobody", "nope"));
        assertRefused(WRONG, () -> LoginService.login("admin1", "ADMIN123"));
        assertNull(UserSession.role());
    }

    @Test
    void sqlInTheLoginFormDoesNothing() {
        assertRefused(WRONG, () -> LoginService.login("admin1' -- ", "x"));
        assertRefused(WRONG, () -> LoginService.login("admin1", "' OR '1'='1"));
    }

    @Test
    void accountIsLockedAfterFiveWrongPasswords() throws Exception {
        for (int i = 0; i < LoginService.MAX_ATTEMPTS; i++) {
            assertRefused(WRONG, () -> LoginService.login("student1", "wrong"));
        }
        assertRefused("locked", () -> LoginService.login("student1", "student123"));
        assertDoesNotThrow(() -> loginStudent(2));

        // Once the lock time has passed, the right password works again.
        sql("UPDATE users_auth SET locked_until = TIMESTAMPADD(MINUTE, -1, CURRENT_TIMESTAMP) WHERE username = 'student1'");
        assertDoesNotThrow(() -> loginStudent(1));
    }

    @Test
    void aGoodLoginClearsEarlierMistakes() throws Exception {
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < LoginService.MAX_ATTEMPTS - 1; i++) {
                assertRefused(WRONG, () -> LoginService.login("student1", "wrong"));
            }
            assertDoesNotThrow(() -> loginStudent(1));
        }
    }

    @Test
    void oldPlainTextPasswordIsHashedAtTheFirstLogin() throws Exception {
        sql("UPDATE users_auth SET password_hash = 'OldPass1' WHERE username = 'student1'");
        assertRefused(WRONG, () -> LoginService.login("student1", "oldpass1"));

        LoginService.login("student1", "OldPass1");
        assertTrue(Passwords.isHashed(value("SELECT password_hash FROM users_auth WHERE username = 'student1'")));
        assertDoesNotThrow(() -> LoginService.login("student1", "OldPass1"));
    }

    @Test
    void aDamagedHashIsRefused() throws Exception {
        sql("UPDATE users_auth SET password_hash = '$2a$10$examplehash' WHERE username = 'student1'");
        assertRefused(WRONG, () -> LoginService.login("student1", "$2a$10$examplehash"));
    }

    @Test
    void userCanChangeTheirOwnPassword() throws Exception {
        loginStudent(1);
        assertRefused("current password", () -> UserDAO.changeMyPassword("wrong", "newpass99", "newpass99"));
        assertRefused("do not match", () -> UserDAO.changeMyPassword("student123", "newpass99", "other999"));
        assertRefused("too weak", () -> UserDAO.changeMyPassword("student123", "short1", "short1"));
        assertRefused("different", () -> UserDAO.changeMyPassword("student123", "student123", "student123"));

        UserDAO.changeMyPassword("student123", "newpass99", "newpass99");
        assertRefused(WRONG, () -> LoginService.login("student1", "student123"));
        assertDoesNotThrow(() -> LoginService.login("student1", "newpass99"));
        assertDoesNotThrow(() -> loginStudent(2));
    }

    @Test
    void adminResetUnlocksTheAccount() throws Exception {
        for (int i = 0; i < LoginService.MAX_ATTEMPTS; i++) {
            assertRefused(WRONG, () -> LoginService.login("student1", "wrong"));
        }
        loginAdmin();
        UserAccount locked = UserDAO.listAll().stream()
                .filter(user -> user.username().equals("student1")).findFirst().orElseThrow();
        assertTrue(locked.locked());
        UserDAO.resetPassword(locked, "fresh1234", "fresh1234");
        assertFalse(UserDAO.listAll().stream().anyMatch(UserAccount::locked));
        assertDoesNotThrow(() -> LoginService.login("student1", "fresh1234"));
    }

    @Test
    void hashesAreSaltedAndPasswordRulesApply() {
        assertFalse(Passwords.hash("same1234").equals(Passwords.hash("same1234")));
        assertRefused("too weak", () -> Passwords.requireStrong("user", "onlyletters"));
        assertRefused("too weak", () -> Passwords.requireStrong("user", "1234567890"));
        assertRefused("same as the username", () -> Passwords.requireStrong("student99", "Student99"));
        assertRefused("too long", () -> Passwords.requireStrong("user", "a1".repeat(37)));
        assertDoesNotThrow(() -> Passwords.requireStrong("user", "goodpass1"));
    }
}
