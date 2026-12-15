package erpsystem.model;

/** One row in a student's My Grades page. */
public record CourseGrade(String courseCode, String courseName, Marks marks, Integer total, String letter) {
}
