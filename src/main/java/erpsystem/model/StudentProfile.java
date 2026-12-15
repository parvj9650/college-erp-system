package erpsystem.model;

import erpsystem.AppException;
import erpsystem.security.Validator;

public record StudentProfile(String rollNo, String name, String program, int year, String email, String phone) {

    /** Checks what the admin typed. */
    public static StudentProfile fromForm(String rollNo, String name, String program, String year,
                                          String email, String phone) throws AppException {
        return new StudentProfile(
                Validator.text("Roll number", rollNo, 20),
                Validator.text("Name", name, 100),
                Validator.text("Program", program, 50),
                Validator.number("Year", year, 1, 10),
                Validator.email(email),
                Validator.phone(phone));
    }
}
