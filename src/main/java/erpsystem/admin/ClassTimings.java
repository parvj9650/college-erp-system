package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.database.ScheduleDAO;
import erpsystem.model.ClassTiming;
import erpsystem.model.Course;
import erpsystem.ui.DataTable;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

/** Sets the days, times and rooms that students see in their time table. */
final class ClassTimings extends AdminPage {
    private final JComboBox<Course> courses = new JComboBox<>();
    private final DataTable table = new DataTable("Day", "Start Time", "End Time", "Room", "Delete");
    private List<ClassTiming> timings = List.of();

    ClassTimings() throws SQLException, AppException {
        super("Class Timings");
        CourseDAO.listAll().forEach(courses::addItem);
        courses.setFont(Theme.plain(20));
        courses.addActionListener(e -> Dialogs.attempt(this, this::load));
        JButton add = Theme.button("Add Timing", Theme.BLUE);
        add.addActionListener(e -> add());
        table.addButtons("Delete", "Delete", Theme.RED, row -> delete(timings.get(row)));

        JLabel label = new JLabel("Course:");
        label.setFont(Theme.bold(22));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        controls.setOpaque(false);
        controls.add(label);
        controls.add(courses);
        controls.add(add);
        load();
        showTable("Class Timings", controls, table);
    }

    private Course chosen() throws AppException {
        Course course = (Course) courses.getSelectedItem();
        if (course == null) {
            throw new AppException("Add a course first.");
        }
        return course;
    }

    private void load() throws SQLException, AppException {
        table.clear();
        if (courses.getItemCount() == 0) {
            return;
        }
        timings = ScheduleDAO.forCourse(chosen().id());
        for (ClassTiming timing : timings) {
            table.addRow(timing.day(), timing.start(), timing.end(), timing.room());
        }
    }

    private void add() {
        Dialogs.attempt(this, () -> {
            Course course = chosen();
            JComboBox<String> day = new JComboBox<>(ClassTiming.DAYS.toArray(new String[0]));
            JTextField start = new JTextField("09:00");
            JTextField end = new JTextField("10:30");
            JTextField room = new JTextField();
            FormPanel form = new FormPanel()
                    .row("Day:", day)
                    .row("Start Time:", start)
                    .row("End Time:", end)
                    .note("24-hour time, such as 14:30.")
                    .row("Room:", room);
            if (Dialogs.form(this, "Add a class for " + course.code(), form,
                    () -> ScheduleDAO.add(course.id(), ClassTiming.fromForm(
                            (String) day.getSelectedItem(), start.getText(), end.getText(), room.getText())))) {
                load();
            }
        });
    }

    private void delete(ClassTiming timing) {
        if (Dialogs.confirm(this, "Delete the " + timing.day() + " " + timing.start() + " class?")) {
            Dialogs.attempt(this, () -> {
                ScheduleDAO.delete(timing.id());
                load();
            });
        }
    }
}
