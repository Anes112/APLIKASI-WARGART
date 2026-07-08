import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class Theme {

    public static final Color BG_BASE        = new Color(243, 246, 250);
    public static final Color BG_SURFACE     = new Color(255, 255, 255);
    public static final Color BG_ELEVATED    = new Color(235, 241, 247);
    public static final Color BG_FIELD       = new Color(248, 250, 252);
    public static final Color BG_SIDEBAR     = new Color(246, 249, 252);
    public static final Color BORDER         = new Color(216, 224, 233);
    public static final Color BORDER_STRONG  = new Color(195, 208, 220);
    public static final Color SHADOW         = new Color(21, 36, 56, 18);

    public static final Color ACCENT         = new Color(39, 110, 241);
    public static final Color ACCENT_DARK    = new Color(29, 88, 194);
    public static final Color ACCENT_SOFT    = new Color(226, 237, 255);
    public static final Color SUCCESS        = new Color(45, 166, 103);
    public static final Color WARNING        = new Color(217, 139, 36);
    public static final Color DANGER         = new Color(215, 83, 74);
    public static final Color PURPLE         = new Color(110, 92, 214);

    public static final Color TEXT_PRIMARY   = new Color(26, 39, 56);
    public static final Color TEXT_SECONDARY = new Color(88, 104, 126);
    public static final Color TEXT_MUTED     = new Color(131, 145, 165);

    public static final Font FONT_TITLE      = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_HEADING    = new Font("SansSerif", Font.BOLD, 19);
    public static final Font FONT_SUBHEAD    = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY       = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_SMALL      = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_LABEL      = new Font("SansSerif", Font.BOLD, 12);

    public static JButton button(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill = getModel().isPressed() ? bg.darker() : (getModel().isRollover() ? brighten(bg, 0.03f) : bg);
                boolean outlined = bg.equals(BG_ELEVATED) || bg.equals(BG_SURFACE);

                g2.setColor(SHADOW);
                g2.fillRoundRect(1, 3, getWidth() - 3, getHeight() - 4, 18, 18);

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 18, 18);

                g2.setColor(outlined ? BORDER_STRONG : new Color(255, 255, 255, 70));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 18, 18);

                g2.setFont(getFont());
                g2.setColor(idealText(fill));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2 - 1;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setFont(FONT_BODY);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setForeground(idealText(bg));
        return btn;
    }

    public static JTextField field(String hint) {
        JTextField f = new JTextField();
        styleField(f, hint);
        return f;
    }

    public static JPasswordField passField(String hint) {
        JPasswordField f = new JPasswordField();
        styleField(f, hint);
        return f;
    }

    private static void styleField(JTextField f, String hint) {
        f.setFont(FONT_BODY);
        f.setForeground(TEXT_PRIMARY);
        f.setBackground(BG_FIELD);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_STRONG, 16),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.putClientProperty("JTextField.placeholderText", hint);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JPanel panel(Color bg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        return p;
    }

    public static JPanel cardPanel(LayoutManager layout, Insets padding) {
        JPanel p = new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SHADOW);
                g2.fillRoundRect(1, 3, getWidth() - 4, getHeight() - 4, 24, 24);
                g2.setColor(BG_SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 3, 24, 24);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 3, 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
        return p;
    }

    public static JSeparator separator() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public static JButton sidebarBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean active = getModel().isRollover() || getModel().isSelected();
                if (active) {
                    g2.setColor(ACCENT_SOFT);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(10, 10, 4, getHeight() - 20, 4, 4);
                }

                g2.setFont(getFont());
                g2.setColor(active ? TEXT_PRIMARY : TEXT_SECONDARY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), 24, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }

    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(BG_BASE);
        sp.getViewport().setBackground(BG_BASE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setUI(new SoftScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SoftScrollBarUI());
        return sp;
    }

    public static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        public RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    static class SoftScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(196, 207, 220);
            trackColor = BG_ELEVATED;
        }

        @Override protected JButton createDecreaseButton(int orientation) {
            return invisibleBtn();
        }

        @Override protected JButton createIncreaseButton(int orientation) {
            return invisibleBtn();
        }

        private JButton invisibleBtn() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? ACCENT : thumbColor);
            g2.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 10, 10);
            g2.dispose();
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    public static void applyGlobalUI() {
        UIManager.put("Panel.background", BG_BASE);
        UIManager.put("OptionPane.background", BG_SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", Color.WHITE);

        UIManager.put("ComboBox.background", BG_FIELD);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT_SOFT);
        UIManager.put("ComboBox.selectionForeground", TEXT_PRIMARY);
        UIManager.put("ComboBox.buttonBackground", BG_FIELD);
        UIManager.put("ComboBox.disabledBackground", BG_FIELD);
        UIManager.put("ComboBox.listBackground", BG_SURFACE);
        UIManager.put("ComboBox.listForeground", TEXT_PRIMARY);

        UIManager.put("TextField.background", BG_FIELD);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", ACCENT);

        UIManager.put("TextArea.background", BG_FIELD);
        UIManager.put("TextArea.foreground", TEXT_PRIMARY);

        UIManager.put("Spinner.background", BG_FIELD);
        UIManager.put("Spinner.foreground", TEXT_PRIMARY);
        UIManager.put("Spinner.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("FormattedTextField.background", BG_FIELD);
        UIManager.put("FormattedTextField.foreground", TEXT_PRIMARY);
        UIManager.put("FormattedTextField.caretForeground", ACCENT);

        UIManager.put("Table.background", BG_SURFACE);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", new Color(57, 123, 247, 45));
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);

        UIManager.put("TableHeader.background", BG_ELEVATED);
        UIManager.put("TableHeader.foreground", TEXT_PRIMARY);
        UIManager.put("TableHeader.font", FONT_SUBHEAD);

        UIManager.put("List.background", BG_SURFACE);
        UIManager.put("List.foreground", TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", ACCENT_SOFT);
        UIManager.put("List.selectionForeground", TEXT_PRIMARY);

        UIManager.put("ScrollPane.background", BG_BASE);
        UIManager.put("Viewport.background", BG_BASE);
        UIManager.put("Dialog.background", BG_SURFACE);
        UIManager.put("Label.foreground", TEXT_PRIMARY);

        UIManager.put("TabbedPane.background", BG_BASE);
        UIManager.put("TabbedPane.foreground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected", BG_SURFACE);
        UIManager.put("TabbedPane.selectedForeground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.unselectedForeground", TEXT_SECONDARY);
        UIManager.put("TabbedPane.tabAreaBackground", BG_BASE);
        UIManager.put("TabbedPane.contentAreaColor", BG_BASE);
        UIManager.put("TabbedPane.light", BG_ELEVATED);
        UIManager.put("TabbedPane.shadow", BORDER);
        UIManager.put("TabbedPane.darkShadow", BORDER);
        UIManager.put("TabbedPane.focus", ACCENT);
    }

    private static Color brighten(Color c, float amount) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * amount));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * amount));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * amount));
        return new Color(r, g, b, c.getAlpha());
    }

    private static Color idealText(Color bg) {
        double luminance = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255d;
        return luminance > 0.72 ? TEXT_PRIMARY : Color.WHITE;
    }
}
