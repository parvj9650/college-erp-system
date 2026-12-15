package erpsystem.login;

import erpsystem.admin.AdminHomePage;
import erpsystem.faculty.FacultyHomePage;
import erpsystem.security.LoginService;
import erpsystem.security.UserSession;
import erpsystem.student.StudentHomePage;
import erpsystem.ui.BasePage;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.IdleLogout;
import erpsystem.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.RenderingHints;

/** The first screen. After login each role goes to its own home page. */
public final class LoginPage extends JFrame {
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JLabel error = new JLabel(" ", SwingConstants.CENTER);

    public LoginPage() {
        this(null);
    }

    /** The message, if there is one, says why the user is back on this page. */
    public LoginPage(String message) {
        super("IIITD ERP");

        JLabel header = new JLabel("Welcome to IIITD ERP", Theme.logo(130), SwingConstants.CENTER);
        header.setFont(Theme.bold(48));
        header.setOpaque(true);
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK), BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        error.setFont(Theme.bold(18));
        error.setForeground(Theme.RED);
        error.setPreferredSize(new Dimension(420, 72));
        showMessage(message);

        JButton login = Theme.button("Login", Theme.BLUE);
        login.addActionListener(e -> logIn());
        getRootPane().setDefaultButton(login); // Enter also logs in

        FormPanel form = new FormPanel()
                .row("Username:", username)
                .row("Password:", password)
                .buttons(login);
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 2),
                BorderFactory.createEmptyBorder(48, 48, 12, 48)));
        card.add(form, BorderLayout.CENTER);
        card.add(error, BorderLayout.SOUTH);

        JPanel background = new BackgroundPanel(Theme.image("bg.png"));
        background.add(card);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(background, BorderLayout.CENTER);
        setIconImage(Theme.image("iiitd.png"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 620));
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    private void logIn() {
        try {
            LoginService.login(username.getText(), new String(password.getPassword()));
            BasePage home = switch (UserSession.role()) {
                case ADMIN -> new AdminHomePage();
                case FACULTY -> new FacultyHomePage();
                case STUDENT -> new StudentHomePage();
            };
            home.setBounds(getBounds());
            home.setExtendedState(getExtendedState());
            home.setVisible(true);
            IdleLogout.start();
            dispose();
        } catch (Exception e) {
            UserSession.clear();
            password.setText("");
            showMessage(Dialogs.messageFor(e));
        }
    }

    private void showMessage(String message) {
        error.setText(message == null ? " " : "<html><div style='text-align:center'>" + message + "</div></html>");
    }

    /** Draws the campus photo so that it fills the panel without being stretched. */
    private static final class BackgroundPanel extends JPanel {
        private final Image photo;

        BackgroundPanel(Image photo) {
            super(new GridBagLayout());
            this.photo = photo;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.max((double) getWidth() / photo.getWidth(null),
                    (double) getHeight() / photo.getHeight(null));
            int width = (int) Math.ceil(photo.getWidth(null) * scale);
            int height = (int) Math.ceil(photo.getHeight(null) * scale);
            g.drawImage(photo, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, this);
        }
    }
}
