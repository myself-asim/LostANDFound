package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UITheme {
    public static final Color BG = Color.decode("#F6F8F7");
    public static final Color SIDEBAR = Color.decode("#FBFCFB");
    public static final Color PRIMARY = Color.decode("#2F7D6D");
    public static final Color PRIMARY_DARK = Color.decode("#256B5D");
    public static final Color SECONDARY = Color.decode("#6B7280");
    public static final Color TEXT = Color.decode("#1F2937");
    public static final Color BORDER = Color.decode("#DCE5E2");
    public static final Color CARD = Color.decode("#FFFFFF");
    public static final Color SUCCESS = Color.decode("#3A9D6B");
    public static final Color WARNING = Color.decode("#D89A3A");
    public static final Color DANGER = Color.decode("#D9655F");
    public static final Color MUTED = Color.decode("#8A9490");

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 13);

    private UITheme() {}

    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, PRIMARY, Color.WHITE);
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, CARD, TEXT);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, DANGER, Color.WHITE);
        return btn;
    }

    public static JButton successButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, SUCCESS, Color.WHITE);
        return btn;
    }

    private static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        styleTextField(field);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        styleTextField(field);
        return field;
    }

    private static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE_FONT);
        label.setForeground(SECONDARY);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(223, 238, 233));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(LABEL_FONT);
        header.setBackground(new Color(244, 248, 246));
        header.setForeground(TEXT);
        header.setBorder(new LineBorder(BORDER));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBackground(CARD);
        renderer.setForeground(TEXT);
        renderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, renderer);
    }

    public static JScrollPane scrollPane(Component comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(CARD);
        sp.getVerticalScrollBar().setUI(new AnimatedScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new AnimatedScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setBackground(BG);
        sp.getHorizontalScrollBar().setBackground(BG);
        sp.setBackground(CARD);
        return sp;
    }

    public static JComponent logoBadge(int size) {
        // Try to load the project logo image; fall back to drawn logo if missing.
        java.io.File logoFile = new java.io.File("Logo/Lost&Found Logo.jpg");
        if (!logoFile.exists()) {
            logoFile = new java.io.File("logo/Lost&Found Logo.jpg");
        }
        final java.io.File resolvedLogo = logoFile;
        final Image[] imageHolder = new Image[1];
        if (resolvedLogo.exists()) {
            ImageIcon icon = new ImageIcon(resolvedLogo.getPath());
            if (icon.getIconWidth() > 0) {
                imageHolder[0] = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
            }
        }

        return new JComponent() {
            private float pulse = 0f;
            private boolean up = true;
            private final Timer timer = new Timer(40, e -> {
                pulse += up ? 0.02f : -0.02f;
                if (pulse >= 1f) { pulse = 1f; up = false; }
                if (pulse <= 0f) { pulse = 0f; up = true; }
                repaint();
            });
            {
                setPreferredSize(new Dimension(size, size));
                setMinimumSize(new Dimension(size, size));
                setOpaque(false);
                timer.start();
                addHierarchyListener(e -> {
                    if (isShowing()) { if (!timer.isRunning()) timer.start(); }
                    else { if (timer.isRunning()) timer.stop(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                int s = Math.min(getWidth(), getHeight());
                int pad = 2;
                int d = s - pad * 2;
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;

                // Soft glow behind logo
                int glow = (int) (3 + pulse * 3);
                g2.setColor(new Color(47, 125, 109, 28));
                g2.fillOval(x - glow, y - glow, d + glow * 2, d + glow * 2);

                if (imageHolder[0] != null) {
                    // Rounded clip for the logo image
                    java.awt.Shape oldClip = g2.getClip();
                    g2.setClip(new java.awt.geom.RoundRectangle2D.Float(x, y, d, d, 18, 18));
                    g2.drawImage(imageHolder[0], x, y, d, d, this);
                    g2.setClip(oldClip);
                    g2.setColor(new Color(210, 226, 220));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(new java.awt.geom.RoundRectangle2D.Float(x, y, d, d, 18, 18));
                } else {
                    // Fallback drawn logo
                    g2.setColor(new Color(255, 255, 255, 240));
                    g2.fillOval(x, y, d, d);
                    g2.setColor(new Color(210, 226, 220));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawOval(x, y, d, d);
                    int cx = x + d/2 - 2;
                    int cy = y + d/2 - 2;
                    int r = (int) (d * 0.20);
                    g2.setColor(PRIMARY);
                    g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawOval(cx - r, cy - r, r*2, r*2);
                    g2.drawLine(cx + (int)(r*0.7), cy + (int)(r*0.7), cx + r + 8, cy + r + 8);
                }
                g2.dispose();
            }
        };
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
