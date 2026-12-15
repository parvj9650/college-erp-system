package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JButton;
import java.sql.SQLException;

final class AddCourse extends AdminPage {
    AddCourse() throws SQLException, AppException {
        super("Add Course");
        CourseForm course = new CourseForm();
        JButton add = Theme.button("Add Course", Theme.BLUE);
        add.addActionListener(e -> {
            if (Dialogs.attempt(this, () -> CourseDAO.add(course.read()))) {
                Dialogs.info(this, "Course Added Successfully! Set its days and times in Class Timings.");
                course.clear();
            }
        });

        FormPanel form = new FormPanel().title("Add New Course");
        course.addTo(form);
        showCard(form.buttons(add));
    }
}
