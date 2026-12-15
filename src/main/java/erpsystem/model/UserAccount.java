package erpsystem.model;

import erpsystem.security.Role;

/** One row in Manage Users. code is the roll number or employee ID. */
public record UserAccount(int id, String username, Role role, String name, String code, boolean locked) {
}
