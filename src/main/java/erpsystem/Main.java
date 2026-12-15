package erpsystem;

import erpsystem.login.LoginPage;

import java.awt.EventQueue;

/** Starts the app at the login page. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
