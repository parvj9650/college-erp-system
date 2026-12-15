package erpsystem;

/** A problem the user can understand and fix. Its message is shown on screen as it is. */
public class AppException extends Exception {
    public AppException(String message) {
        super(message);
    }
}
