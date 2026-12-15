package erpsystem.model;

import erpsystem.AppException;
import erpsystem.security.Validator;

/** A course. facultyId and facultyName are null when nobody teaches it yet. */
public record Course(int id, String code, String name, int credits, int capacity, int enrolled,
                     Integer facultyId, String facultyName) {

    /** Checks what the admin typed. The id and seat count are filled in by the database. */
    public static Course fromForm(String code, String name, String credits, String capacity, Integer facultyId)
            throws AppException {
        return new Course(0,
                Validator.text("Course code", code, 20).toUpperCase(),
                Validator.text("Course name", name, 100),
                Validator.number("Credits", credits, 1, 20),
                Validator.number("Capacity", capacity, 1, 1000),
                0, facultyId, null);
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
