package erpsystem.ui;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.net.URL;

/** Colours, fonts and images used by every page. */
public final class Theme {
    public static final Color BLUE = Color.BLUE;
    public static final Color GREEN = new Color(0, 130, 60);
    public static final Color RED = new Color(200, 0, 0);
    public static final Color PAGE = new Color(238, 238, 238);

    private static final String FONT = "Times New Roman";

    private Theme() {
    }

    public static Font bold(int size) {
        return new Font(FONT, Font.BOLD, size);
    }

    public static Font plain(int size) {
        return new Font(FONT, Font.PLAIN, size);
    }

    /** Loads an image from src/main/resources/images, so it works on any computer. */
    public static Image image(String fileName) {
        URL url = Theme.class.getResource("/images/" + fileName);
        if (url == null) {
            throw new IllegalStateException("Missing image: " + fileName);
        }
        return new ImageIcon(url).getImage();
    }

    public static ImageIcon logo(int height) {
        return new ImageIcon(image("iiitd.png").getScaledInstance(-1, height, Image.SCALE_SMOOTH));
    }

    public static JButton button(String text, Color colour) {
        JButton button = new JButton(text);
        button.setFont(bold(20));
        button.setForeground(Color.WHITE);
        button.setBackground(colour);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        return button;
    }
}
