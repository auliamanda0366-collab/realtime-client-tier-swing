package view;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayDeque;
import javax.imageio.ImageIO;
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

    public static Icon polindraLogo(int size) {
        BufferedImage loaded = null;
        try {
            File f1 = new File("src/assets/logo-polindra.jpg");
            File f2 = new File("assets/logo-polindra.jpeg");
            if (f1.exists()) {
                loaded = ImageIO.read(f1);
            } else if (f2.exists()) {
                loaded = ImageIO.read(f2);
            } else {
                try (InputStream in = PinjambuStyle.class.getResourceAsStream("/assets/logo-polindra.jpg")) {
                    if (in != null) {
                        loaded = ImageIO.read(in);
                    }
                }
            }
        } catch (Exception ignored) {
        }

        final BufferedImage scaledLogo = loaded != null
            ? downscaleSharp(removeOuterBackground(loaded), size)
            : null;

        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                if (scaledLogo != null) {
                    g2.drawImage(scaledLogo, x, y, size, size, null);
                } else {
                    g2.setColor(new Color(245, 200, 35));
                    g2.fill(new Ellipse2D.Double(x, y, size, size));
                    g2.setColor(NAVY);
                    g2.fill(new Ellipse2D.Double(x + 4, y + 4, size - 8, size - 8));
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static BufferedImage downscaleSharp(BufferedImage src, int targetSize) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage current = src;

        // Progressive halving keeps edges crisp when shrinking high-res logos
        while (w / 2 >= targetSize && h / 2 >= targetSize) {
            w /= 2;
            h /= 2;
            BufferedImage step = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = step.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(current, 0, 0, w, h, null);
            g2.dispose();
            current = step;
        }

        BufferedImage result = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = result.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(current, 0, 0, targetSize, targetSize, null);
        g2.dispose();
        return result;
    }

    private static BufferedImage removeOuterBackground(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage argb = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = argb.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        // Sample corner color to decide whether background is white-ish or black-ish
        int cornerRgb = argb.getRGB(0, 0);
        int cr = (cornerRgb >> 16) & 0xFF;
        int cg = (cornerRgb >> 8) & 0xFF;
        int cb = cornerRgb & 0xFF;
        boolean removeLight = (cr + cg + cb) / 3 > 128;

        boolean[] visited = new boolean[w * h];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        int[] seeds = {
            0, w - 1, (h - 1) * w, (h - 1) * w + (w - 1),
            w / 2, (h - 1) * w + w / 2, (h / 2) * w, (h / 2) * w + (w - 1)
        };
        for (int idx : seeds) {
            if (!visited[idx]) {
                visited[idx] = true;
                queue.add(idx);
            }
        }

        while (!queue.isEmpty()) {
            int idx = queue.poll();
            int x = idx % w;
            int y = idx / w;
            int rgb = argb.getRGB(x, y);
            int r = (rgb >> 16) & 0xFF;
            int gr = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;

            boolean isBg = removeLight
                ? (r >= 200 && gr >= 200 && b >= 200)
                : (r <= 18 && gr <= 18 && b <= 18);

            if (!isBg) {
                continue;
            }

            argb.setRGB(x, y, 0x00000000);

            if (x > 0 && !visited[idx - 1]) {
                visited[idx - 1] = true;
                queue.add(idx - 1);
            }
            if (x + 1 < w && !visited[idx + 1]) {
                visited[idx + 1] = true;
                queue.add(idx + 1);
            }
            if (y > 0 && !visited[idx - w]) {
                visited[idx - w] = true;
                queue.add(idx - w);
            }
            if (y + 1 < h && !visited[idx + w]) {
                visited[idx + w] = true;
                queue.add(idx + w);
            }
        }

        return argb;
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
