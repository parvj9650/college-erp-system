package erpsystem.ui;

import javax.swing.Timer;
import java.awt.AWTEvent;
import java.awt.Toolkit;

/** Logs the user out when nobody has touched the mouse or keyboard for a while. */
public final class IdleLogout {
    private static final int LIMIT_MINUTES = 15;
    private static final Timer TIMER = new Timer(LIMIT_MINUTES * 60 * 1000,
            e -> BasePage.logOut("You were logged out because the app was not being used."));
    private static boolean listening;

    private IdleLogout() {
    }

    public static void start() {
        TIMER.setRepeats(false);
        if (!listening) {
            Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
                if (TIMER.isRunning()) {
                    TIMER.restart();
                }
            }, AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK
                    | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK);
            listening = true;
        }
        TIMER.restart();
    }

    static void stop() {
        TIMER.stop();
    }
}
