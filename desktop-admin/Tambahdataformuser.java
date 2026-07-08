import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;

public class Tambahdataformuser extends JFrame {

    JTextField nikField, namaField, tempatLahirField, alamatField, pekerjaanField, berlakuField, noKKField;
    JSpinner tanggalLahirSpinner;
    JComboBox<String> jkBox, agamaBox, statusBox, kewarganegaraanBox, hubunganBox;
    JLabel fotoLabel, fotoPreview;
    String fotoPath = "";
    String registeredUsername;

    public Tambahdataformuser(JFrame parentFrame) {
        this(parentFrame, null);
    }

    public Tambahdataformuser(JFrame parentFrame, String username) {
        this.registeredUsername = username;
        boolean fromRegister = username != null;

        setTitle("Tambah Data Warga");
        setSize(980, 820);
        setMinimumSize(new Dimension(900, 720));
        setLocationRelativeTo(parentFrame);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_BASE);

        initFields();

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = Theme.cardPanel(new BorderLayout(12, 0), new Insets(20, 24, 20, 24));
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(Theme.label(fromRegister ? "Lengkapi Data Diri" : "Tambah Data Warga", Theme.FONT_HEADING, Theme.TEXT_PRIMARY));
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(Theme.label(
            fromRegister ? "Lengkapi profil warga untuk menyelesaikan pendaftaran akun." : "Data warga baru akan langsung masuk ke sistem administrasi RT.",
            Theme.FONT_SMALL,
            Theme.TEXT_MUTED));
        header.add(headerText, BorderLayout.WEST);

        JPanel body = new JPanel(new GridLayout(1, 2, 18, 0));
        body.setOpaque(false);

        JPanel identityCard = Theme.cardPanel(new BorderLayout(0, 18), new Insets(22, 22, 22, 22));
        identityCard.add(sectionTitle("Identitas Utama", "Data dasar yang paling sering dipakai di surat dan arsip."), BorderLayout.NORTH);
        identityCard.add(buildIdentityForm(), BorderLayout.CENTER);

        JPanel profileCard = Theme.cardPanel(new BorderLayout(0, 18), new Insets(22, 22, 22, 22));
        profileCard.add(sectionTitle("Informasi Tambahan", "Lengkapi data keluarga, status, dan foto pendukung."), BorderLayout.NORTH);
        profileCard.add(buildProfileForm(), BorderLayout.CENTER);

        body.add(identityCard);
        body.add(profileCard);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setOpaque(false);
        bodyWrap.add(body, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollPane(bodyWrap);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG_BASE);

        String buttonText = fromRegister ? "Selesaikan Pendaftaran" : "Simpan Data Warga";
        JButton simpanBtn = Theme.button(buttonText, fromRegister ? Theme.SUCCESS : Theme.ACCENT);
        simpanBtn.setFont(Theme.FONT_SUBHEAD);
        simpanBtn.setPreferredSize(new Dimension(0, 52));
        simpanBtn.addActionListener(e -> simpan());

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(simpanBtn, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
        setVisible(true);
    }

    private void initFields() {
        nikField = styledField();
        namaField = styledField();
        tempatLahirField = styledField();
        alamatField = styledField();
        pekerjaanField = styledField();
        berlakuField = styledField();
        noKKField = styledField();

        tanggalLahirSpinner = new JSpinner(new SpinnerDateModel());
        tanggalLahirSpinner.setEditor(new JSpinner.DateEditor(tanggalLahirSpinner, "yyyy-MM-dd"));
        tanggalLahirSpinner.setPreferredSize(new Dimension(0, 42));
        tanggalLahirSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        tanggalLahirSpinner.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 14),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        styleSpinner();

