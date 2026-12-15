package erpsystem.ui;

import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntConsumer;

/** A read-only table, unless a column is made editable or turned into buttons. */
public final class DataTable extends JTable {
    private final Set<Integer> editable;

    public DataTable(String... columns) {
        this(new HashSet<>(), columns);
    }

    private DataTable(Set<Integer> editable, String... columns) {
        super(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return editable.contains(column);
            }
        });
        this.editable = editable;
        setFont(Theme.plain(18));
        setRowHeight(38);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        getTableHeader().setFont(Theme.bold(16));
        getTableHeader().setReorderingAllowed(false);
        // Keeps a half-typed mark when the user clicks somewhere else.
        putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        // Names need more room than codes and numbers (the default width is 75).
        for (String column : columns) {
            if (column.endsWith("Name")) {
                getColumn(column).setPreferredWidth(190);
            }
        }
    }

    public void addRow(Object... values) {
        ((DefaultTableModel) getModel()).addRow(values);
    }

    /** Removes every row. An unfinished edit is thrown away first, so it cannot land in a new row. */
    public void clear() {
        if (isEditing()) {
            getCellEditor().cancelCellEditing();
        }
        ((DefaultTableModel) getModel()).setRowCount(0);
    }

    public void allowEditing(String... columns) {
        for (String column : columns) {
            editable.add(getColumn(column).getModelIndex());
        }
    }

    /** Fills a column with buttons. The action is told which row was clicked. */
    public void addButtons(String column, String text, Color colour, IntConsumer onClick) {
        TableColumn tableColumn = getColumn(column);
        ButtonCell cell = new ButtonCell(this, text, colour, onClick);
        tableColumn.setCellRenderer(cell);
        tableColumn.setCellEditor(cell);
        allowEditing(column);
    }

    private static final class ButtonCell extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
        private final JButton shown;
        private final JButton clicked;

        ButtonCell(JTable table, String text, Color colour, IntConsumer onClick) {
            shown = cellButton(text, colour);
            clicked = cellButton(text, colour);
            // Runs only on a full click, not when the mouse is pressed and dragged away.
            clicked.addActionListener(e -> {
                int row = table.getEditingRow();
                fireEditingStopped();
                onClick.accept(row);
            });
        }

        private static JButton cellButton(String text, Color colour) {
            JButton button = Theme.button(text, colour);
            button.setFont(Theme.bold(16));
            button.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            return button;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            return shown;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean selected,
                                                     int row, int column) {
            return clicked;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }
    }
}
