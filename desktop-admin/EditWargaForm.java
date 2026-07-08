import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class EditWargaForm extends JFrame {

    JTextField nikField, namaField, tempatLahirField, alamatField, pekerjaanField, berlakuField, noKKField;
    JSpinner tanggalLahirSpinner;
    JComboBox<String> jkBox, agamaBox, statusBox, kewarganegaraanBox, hubunganBox;
    JLabel fotoPreview, fotoInfo;
    String fotoPath = "", oldFotoPath = "";

    public EditWargaForm(AdminDashboard parent, String nik) {
        setTitle("Edit Data Warga");
        setSize(980, 820);
        setMinimumSize(new Dimension(900, 720));
        setLocationRelativeTo(parent);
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
        headerText.add(Theme.label("Edit Data Warga", Theme.FONT_HEADING, Theme.TEXT_PRIMARY));
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(Theme.label("Perbarui identitas, informasi keluarga, dan dokumen pendukung warga.", Theme.FONT_SMALL, Theme.TEXT_MUTED));
        header.add(headerText, BorderLayout.WEST);

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);

        JPanel leftCard = Theme.cardPanel(new BorderLayout(0, 18), new Insets(22, 22, 22, 22));
        leftCard.add(sectionTitle("Identitas Warga", "Bagian ini berisi data utama yang dipakai di seluruh modul."), BorderLayout.NORTH);
        leftCard.add(buildMainForm(), BorderLayout.CENTER);

        JPanel rightCard = Theme.cardPanel(new BorderLayout(0, 18), new Insets(22, 22, 22, 22));
        rightCard.add(sectionTitle("Status dan Dokumen", "Kelola informasi keluarga dan foto yang tersimpan."), BorderLayout.NORTH);
        rightCard.add(buildSideForm(), BorderLayout.CENTER);

        content.add(leftCard);
        content.add(rightCard);

        JPanel contentWrap = new JPanel(new BorderLayout());
        contentWrap.setOpaque(false);
        contentWrap.add(content, BorderLayout.NORTH);

        JScrollPane scroll = Theme.scrollPane(contentWrap);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG_BASE);

        JButton updateBtn = Theme.button("Simpan Perubahan", Theme.SUCCESS);
        updateBtn.setFont(Theme.FONT_SUBHEAD);
        updateBtn.setPreferredSize(new Dimension(0, 52));

        loadData(nik);

        updateBtn.addActionListener(e -> {
            try {
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE warga SET nama=?,tempat_lahir=?,tanggal_lahir=?,jenis_kelamin=?,alamat=?,agama=?,status_perkawinan=?,pekerjaan=?,kewarganegaraan=?,berlaku_hingga=?,foto=?,no_kk=?,status_hubungan=? WHERE nik=?");
                String tgl = new SimpleDateFormat("yyyy-MM-dd").format(tanggalLahirSpinner.getValue());
                ps.setString(1, namaField.getText().trim());
                ps.setString(2, tempatLahirField.getText().trim());
                ps.setString(3, tgl);
                ps.setString(4, jkBox.getSelectedItem().toString());
                ps.setString(5, alamatField.getText().trim());
                ps.setString(6, agamaBox.getSelectedItem().toString());
                ps.setString(7, statusBox.getSelectedItem().toString());
                ps.setString(8, pekerjaanField.getText().trim());
                ps.setString(9, kewarganegaraanBox.getSelectedItem().toString());
                ps.setString(10, berlakuField.getText().trim());
                ps.setString(11, fotoPath);
                ps.setString(12, noKKField.getText().trim());
                ps.setString(13, hubunganBox.getSelectedItem().toString());
                ps.setString(14, nikField.getText().trim());
                ps.executeUpdate();

                if (oldFotoPath != null && !oldFotoPath.isEmpty() && !oldFotoPath.equals(fotoPath)) {
                    File oldFile = new File(oldFotoPath);
                    if (oldFile.exists()) oldFile.delete();
                }

                JOptionPane.showMessageDialog(this, "Data warga berhasil diperbarui.");
                parent.refreshWargaTable();
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan perubahan: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(updateBtn, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
        setVisible(true);
    }

    private void initFields() {
        nikField = styledField();
        nikField.setEditable(false);
        nikField.setBackground(Theme.BG_ELEVATED);
        nikField.setForeground(Theme.TEXT_MUTED);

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

        fotoPreview = new JLabel("Tidak ada foto", SwingConstants.CENTER);
        fotoPreview.setPreferredSize(new Dimension(180, 220));
        fotoPreview.setOpaque(true);
        fotoPreview.setBackground(Theme.BG_FIELD);
        fotoPreview.setForeground(Theme.TEXT_MUTED);
        fotoPreview.setBorder(new Theme.RoundBorder(Theme.BORDER, 18));
        fotoPreview.setFont(Theme.FONT_SMALL);

        fotoInfo = Theme.label("Belum ada file terpasang", Theme.FONT_SMALL, Theme.TEXT_MUTED);
    }

    private JPanel buildMainForm() {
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

    private JPanel buildSideForm() {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        JButton gantiFotoBtn = Theme.button("Ganti Foto", Theme.BG_ELEVATED);
        gantiFotoBtn.setPreferredSize(new Dimension(140, 42));
        gantiFotoBtn.addActionListener(e -> pilihFoto());

        JButton hapusFotoBtn = Theme.button("Hapus Foto", Theme.DANGER);
        hapusFotoBtn.setPreferredSize(new Dimension(140, 42));
        hapusFotoBtn.addActionListener(e -> hapusFoto());

        JPanel photoActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        photoActions.setOpaque(false);
        photoActions.add(gantiFotoBtn);
        photoActions.add(hapusFotoBtn);

        JPanel previewCard = new JPanel();
        previewCard.setOpaque(false);
        previewCard.setLayout(new BoxLayout(previewCard, BoxLayout.Y_AXIS));
        fotoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        fotoInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewCard.add(fotoPreview);
        previewCard.add(Box.createVerticalStrut(8));
        previewCard.add(fotoInfo);
        previewCard.add(Box.createVerticalStrut(12));
        previewCard.add(photoActions);

        wrapper.add(row("Status perkawinan", statusBox));
        wrapper.add(row("Pekerjaan", pekerjaanField));
        wrapper.add(row("Kewarganegaraan", kewarganegaraanBox));
        wrapper.add(row("Berlaku hingga", berlakuField));
        wrapper.add(row("Nomor KK", noKKField));
        wrapper.add(row("Status hubungan", hubunganBox));
        wrapper.add(row("Foto warga", previewCard));
        return wrapper;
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

    private void loadData(String nik) {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM warga WHERE nik=?");
            ps.setString(1, nik);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nikField.setText(rs.getString("nik"));
                namaField.setText(rs.getString("nama"));
                tempatLahirField.setText(rs.getString("tempat_lahir"));
                Date d = rs.getDate("tanggal_lahir");
                if (d != null) tanggalLahirSpinner.setValue(d);
                jkBox.setSelectedItem(rs.getString("jenis_kelamin"));
                alamatField.setText(rs.getString("alamat"));
                agamaBox.setSelectedItem(rs.getString("agama"));
                statusBox.setSelectedItem(rs.getString("status_perkawinan"));
                pekerjaanField.setText(rs.getString("pekerjaan"));
                kewarganegaraanBox.setSelectedItem(rs.getString("kewarganegaraan"));
                berlakuField.setText(rs.getString("berlaku_hingga"));
                noKKField.setText(rs.getString("no_kk"));
                hubunganBox.setSelectedItem(rs.getString("status_hubungan"));
                fotoPath = rs.getString("foto");
                oldFotoPath = fotoPath;
                tampilPreview();
            }
        } catch (Exception e) {
            e.printStackTrace();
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
        fotoPath = "";
        tampilPreview();
    }

    private void tampilPreview() {
        if (fotoPath != null && !fotoPath.isEmpty()) {
            Image img = new ImageIcon(fotoPath).getImage().getScaledInstance(180, 220, Image.SCALE_SMOOTH);
            fotoPreview.setIcon(new ImageIcon(img));
            fotoPreview.setText("");
            fotoInfo.setText(new File(fotoPath).getName());
        } else {
            fotoPreview.setIcon(null);
            fotoPreview.setText("Tidak ada foto");
            fotoInfo.setText("Belum ada file terpasang");
        }
    }
}
