package erpsystem.faculty;

import erpsystem.AppException;
import erpsystem.database.FacultyDAO;
import erpsystem.model.FacultyProfile;

import java.sql.SQLException;
import java.util.Optional;

public final class FacultyHomePage extends FacultyPage {
    public FacultyHomePage() throws SQLException, AppException {
        super("Faculty");
        Optional<FacultyProfile> found = FacultyDAO.myProfile();
        if (found.isEmpty()) {
            showProfile("No faculty record found. Please contact the admin.");
            return;
        }
        FacultyProfile me = found.get();
        showProfile("Name: " + me.name(),
                "Employee ID: " + me.empId(),
                "Department: " + me.department(),
                "Email: " + me.email(),
                "Phone: " + me.phone());
    }
}