        jkBox = styledCombo(new String[]{"Laki-laki", "Perempuan"});
        agamaBox = styledCombo(new String[]{"Islam", "Kristen", "Katolik", "Hindu", "Buddha", "Konghucu"});
        statusBox = styledCombo(new String[]{"Belum Kawin", "Kawin", "Cerai Hidup", "Cerai Mati"});
        kewarganegaraanBox = styledCombo(new String[]{"WNI", "WNA"});
        hubunganBox = styledCombo(new String[]{"Kepala Keluarga", "Suami", "Istri", "Anak", "Menantu", "Cucu", "Orang Tua", "Mertua", "Anggota Keluarga", "Lainnya"});

        fotoPreview = new JLabel("Belum ada foto", SwingConstants.CENTER);
        fotoPreview.setPreferredSize(new Dimension(180, 220));
        fotoPreview.setOpaque(true);
        fotoPreview.setBackground(Theme.BG_FIELD);
        fotoPreview.setForeground(Theme.TEXT_MUTED);
        fotoPreview.setBorder(new Theme.RoundBorder(Theme.BORDER, 18));
        fotoPreview.setFont(Theme.FONT_SMALL);

        fotoLabel = Theme.label("Belum ada file dipilih", Theme.FONT_SMALL, Theme.TEXT_MUTED);
    }

    private JPanel buildIdentityForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(row("NIK", nikField));
        form.add(row("Nama lengkap", namaField));
        form.add(row("Tempat lahir", tempatLahirField));
        form.add(row("Tanggal lahir", tanggalLahirSpinner));
        form.add(row("Jenis kelamin", jkBox));
        form.add(row("Alamat", alamatField));
        form.add(row("Agama", agamaBox));
        return form;
    }

    private JPanel buildProfileForm() {
        JButton uploadFotoBtn = Theme.button("Pilih Foto", Theme.BG_ELEVATED);
        uploadFotoBtn.setPreferredSize(new Dimension(140, 42));
        uploadFotoBtn.addActionListener(e -> pilihFoto());

        JButton hapusFotoBtn = Theme.button("Hapus Foto", Theme.DANGER);
        hapusFotoBtn.setPreferredSize(new Dimension(140, 42));
        hapusFotoBtn.addActionListener(e -> hapusFoto());

        JPanel photoActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        photoActions.setOpaque(false);
        photoActions.add(uploadFotoBtn);
        photoActions.add(hapusFotoBtn);

        JPanel photoPanel = new JPanel();
        photoPanel.setOpaque(false);
        photoPanel.setLayout(new BoxLayout(photoPanel, BoxLayout.Y_AXIS));
        fotoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        fotoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoPanel.add(fotoPreview);
        photoPanel.add(Box.createVerticalStrut(8));
        photoPanel.add(fotoLabel);
        photoPanel.add(Box.createVerticalStrut(12));
        photoPanel.add(photoActions);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(row("Status perkawinan", statusBox));
        form.add(row("Pekerjaan", pekerjaanField));
        form.add(row("Kewarganegaraan", kewarganegaraanBox));
        form.add(row("Berlaku hingga", berlakuField));
        form.add(row("Nomor KK", noKKField));
        form.add(row("Status hubungan", hubunganBox));
        form.add(row("Foto warga", photoPanel));
        return form;
    }

    private JPanel sectionTitle(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(Theme.label(title, Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY));
        panel.add(Box.createVerticalStrut(4));
        panel.add(Theme.label(subtitle, Theme.FONT_SMALL, Theme.TEXT_MUTED));
        return panel;
    }

    private JTextField styledField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(0, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setFont(Theme.FONT_BODY);
        field.setBackground(Theme.BG_FIELD);
        field.setForeground(Theme.TEXT_PRIMARY);
        field.setCaretColor(Theme.ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 14),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return field;
    }

    private JComboBox<String> styledCombo(String[] values) {
        JComboBox<String> combo = new JComboBox<>(values);
        combo.setPreferredSize(new Dimension(0, 42));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        combo.setFont(Theme.FONT_BODY);
        combo.setBackground(Theme.BG_FIELD);
        combo.setForeground(Theme.TEXT_PRIMARY);
        combo.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 14),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBackground(isSelected ? Theme.ACCENT_SOFT : Theme.BG_SURFACE);
                lbl.setForeground(Theme.TEXT_PRIMARY);
                lbl.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                return lbl;
            }
        });
        return combo;
    }

    private void styleSpinner() {
        tanggalLahirSpinner.setBackground(Theme.BG_FIELD);
        JComponent spinnerEditor = tanggalLahirSpinner.getEditor();
        if (spinnerEditor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) spinnerEditor).getTextField();
            tf.setBackground(Theme.BG_FIELD);
            tf.setForeground(Theme.TEXT_PRIMARY);
            tf.setCaretColor(Theme.ACCENT);
            tf.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        }
    }

    private JPanel row(String label, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        p.add(Theme.label(label, Theme.FONT_LABEL, Theme.TEXT_SECONDARY), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void simpan() {
        String nik = nikField.getText().trim();
        if (nik.isEmpty() || namaField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIK dan nama wajib diisi.");
            return;
        }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement cek = conn.prepareStatement("SELECT nik FROM warga WHERE nik=?");
            cek.setString(1, nik);
            if (cek.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "NIK sudah terdaftar. Gunakan NIK yang berbeda.", "NIK Duplikat", JOptionPane.WARNING_MESSAGE);
                return;
            }
            PreparedStatement ps = conn.prepareStatement("INSERT INTO warga VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
            String tgl = new SimpleDateFormat("yyyy-MM-dd").format(tanggalLahirSpinner.getValue());
            ps.setString(1, nik);
            ps.setString(2, namaField.getText().trim());
            ps.setString(3, tempatLahirField.getText().trim());
            ps.setString(4, tgl);
            ps.setString(5, jkBox.getSelectedItem().toString());
            ps.setString(6, alamatField.getText().trim());
            ps.setString(7, agamaBox.getSelectedItem().toString());
            ps.setString(8, statusBox.getSelectedItem().toString());
            ps.setString(9, pekerjaanField.getText().trim());
            ps.setString(10, kewarganegaraanBox.getSelectedItem().toString());
            ps.setString(11, berlakuField.getText().trim());
            ps.setString(12, fotoPath);
            ps.setString(13, noKKField.getText().trim());
            ps.setString(14, hubunganBox.getSelectedItem().toString());
            ps.executeUpdate();

            if (registeredUsername != null) {
                PreparedStatement upd = conn.prepareStatement("UPDATE users SET nik=? WHERE username=?");
                upd.setString(1, nik);
                upd.setString(2, registeredUsername);
                upd.executeUpdate();
                JOptionPane.showMessageDialog(this, "Pendaftaran selesai. Silakan login dengan akun Anda.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new LoginForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data warga berhasil ditambahkan.");
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File src = fc.getSelectedFile();
                File dir = new File("uploads");
                if (!dir.exists()) dir.mkdir();
                String nn = System.currentTimeMillis() + "_" + src.getName();
                File dest = new File(dir, nn);
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                fotoPath = dest.getPath();
                tampilPreview();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memilih foto: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void hapusFoto() {
        if (fotoPath != null && !fotoPath.isEmpty()) {
            File f = new File(fotoPath);
            if (f.exists()) f.delete();
        }
        fotoPath = "";
        tampilPreview();
    }

    private void tampilPreview() {
        if (fotoPath != null && !fotoPath.isEmpty()) {
            Image img = new ImageIcon(fotoPath).getImage().getScaledInstance(180, 220, Image.SCALE_SMOOTH);
            fotoPreview.setIcon(new ImageIcon(img));
            fotoPreview.setText("");
            fotoLabel.setText(new File(fotoPath).getName());
        } else {
            fotoPreview.setIcon(null);
            fotoPreview.setText("Belum ada foto");
            fotoLabel.setText("Belum ada file dipilih");
        }
    }
}
