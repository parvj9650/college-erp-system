package erpsystem.model;

import erpsystem.AppException;
import erpsystem.security.Passwords;
import erpsystem.security.Role;
import erpsystem.security.Validator;

/** A login that has been checked but not saved yet. It is saved together with the person's details. */
public record NewLogin(String username, String passwordHash, Role role) {

    public static NewLogin fromForm(String username, String password, String repeated, Role role)
            throws AppException {
        String checkedName = Validator.username(username);
        if (!password.equals(repeated)) {
            throw new AppException("The two passwords do not match.");
        }
        Passwords.requireStrong(checkedName, password);
        return new NewLogin(checkedName, Passwords.hash(password), role);
    }
}
