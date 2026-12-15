package erpsystem.model;

import erpsystem.AppException;
import erpsystem.security.Validator;

public record FacultyProfile(String empId, String name, String department, String email, String phone) {

    /** Checks what the admin typed. */
    public static FacultyProfile fromForm(String empId, String name, String department, String email, String phone)
            throws AppException {
        return new FacultyProfile(
                Validator.text("Employee ID", empId, 20),
                Validator.text("Name", name, 100),
                Validator.text("Department", department, 100),
                Validator.email(email),
                Validator.phone(phone));
    }
}
