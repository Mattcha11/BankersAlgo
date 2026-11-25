import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * Static helper methods that build the styled Swing components
 * (cards, buttons, tables, output areas) used by the main window.
 */
public final class UIFactory {

    private UIFactory() {
    }

    public static JLabel createControlLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(Theme.TEXT);

        return label;

    }

    public static JPanel createTableCard(
            String title,
            JTable table,
            Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Theme.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(222, 228, 240), 1, true),
                new EmptyBorder(13, 12, 13, 12)
        ));

        JLabel heading = new JLabel(title);
        heading.setForeground(accent);
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(225, 230, 240)));
        scroll.setPreferredSize(new Dimension(280, 210));

        card.add(heading, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        return card;

    }

    public static JTextArea createOutputArea() {

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setForeground(Theme.TEXT);
        area.setBackground(new Color(250, 251, 255));
        area.setMargin(new Insets(16, 16, 16, 16));
        area.setLineWrap(false);
        area.setText("Run the simulation to view results.");

        return area;

    }

    public static JScrollPane createOutputScroll(JTextArea area) {

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new LineBorder(new Color(220, 227, 240)));
        scroll.setPreferredSize(new Dimension(900, 340));

        return scroll;

    }

    public static JPanel createCard(String title) {

        JPanel panel = new JPanel();
        panel.setBackground(Theme.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(222, 228, 240), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel label = new JLabel(title);
        label.setForeground(Theme.NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));

        panel.add(label);
        panel.add(Box.createVerticalStrut(12));

        return panel;

    }

    public static JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Theme.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 13, 10, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;

    }

    public static JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(29);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.WHITE);
        table.setSelectionBackground(Theme.LIGHT_BLUE);
        table.setSelectionForeground(Theme.NAVY);
        table.setGridColor(new Color(225, 230, 240));
        table.setShowGrid(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.NAVY);
        header.setForeground(Theme.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setReorderingAllowed(false);

        return table;

    }

    public static void configureTable(JTable table) {

        table.getColumnModel().getColumn(0).setPreferredWidth(90);

        for (int j = 1; j < table.getColumnCount(); j++) {
            table.getColumnModel().getColumn(j).setPreferredWidth(65);
        }

    }

}
