package erpsystem.model;

/** One row in Add Grades. */
public record StudentMarks(int studentId, String name, String rollNo, Marks marks, Integer total, String letter) {
}
