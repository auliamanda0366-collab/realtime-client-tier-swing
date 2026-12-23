package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public final class PinjambuStyle {

    public static final Color NAVY = new Color(24, 25, 115);
    public static final Color TEXT = new Color(39, 51, 82);
    public static final Color MUTED = new Color(126, 136, 154);
    public static final Color BG = new Color(245, 247, 251);
    public static final Color BORDER = new Color(226, 230, 238);
    public static final Color CARD_BORDER = new Color(230, 234, 242);
    public static final Color ROW_DIVIDER = new Color(241, 244, 249);
    public static final Color DANGER = new Color(185, 45, 45);
    public static final Color DANGER_BG = new Color(254, 242, 242);

    private PinjambuStyle() {
    }

    public static JPanel breadcrumb(String section) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);

        JLabel path = new JLabel(section);
        path.setFont(new Font("SansSerif", Font.PLAIN, 11));
        path.setForeground(MUTED);

        bar.add(path);

        return bar;
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);

        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(NAVY);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.putClientProperty("JButton.buttonType", "roundRect");

        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);

        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(TEXT);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 14, 7, 14)
            )
        );
        b.putClientProperty("JButton.buttonType", "roundRect");

        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);

        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(DANGER);
        b.setBackground(DANGER_BG);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(245, 200, 200)),
                new EmptyBorder(7, 14, 7, 14)
            )
        );
        b.putClientProperty("JButton.buttonType", "roundRect");

        return b;
    }

    public static JPanel group(String label, JComponent component) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(l);
        p.add(Box.createVerticalStrut(6));
        p.add(component);

        return p;
    }

    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };

        p.setOpaque(false);
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 22, 18, 22));

        return p;
    }

    public static JTextField field(String tip) {
        JTextField f = new JTextField(22);

        f.setToolTipText(tip);
        f.putClientProperty("JTextField.placeholderText", tip);
        f.putClientProperty("JComponent.arc", 12);
        f.setFont(new Font("SansSerif", Font.PLAIN, 12));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setPreferredSize(new Dimension(265, 38));
        f.setBorder(new EmptyBorder(8, 12, 8, 12));

        return f;
    }

    public static void styleCombo(JComboBox<?> combo, int width) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setForeground(TEXT);
        combo.setBackground(Color.WHITE);
        combo.putClientProperty("JComponent.arc", 12);
        combo.setPreferredSize(new Dimension(width, 38));
    }

    public static void table(JTable t) {
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setForeground(TEXT);
        t.setBackground(Color.WHITE);
        t.setRowHeight(44);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(ROW_DIVIDER);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(new Color(239, 241, 255));
        t.setSelectionForeground(NAVY);

        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        t.getTableHeader().setForeground(MUTED);
        t.getTableHeader().setBackground(Color.WHITE);
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
        t.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, false, row, column
                );
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    l.setBackground(Color.WHITE);
                    l.setForeground(TEXT);
                }
                return l;
            }
        };
        t.setDefaultRenderer(Object.class, cellRenderer);
        t.setDefaultRenderer(Integer.class, cellRenderer);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                    table, value, false, false, row, column
                );
                l.setFont(new Font("SansSerif", Font.BOLD, 11));
                l.setForeground(MUTED);
                l.setBackground(Color.WHITE);
                l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_DIVIDER),
                    new EmptyBorder(0, 10, 0, 10)
                ));
                return l;
            }
        };
        t.getTableHeader().setDefaultRenderer(headerRenderer);
    }
}
