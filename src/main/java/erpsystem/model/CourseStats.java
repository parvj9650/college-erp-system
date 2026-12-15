package erpsystem.model;

/** Class averages for one course. null means no marks have been entered. */
public record CourseStats(String courseCode, String courseName, Double quiz, Double midterm,
                          Double endsem, Double assignment, Double total) {
}
