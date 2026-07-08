import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.*;

public class BeritaPanel extends JPanel {

    JTable beritaTable;
    DefaultTableModel beritaModel;

    public BeritaPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_BASE);
        setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel header = Theme.cardPanel(new BorderLayout(), new Insets(16, 20, 16, 20));
        header.add(Theme.label("Kelola Berita RT", Theme.FONT_HEADING, Theme.TEXT_PRIMARY), BorderLayout.WEST);

        JPanel actionBar = Theme.cardPanel(new FlowLayout(FlowLayout.LEFT, 10, 0), new Insets(14, 16, 14, 16));
        JButton tambahBtn = Theme.button("Tambah Berita", Theme.SUCCESS);
        JButton editBtn = Theme.button("Edit", Theme.WARNING);
        JButton hapusBtn = Theme.button("Hapus", Theme.DANGER);
        for (JButton b : new JButton[]{tambahBtn, editBtn, hapusBtn}) {
            b.setPreferredSize(new Dimension(150, 42));
            actionBar.add(b);
        }

        String[] cols = {"ID", "Judul", "Isi Singkat", "Tanggal Posting", "Gambar"};
        beritaModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        beritaTable = new JTable(beritaModel);
        beritaTable.setRowHeight(46);
        beritaTable.setFont(Theme.FONT_BODY);
        beritaTable.setBackground(Theme.BG_SURFACE);
        beritaTable.setForeground(Theme.TEXT_PRIMARY);
        beritaTable.setGridColor(Theme.BORDER);
        beritaTable.setShowVerticalLines(false);
        beritaTable.setSelectionBackground(new Color(57, 123, 247, 46));
        beritaTable.setSelectionForeground(Theme.TEXT_PRIMARY);
        beritaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        beritaTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = beritaTable.getTableHeader();
        th.setFont(Theme.FONT_SUBHEAD);
        th.setBackground(Theme.BG_ELEVATED);
        th.setForeground(Theme.TEXT_PRIMARY);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        th.setPreferredSize(new Dimension(0, 44));

        beritaTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                setFont(Theme.FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) {
                    setBackground(new Color(57, 123, 247, 46));
                    setForeground(Theme.TEXT_PRIMARY);
                } else {
                    setBackground(r % 2 == 0 ? Theme.BG_SURFACE : Theme.BG_ELEVATED);
                    setForeground(Theme.TEXT_PRIMARY);
                }
                return this;
            }
        });

        beritaTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        beritaTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        beritaTable.getColumnModel().getColumn(2).setPreferredWidth(350);
        beritaTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        beritaTable.getColumnModel().getColumn(4).setPreferredWidth(180);

        JScrollPane tableScroll = Theme.scrollPane(beritaTable);
        tableScroll.setBorder(new Theme.RoundBorder(Theme.BORDER, 24));

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(actionBar, BorderLayout.NORTH);
        center.add(tableScroll, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        tambahBtn.addActionListener(e -> openForm(null));
        editBtn.addActionListener(e -> {
            int row = beritaTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(null, "Pilih berita dulu.");
                return;
            }
            openForm(beritaModel.getValueAt(row, 0).toString());
        });
        hapusBtn.addActionListener(e -> hapus());
        beritaTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = beritaTable.getSelectedRow();
                    if (r != -1) openForm(beritaModel.getValueAt(r, 0).toString());
                }
            }
        });

        loadData();
    }

    public void loadData() {
        beritaModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM berita ORDER BY tanggal_posting DESC");
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");
            while (rs.next()) {
                String isi = rs.getString("isi");
                String singkat = (isi != null && isi.length() > 80) ? isi.substring(0, 80) + "..." : isi;
                Timestamp ts = rs.getTimestamp("tanggal_posting");
                beritaModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("judul"),
                    singkat,
                    ts != null ? sdf.format(ts) : "-",
                    rs.getString("gambar") != null ? rs.getString("gambar") : "-"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hapus() {
        int row = beritaTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Pilih berita dulu.");
            return;
        }
        if (JOptionPane.showConfirmDialog(null, "Yakin hapus berita ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Connection conn = DBConnection.getConnection();
            String id = beritaModel.getValueAt(row, 0).toString();
            PreparedStatement gg = conn.prepareStatement("SELECT gambar FROM berita WHERE id=?");
            gg.setString(1, id);
            ResultSet rs = gg.executeQuery();
            String gp = rs.next() ? rs.getString("gambar") : null;
            conn.prepareStatement("DELETE FROM berita WHERE id=" + id).executeUpdate();
            if (gp != null && !gp.isEmpty()) {
                File f = new File(gp);
                if (f.exists()) f.delete();
            }
            JOptionPane.showMessageDialog(null, "Berita berhasil dihapus.");
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openForm(String id) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), id == null ? "Tambah Berita" : "Edit Berita", true);
        dlg.setSize(720, 660);
        dlg.setMinimumSize(new Dimension(680, 560));
        dlg.setLocationRelativeTo(null);
        dlg.setLayout(new BorderLayout(0, 12));
        dlg.getContentPane().setBackground(Theme.BG_BASE);
        dlg.getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel hdr = Theme.cardPanel(new BorderLayout(), new Insets(14, 20, 14, 20));
        hdr.add(Theme.label(id == null ? "Tambah Berita Baru" : "Edit Berita", Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY));

        JTextField judulField = new JTextField();
        judulField.setBackground(Theme.BG_FIELD);
        judulField.setForeground(Theme.TEXT_PRIMARY);
        judulField.setFont(Theme.FONT_BODY);
        judulField.setCaretColor(Theme.ACCENT);
        judulField.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER_STRONG, 14), BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JTextArea isiArea = new JTextArea(6, 40);
        isiArea.setBackground(Theme.BG_FIELD);
        isiArea.setForeground(Theme.TEXT_PRIMARY);
        isiArea.setFont(Theme.FONT_BODY);
        isiArea.setCaretColor(Theme.ACCENT);
        isiArea.setLineWrap(true);
        isiArea.setWrapStyleWord(true);
        isiArea.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER_STRONG, 14), BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel gambarLbl = Theme.label("Belum ada gambar", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        final String[] gambarPath = {""};
        final String[] oldGambarPath = {""};

        if (id != null) {
            try {
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM berita WHERE id=?");
                ps.setString(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    judulField.setText(rs.getString("judul"));
                    isiArea.setText(rs.getString("isi"));
                    gambarPath[0] = rs.getString("gambar") != null ? rs.getString("gambar") : "";
                    oldGambarPath[0] = gambarPath[0];
                    gambarLbl.setText(gambarPath[0].isEmpty() ? "Belum ada gambar" : new File(gambarPath[0]).getName());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        JPanel form = Theme.cardPanel(new BorderLayout(), new Insets(22, 24, 22, 24));
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(Theme.label("Judul Berita", Theme.FONT_LABEL, Theme.TEXT_SECONDARY));
        body.add(Box.createVerticalStrut(8));
        judulField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        body.add(judulField);
        body.add(Box.createVerticalStrut(18));

        body.add(Theme.label("Isi Berita", Theme.FONT_LABEL, Theme.TEXT_SECONDARY));
        body.add(Box.createVerticalStrut(8));
        JScrollPane isiScroll = Theme.scrollPane(isiArea);
        isiScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        isiScroll.setPreferredSize(new Dimension(100, 180));
        isiScroll.setBorder(new Theme.RoundBorder(Theme.BORDER_STRONG, 16));
        body.add(isiScroll);
        body.add(Box.createVerticalStrut(18));

        JButton uploadBtn = Theme.button("Upload Gambar", Theme.ACCENT);
        uploadBtn.setPreferredSize(new Dimension(180, 42));
        uploadBtn.setMaximumSize(new Dimension(180, 42));
        uploadBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        gambarLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(uploadBtn);
        body.add(Box.createVerticalStrut(8));
        body.add(gambarLbl);

        uploadBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image", "jpg", "jpeg", "png", "gif"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                try {
                    if (!oldGambarPath[0].isEmpty()) {
                        File old = new File(oldGambarPath[0]);
                        if (old.exists()) old.delete();
                    }
                    File src = fc.getSelectedFile();
                    File dir = new File("uploads");
                    if (!dir.exists()) dir.mkdir();
                    String nn = System.currentTimeMillis() + "_" + src.getName();
                    File dest = new File(dir, nn);
                    Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    gambarPath[0] = dest.getPath();
                    oldGambarPath[0] = gambarPath[0];
                    gambarLbl.setText(nn);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setOpaque(false);
        bodyWrap.add(body, BorderLayout.NORTH);
        JScrollPane formScroll = Theme.scrollPane(bodyWrap);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(Theme.BG_SURFACE);
        form.add(formScroll, BorderLayout.CENTER);

        JButton simpanBtn = Theme.button(id == null ? "Simpan Berita" : "Update Berita", Theme.SUCCESS);
        simpanBtn.setFont(Theme.FONT_SUBHEAD);
        simpanBtn.setPreferredSize(new Dimension(0, 52));

        simpanBtn.addActionListener(e -> {
            String judul = judulField.getText().trim();
            String isi = isiArea.getText().trim();
            if (judul.isEmpty() || isi.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Judul dan isi wajib diisi.");
                return;
            }
            try {
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps;
                if (id == null) ps = conn.prepareStatement("INSERT INTO berita (judul,isi,gambar) VALUES (?,?,?)");
                else ps = conn.prepareStatement("UPDATE berita SET judul=?,isi=?,gambar=? WHERE id=?");
                ps.setString(1, judul);
                ps.setString(2, isi);
                ps.setString(3, gambarPath[0]);
                if (id != null) ps.setString(4, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dlg, id == null ? "Berita berhasil ditambahkan." : "Berita berhasil diperbarui.");
                dlg.dispose();
                loadData();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
            }
        });

        dlg.add(hdr, BorderLayout.NORTH);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(simpanBtn, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }
}
