package erpsystem.ui;

import erpsystem.AppException;
import erpsystem.database.MaintenanceDAO;
import erpsystem.login.LoginPage;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.sql.SQLException;

/**
 * The layout every page shares: white bar with the logo on top, blue menu on the left, page in the middle.
 * A page can only be created by a user with the right role.
 */
public abstract class BasePage extends JFrame {
    private static final int MENU_WIDTH = 270;

    private final JPanel menu = new JPanel(new GridLayout(0, 1));
    private final JPanel content = new JPanel(new BorderLayout());

    /** Creates a page. It may fail if the database cannot be reached. */
    @FunctionalInterface
    protected interface PageFactory {
        BasePage create() throws Exception;
    }

    protected BasePage(String title, Role role, PageFactory home) throws SQLException, AppException {
        super(title);
        UserSession.require(role);

        JButton logo = flatButton("");
        logo.setIcon(Theme.logo(80));
        logo.setToolTipText("Home");
        logo.addActionListener(e -> open(home));
        JLabel user = new JLabel(UserSession.username() + " (" + role + ")");
        user.setFont(Theme.plain(18));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 24));
        bar.add(logo, BorderLayout.WEST);
        bar.add(user, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout());
        top.add(bar, BorderLayout.CENTER);
        if (role != Role.ADMIN && MaintenanceDAO.isOn()) {
            top.add(maintenanceBanner(), BorderLayout.SOUTH);
        }

        menu.setBackground(Theme.BLUE);
        menu.setPreferredSize(new Dimension(MENU_WIDTH, 0));
        content.setBackground(Theme.PAGE);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(menu, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setIconImage(Theme.image("iiitd.png"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 620));
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    private static JLabel maintenanceBanner() {
        JLabel banner = new JLabel("The system is under maintenance. You can view pages but not make changes.",
                SwingConstants.CENTER);
        banner.setFont(Theme.bold(18));
        banner.setOpaque(true);
        banner.setBackground(Theme.RED);
        banner.setForeground(Color.WHITE);
        banner.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return banner;
    }

    // ---------- Menu ----------

    protected final void addMenu(String text, PageFactory page) {
        addMenuButton(text, () -> open(page));
    }

    /** The two buttons every role has. Call this after the page's own buttons. */
    protected final void addAccountMenu() {
        addMenuButton("Change Password", () -> ChangePassword.show(this));
        addMenuButton("Log Out", () -> logOut(null));
    }

    private void addMenuButton(String text, Runnable onClick) {
        JButton button = flatButton(text);
        button.setFont(Theme.bold(24));
        button.setForeground(Color.WHITE);
        button.addActionListener(e -> onClick.run());
        menu.add(button);
    }

    private static JButton flatButton(String text) {
        JButton button = new JButton(text);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        return button;
    }

    /** Opens the next page in the same place and closes this one. If it fails, this page stays open. */
    protected final void open(PageFactory page) {
        Dialogs.attempt(this, () -> {
            BasePage next = page.create();
            next.setBounds(getBounds());
            next.setExtendedState(getExtendedState());
            next.setVisible(true);
            dispose();
        });
    }

    /** Ends the session, closes every window and goes back to the login page. */
    static void logOut(String message) {
        UserSession.clear();
        IdleLogout.stop();
        Window[] windows = Window.getWindows();
        new LoginPage(message).setVisible(true);
        for (Window window : windows) {
            window.dispose();
        }
    }

    // ---------- Page content ----------

    /** Shows a white card in the middle of the page. */
    protected final void showCard(JComponent body) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 2),
                BorderFactory.createEmptyBorder(32, 40, 32, 40)));
        card.add(body);

        JPanel centred = new JPanel(new GridBagLayout());
        centred.setBackground(Theme.PAGE);
        centred.add(card);
        JScrollPane scroll = new JScrollPane(centred);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        show(scroll);
    }

    /** Shows a title with a table under it. The controls go between them and may be null. */
    protected final void showTable(String title, JComponent controls, DataTable table) {
        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(Theme.bold(32));
        heading.setAlignmentX(CENTER_ALIGNMENT);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(heading);
        if (controls != null) {
            top.add(Box.createVerticalStrut(12));
            top.add(controls);
        }

        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(Color.WHITE);
        page.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        show(page);
    }

    /** Shows a person's details, with the first line in bold. */
    protected final void showProfile(String... lines) {
        JPanel list = new JPanel(new GridLayout(0, 1, 0, 18));
        list.setOpaque(false);
        for (int i = 0; i < lines.length; i++) {
            JLabel label = new JLabel(lines[i]);
            label.setFont(i == 0 ? Theme.bold(26) : Theme.plain(24));
            list.add(label);
        }
        showCard(list);
    }

    private void show(JComponent body) {
        content.removeAll();
        content.add(body);
        content.revalidate();
        content.repaint();
    }
}
