package erpsystem;

import erpsystem.database.GradeDAO;
import erpsystem.model.CourseGrade;
import erpsystem.model.CourseStats;
import erpsystem.model.Marks;
import erpsystem.model.StudentMarks;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GradesTest extends TestDatabase {

    @Test
    void lettersFollowTheScale() {
        assertEquals("A", new Marks(10, 30, 30, 20).letter());
        assertEquals("B", new Marks(10, 30, 30, 19).letter());
        assertEquals("C", new Marks(10, 30, 30, 9).letter());
        assertEquals("D", new Marks(0, 30, 30, 9).letter());
        assertEquals("F", new Marks(0, 30, 29, 0).letter());
    }

    /** The first version saved blanks as 0, which gave the student an F. */
    @Test
    void blankMarksStayBlankAndGiveNoGrade() throws Exception {
        Marks marks = Marks.fromForm("10", "", " ", "");
        assertEquals(new Marks(10, null, null, null), marks);
        assertNull(marks.total());
        assertNull(marks.letter());
        assertEquals("F", Marks.fromForm("0", "0", "0", "0").letter());
    }

    @Test
    void impossibleMarksAreRefused() {
        assertRefused("Quiz must be a whole number", () -> Marks.fromForm("-1", "", "", ""));
        assertRefused("Midterm must be a whole number", () -> Marks.fromForm("", "101", "", ""));
        assertRefused("EndSem must be a whole number", () -> Marks.fromForm("", "", "abc", ""));
        assertRefused("add up to 120", () -> Marks.fromForm("30", "30", "30", "30"));
    }

    @Test
    void savedMarksReachTheStudentAndTheAverages() throws Exception {
        loginFaculty(1);
        GradeDAO.save(2, 1, new Marks(12, 26, 27, 25)); // updates a half-filled row
        GradeDAO.save(2, 2, new Marks(10, null, null, null)); // adds a new row
        assertEquals(1, number("SELECT COUNT(*) FROM grades WHERE student_id = 1 AND course_id = 2"));

        StudentMarks first = GradeDAO.forCourse(2).get(0);
        assertEquals(90, first.total());
        assertEquals("A", first.letter());

        CourseStats stats = GradeDAO.classStats().get(1);
        assertEquals("CSE201", stats.courseCode());
        assertEquals(11.0, stats.quiz());
        assertEquals(90.0, stats.total()); // the unfinished student does not pull it down

        loginStudent(2);
        CourseGrade mine = GradeDAO.myGrades().get(1);
        assertEquals(10, mine.marks().quiz());
        assertNull(mine.marks().midterm());
        assertNull(mine.letter());
    }
}
