package erpsystem.ui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** A column of labels with a field next to each one. */
public final class FormPanel extends JPanel {
    private static final int FIELD_WIDTH = 20;
    private int row;

    public FormPanel() {
        super(new GridBagLayout());
        setBackground(Color.WHITE);
    }

    public FormPanel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(Theme.bold(32));
        add(label, wholeRow(new Insets(0, 0, 24, 0)));
        return this;
    }

    public FormPanel note(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.plain(16));
        label.setForeground(Color.DARK_GRAY);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row++;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 8, 6, 8);
        add(label, c);
        return this;
    }

    public FormPanel row(String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.bold(22));
        label.setLabelFor(field);
        field.setFont(Theme.plain(20));
        if (field instanceof JTextField textField) {
            textField.setColumns(FIELD_WIDTH);
        } else {
            field.setBackground(Color.WHITE);
        }

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        add(label, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        add(field, c);
        return this;
    }

    public FormPanel buttons(JButton... buttons) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        line.setOpaque(false);
        for (JButton button : buttons) {
            line.add(button);
        }
        add(line, wholeRow(new Insets(24, 0, 0, 0)));
        return this;
    }

    private GridBagConstraints wholeRow(Insets insets) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = insets;
        return c;
    }
}
