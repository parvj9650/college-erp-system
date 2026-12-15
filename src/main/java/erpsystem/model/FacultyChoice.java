package erpsystem.model;

/** One entry in a faculty dropdown. The employee ID tells apart two people with the same name. */
public record FacultyChoice(Integer id, String empId, String name) {
    public static final FacultyChoice NONE = new FacultyChoice(null, null, "None");

    @Override
    public String toString() {
        return id == null ? name : name + " (" + empId + ")";
    }
}
