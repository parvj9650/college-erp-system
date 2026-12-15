package erpsystem.student;

import erpsystem.AppException;
import erpsystem.database.StudentDAO;
import erpsystem.model.StudentProfile;

import java.sql.SQLException;
import java.util.Optional;

public final class StudentHomePage extends StudentPage {
    public StudentHomePage() throws SQLException, AppException {
        super("Homepage");
        Optional<StudentProfile> found = StudentDAO.myProfile();
        if (found.isEmpty()) {
            showProfile("No student record found. Please contact the admin.");
            return;
        }
        StudentProfile me = found.get();
        showProfile("Name: " + me.name(),
                "Roll No: " + me.rollNo(),
                "Program: " + me.program(),
                "Year: " + me.year(),
                "Email: " + me.email(),
                "Phone: " + me.phone());
    }
}
