package erpsystem.security;

import erpsystem.AppException;

/** Who is logged in right now. Only LoginService starts a session. */
public final class UserSession {
    private static int userId = -1;
    private static String username;
    private static Role role;

    private UserSession() {
    }

    static void start(int newUserId, String newUsername, Role newRole) {
        userId = newUserId;
        username = newUsername;
        role = newRole;
    }

    public static void clear() {
        userId = -1;
        username = null;
        role = null;
    }

    public static int userId() {
        return userId;
    }

    public static String username() {
        return username;
    }

    public static Role role() {
        return role;
    }

    /** Stops the caller unless someone is logged in. */
    public static void requireLogin() throws AppException {
        if (role == null) {
            throw new AppException("Please log in first.");
        }
    }

    /** Stops the caller unless the logged-in user has this role. */
    public static void require(Role needed) throws AppException {
        requireLogin();
        if (role != needed) {
            throw new AppException("You do not have permission to do this.");
        }
    }
}
