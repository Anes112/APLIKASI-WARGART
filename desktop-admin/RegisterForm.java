import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * RegisterForm.java
 * Form registrasi akun baru (username + password).
 * Setelah berhasil register, langsung buka Tambahdataformuser untuk isi data diri.
 */
public class RegisterForm extends JFrame {

    JTextField    usernameField;
    JPasswordField passwordField, confirmField;

    static final Color BG_DARK      = new Color(10, 12, 20);
    static final Color BG_CARD      = new Color(18, 22, 35);
    static final Color ACCENT       = new Color(99, 179, 237);
    static final Color ACCENT2      = new Color(154, 117, 234);
    static final Color TEXT_PRIMARY = new Color(236, 240, 255);
    static final Color TEXT_MUTED   = new Color(110, 120, 150);
    static final Color FIELD_BG     = new Color(26, 32, 50);
    static final Color FIELD_BORDER = new Color(45, 55, 80);
    static final Color SUCCESS      = new Color(72, 199, 142);

    public RegisterForm() {
        setTitle("WargaRT — Buat Akun");
        setSize(480, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD); g2.fillRect(0,0,getWidth(),getHeight());
                // Glow top-right
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f));
                g2.setColor(ACCENT2); g2.fillOval(getWidth()-180, -80, 300, 300);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.07f));
                g2.setColor(ACCENT); g2.fillOval(-60, getHeight()-200, 260, 260);
                g2.dispose();
            }
        };
        root.setLayout(new GridBagLayout());
        root.setBackground(BG_CARD);

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 50));

        // Header
        JLabel iconLbl = new JLabel("🏘");
        iconLbl.setFont(new Font("SansSerif", Font.PLAIN, 36));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel("Buat Akun Baru");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLbl.setForeground(TEXT_PRIMARY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel("Daftar sebagai warga RT");
        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subLbl.setForeground(TEXT_MUTED);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(iconLbl);
        formBox.add(Box.createVerticalStrut(8));
        formBox.add(titleLbl);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(subLbl);
        formBox.add(Box.createVerticalStrut(30));

        // Username
        formBox.add(lbl("Username"));
        formBox.add(Box.createVerticalStrut(6));
        usernameField = styledTextField("Pilih username unik Anda");
        formBox.add(usernameField);
        formBox.add(Box.createVerticalStrut(16));

        // Password
        formBox.add(lbl("Password"));
        formBox.add(Box.createVerticalStrut(6));
        passwordField = styledPass("Buat password minimal 6 karakter");
        formBox.add(passwordField);
        formBox.add(Box.createVerticalStrut(16));

        // Confirm Password
        formBox.add(lbl("Konfirmasi Password"));
        formBox.add(Box.createVerticalStrut(6));
        confirmField = styledPass("Ulangi password Anda");
        formBox.add(confirmField);
        formBox.add(Box.createVerticalStrut(28));

        // Register Button
        JButton daftarBtn = accentBtn("Daftar & Isi Data Diri  →");
        daftarBtn.addActionListener(e -> daftar());
        formBox.add(daftarBtn);
        formBox.add(Box.createVerticalStrut(16));

        // Back to login
        JButton backBtn = new JButton("← Sudah punya akun? Masuk");
        backBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backBtn.setForeground(ACCENT);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> { dispose(); new LoginForm(); });
        formBox.add(backBtn);

        root.add(formBox);
        add(root);

        confirmField.addActionListener(e -> daftar());
        setVisible(true);
    }

    private void daftar() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm  = new String(confirmField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            err("Semua field wajib diisi!"); return;
        }
        if (username.length() < 3) {
            err("Username minimal 3 karakter!"); return;
        }
        if (password.length() < 6) {
            err("Password minimal 6 karakter!"); return;
        }
        if (!password.equals(confirm)) {
            err("Konfirmasi password tidak cocok!"); return;
        }

        try {
            Connection conn = DBConnection.getConnection();

            // Cek duplikat username
            PreparedStatement cek = conn.prepareStatement(
                "SELECT id FROM users WHERE username=?");
            cek.setString(1, username);
            if (cek.executeQuery().next()) {
                err("Username '" + username + "' sudah digunakan.\nCoba username lain."); return;
            }

            // Insert user baru (role = 'user', nik belum ada dulu)
            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO users (username, password, role, nik) VALUES (?,?,'user',NULL)");
            ins.setString(1, username);
            ins.setString(2, password);
            ins.executeUpdate();

            // Sukses — langsung ke form isi data diri
            JOptionPane.showMessageDialog(this,
                "Akun berhasil dibuat! ✅\nSekarang lengkapi data diri Anda.",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            // Buka form tambah data dalam mode registrasi (linkUsername supaya NIK tersimpan ke users)
            new Tambahdataformuser(null, username);

        } catch (Exception ex) {
            err("Koneksi database gagal."); ex.printStackTrace();
        }
    }

    private void err(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledTextField(String hint) {
        JTextField f = new JTextField();
        style(f, hint); return f;
    }

    private JPasswordField styledPass(String hint) {
        JPasswordField f = new JPasswordField();
        style(f, hint); return f;
    }

    private void style(JTextField f, String hint) {
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(TEXT_PRIMARY); f.setBackground(FIELD_BG);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LoginForm.RoundBorder(FIELD_BORDER, 10),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.putClientProperty("JTextField.placeholderText", hint);
    }

    private JButton accentBtn(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0,
                    getModel().isRollover() ? ACCENT.brighter() : ACCENT, getWidth(),0, ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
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
}
