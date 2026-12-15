package erpsystem.student;

import erpsystem.AppException;
import erpsystem.database.ScheduleDAO;
import erpsystem.model.ClassTiming;
import erpsystem.ui.DataTable;

import java.sql.SQLException;

final class TimeTable extends StudentPage {
    TimeTable() throws SQLException, AppException {
        super("Time Table");
        DataTable table = new DataTable("Day", "Course Code", "Course Name", "Start Time", "End Time", "Room");
        for (ClassTiming timing : ScheduleDAO.myTimeTable()) {
            table.addRow(timing.day(), timing.courseCode(), timing.courseName(),
                    timing.start(), timing.end(), timing.room());
        }
        showTable("My Time Table", null, table);
    }
}
