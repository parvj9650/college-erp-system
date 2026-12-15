package erpsystem.security;

/** The three kinds of user. The label is what users_auth.role stores. */
public enum Role {
    ADMIN("Admin"),
    FACULTY("Faculty"),
    STUDENT("Student");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public static Role fromLabel(String label) {
        for (Role role : values()) {
            if (role.label.equalsIgnoreCase(label)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
