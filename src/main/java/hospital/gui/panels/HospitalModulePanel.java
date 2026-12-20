package hospital.gui.panels;

import hospital.gui.HospitalIcon;
import hospital.gui.Theme;
import hospital.gui.util.TableStyle;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

/** Reusable content layout matching the reference app's header, table, and action buttons. */
public final class HospitalModulePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final DefaultTableModel model;
    private final JTable table;
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

    public HospitalModulePanel(String title, HospitalIcon.Type icon, String... columns) {
        super(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 34, 18, 34));
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        TableStyle.configure(table);

        JPanel top = new JPanel(new BorderLayout(0, 20));
        top.setOpaque(false);
        top.add(Theme.header(title, new HospitalIcon(icon, 39, Theme.TITLE_GREEN)), BorderLayout.NORTH);
        actions.setOpaque(false);
        top.add(actions, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.GRID_GRAY));
        scroll.getViewport().setBackground(Theme.IVORY);
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void addAction(String text, HospitalIcon.Type icon, ActionListener listener) {
        JButton button = Theme.button(text, Theme.FOREST_GREEN, Color.WHITE, null,
                new HospitalIcon(icon, 18, Color.WHITE));
        button.addActionListener(listener);
        actions.add(button);
    }

    public void addSecondaryAction(String text, HospitalIcon.Type icon, ActionListener listener) {
        JButton button = Theme.button(text, Theme.SECONDARY_BG, Theme.SECONDARY_TEXT,
                Theme.SECONDARY_BORDER, new HospitalIcon(icon, 18, Theme.SECONDARY_TEXT));
        button.addActionListener(listener);
        actions.add(button);
    }

    public void setRows(Iterable<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] row : rows) model.addRow(row);
    }

    public int getSelectedModelRow() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    public JTable getTable() { return table; }
}
