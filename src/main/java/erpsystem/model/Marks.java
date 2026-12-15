package erpsystem.model;

import erpsystem.AppException;
import erpsystem.security.Validator;

/** The four marks for one student in one course. null means not entered yet. */
public record Marks(Integer quiz, Integer midterm, Integer endsem, Integer assignment) {
    private static final int MAX = 100;

    /** Checks what the faculty member typed. A blank box stays empty instead of becoming 0. */
    public static Marks fromForm(String quiz, String midterm, String endsem, String assignment) throws AppException {
        Marks marks = new Marks(
                parse("Quiz", quiz), parse("Midterm", midterm),
                parse("EndSem", endsem), parse("Assignment", assignment));
        if (marks.sum() > MAX) {
            throw new AppException("The four marks add up to " + marks.sum() + ". The total cannot be over " + MAX + ".");
        }
        return marks;
    }

    private static Integer parse(String label, String value) throws AppException {
        return value.isBlank() ? null : Validator.number(label, value, 0, MAX);
    }

    public boolean isComplete() {
        return quiz != null && midterm != null && endsem != null && assignment != null;
    }

    /** The total, or null until all four marks are in. */
    public Integer total() {
        return isComplete() ? sum() : null;
    }

    /** The letter grade, or null until all four marks are in. */
    public String letter() {
        if (!isComplete()) {
            return null;
        }
        int total = sum();
        if (total >= 90) return "A";
        if (total >= 80) return "B";
        if (total >= 70) return "C";
        if (total >= 60) return "D";
        return "F";
    }

    private int sum() {
        int sum = 0;
        for (Integer mark : new Integer[]{quiz, midterm, endsem, assignment}) {
            sum += mark == null ? 0 : mark;
        }
        return sum;
    }
}
