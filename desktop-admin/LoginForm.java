import java.awt.*;
import java.awt.geom.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginForm extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;

    static final Color BG_DARK      = new Color(10, 12, 20);
    static final Color BG_CARD      = new Color(18, 22, 35);
    static final Color ACCENT       = new Color(99, 179, 237);
    static final Color ACCENT2      = new Color(154, 117, 234);
    static final Color TEXT_PRIMARY = new Color(236, 240, 255);
    static final Color TEXT_MUTED   = new Color(110, 120, 150);
    static final Color FIELD_BG     = new Color(26, 32, 50);
    static final Color FIELD_BORDER = new Color(45, 55, 80);

    public LoginForm() {
        setTitle("WargaRT — Login");
        setSize(920, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(BG_DARK);

        JPanel leftPanel = buildBrandingPanel();
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(BG_CARD);
        rightPanel.setLayout(new GridBagLayout());

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setBorder(BorderFactory.createEmptyBorder(0, 48, 0, 48));

        JLabel welcome = new JLabel("Selamat datang kembali");
        welcome.setFont(new Font("SansSerif", Font.PLAIN, 13));
        welcome.setForeground(TEXT_MUTED);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel("Masuk ke Akun");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLbl.setForeground(TEXT_PRIMARY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(welcome);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(titleLbl);
        formBox.add(Box.createVerticalStrut(32));

        formBox.add(fieldLabel("Username"));
        formBox.add(Box.createVerticalStrut(6));
        usernameField = styledTextField("Masukkan username Anda");
        formBox.add(usernameField);
        formBox.add(Box.createVerticalStrut(18));

        formBox.add(fieldLabel("Password"));
        formBox.add(Box.createVerticalStrut(6));
        passwordField = styledPasswordField("Masukkan password Anda");
        formBox.add(passwordField);
        formBox.add(Box.createVerticalStrut(28));

        JButton loginBtn = accentButton("Masuk  →");
        loginBtn.addActionListener(e -> login());
        formBox.add(loginBtn);
        formBox.add(Box.createVerticalStrut(14));

        formBox.add(divider());
        formBox.add(Box.createVerticalStrut(14));

        JButton registerBtn = outlineButton("Desktop ini khusus admin");
        registerBtn.setEnabled(false);
        formBox.add(registerBtn);
        formBox.add(Box.createVerticalStrut(22));

        JLabel footer = new JLabel("© 2025 Sistem Manajemen Warga RT");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(TEXT_MUTED);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBox.add(footer);

        rightPanel.add(formBox);
        root.add(leftPanel);
        root.add(rightPanel);
        add(root);

        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> login());

        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            showErr("Username dan password wajib diisi.");
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, role, nik FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String role = rs.getString("role");
                if ("admin".equals(role)) {
                    dispose();
                    new AdminDashboard(rs.getInt("id"), username);
                } else {
                    showErr("Aplikasi desktop hanya untuk admin RT.\nSilakan gunakan aplikasi Android untuk akun warga.");
                }
            } else {
                showErr("Username atau password salah.");
            }
        } catch (Exception ex) {
            showErr("Koneksi database gagal.");
            ex.printStackTrace();
        }
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    // ─── COMPONENT BUILDERS ───────────────────────────────────────────────────

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styledTextField(String hint) {
        JTextField f = new JTextField();
        applyFieldStyle(f, hint);
        return f;
    }

    private JPasswordField styledPasswordField(String hint) {
        JPasswordField f = new JPasswordField();
        applyFieldStyle(f, hint);
        return f;
    }

    private void applyFieldStyle(JTextField f, String hint) {
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(TEXT_PRIMARY);
        f.setBackground(FIELD_BG);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(FIELD_BORDER, 10),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.putClientProperty("JTextField.placeholderText", hint);
    }

    private JButton accentButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0,
                    getModel().isRollover() ? ACCENT.brighter() : ACCENT,
                    getWidth(), 0, ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setFont(getFont()); g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JButton outlineButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()
                    ? new Color(99,179,237,30) : new Color(0,0,0,0));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(FIELD_BORDER); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1,1,getWidth()-3,getHeight()-3,10,10);
                g2.setFont(getFont()); g2.setColor(TEXT_PRIMARY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JPanel divider() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        JSeparator s1 = new JSeparator(); s1.setForeground(FIELD_BORDER);
        p.add(s1, c);
        JLabel lbl = new JLabel("  atau  ");
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(TEXT_MUTED);
        c.weightx = 0; p.add(lbl, c);
        JSeparator s2 = new JSeparator(); s2.setForeground(FIELD_BORDER);
        c.weightx = 1; p.add(s2, c);
        return p;
    }

    // ─── BRANDING PANEL ───────────────────────────────────────────────────────

    private JPanel buildBrandingPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint bg = new GradientPaint(
                    0,0, new Color(12,16,35), getWidth(), getHeight(), new Color(22,12,45));
                g2.setPaint(bg); g2.fillRect(0,0,getWidth(),getHeight());
                // Glow orbs
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
                g2.setColor(ACCENT); g2.fillOval(-80,-80,320,320);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
                g2.setColor(ACCENT2); g2.fillOval(getWidth()-160, getHeight()-160, 300, 300);
                // Dot grid
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
                g2.setColor(Color.WHITE);
                for (int x=24; x<getWidth(); x+=30)
                    for (int y=24; y<getHeight(); y+=30)
                        g2.fillOval(x,y,2,2);
                g2.dispose();
            }
        };
        panel.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.CENTER;

        c.gridy = 0;
        JLabel icon = new JLabel("🏘");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 56));
        panel.add(icon, c);

        c.gridy = 1; c.insets = new Insets(10,0,0,0);
        JLabel appName = new JLabel("WargaRT");
        appName.setFont(new Font("SansSerif", Font.BOLD, 38));
        appName.setForeground(TEXT_PRIMARY);
        panel.add(appName, c);

        c.gridy = 2; c.insets = new Insets(10,30,0,30);
        JLabel tagline = new JLabel(
            "<html><div style='text-align:center;'>Platform digital pengelolaan<br>data warga RT yang modern</div></html>",
            SwingConstants.CENTER);
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tagline.setForeground(new Color(120, 150, 200));
        panel.add(tagline, c);

        c.gridy = 3; c.insets = new Insets(28,0,0,0);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        badges.setOpaque(false);
        for (String b : new String[]{"✓  Aman", "✓  Mudah", "✓  Cepat"}) {
            JLabel badge = new JLabel(b) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(99,179,237,25));
                    g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                    g2.setColor(new Color(99,179,237,70));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                    super.paintComponent(g);
                }
            };
            badge.setFont(new Font("SansSerif", Font.PLAIN, 12));
            badge.setForeground(ACCENT);
            badge.setBorder(BorderFactory.createEmptyBorder(5,14,5,14));
            badge.setOpaque(false);
            badges.add(badge);
        }
        panel.add(badges, c);

        c.gridy = 4; c.insets = new Insets(20,0,0,0);
        JLabel ver = new JLabel("v2.0  —  2025");
        ver.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ver.setForeground(new Color(70,90,130));
        panel.add(ver, c);

        return panel;
    }

    // ─── ROUND BORDER ─────────────────────────────────────────────────────────
    static class RoundBorder extends AbstractBorder {
        Color c; int r;
        RoundBorder(Color c, int r) { this.c = c; this.r = r; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x,y,w-1,h-1,r,r);
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(1,1,1,1); }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        Theme.applyGlobalUI(); SwingUtilities.invokeLater(() -> new LoginForm());
    }
}
