import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

public class SuratPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    public SuratPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_BASE);

        JPanel header = Theme.cardPanel(new BorderLayout(), new Insets(18, 24, 18, 24));
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(Theme.label("Pengajuan Surat Warga", Theme.FONT_HEADING, Theme.TEXT_PRIMARY));
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(Theme.label("Proses persetujuan, lihat detail, dan buka surat yang sudah jadi.", Theme.FONT_SMALL, Theme.TEXT_MUTED));
        header.add(headerText, BorderLayout.WEST);

        JPanel actionBar = Theme.cardPanel(new BorderLayout(), new Insets(14, 16, 14, 16));

        JButton refreshBtn = Theme.button("Refresh", Theme.ACCENT);
        JButton prosesBtn = Theme.button("Proses", Theme.WARNING);
        JButton setujuBtn = Theme.button("Setujui", Theme.SUCCESS);
        JButton tolakBtn = Theme.button("Tolak", Theme.DANGER);
        JButton detailBtn = Theme.button("Detail", Theme.PURPLE);
        JButton bukaFileBtn = Theme.button("Buka File", Theme.ACCENT);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        for (JButton b : new JButton[]{refreshBtn, prosesBtn, setujuBtn, tolakBtn, detailBtn, bukaFileBtn}) {
            b.setPreferredSize(new Dimension(130, 40));
            actionRow.add(b);
        }
        actionBar.add(actionRow, BorderLayout.CENTER);

        String[] cols = {"ID", "Tanggal", "NIK", "Nama", "Jenis Surat", "Keperluan", "Status", "Catatan", "Nomor Surat", "File"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(46);
        table.setFont(Theme.FONT_BODY);
        table.setBackground(Theme.BG_SURFACE);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(new Color(82, 160, 230, 60));
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = table.getTableHeader();
        th.setFont(Theme.FONT_SUBHEAD);
        th.setBackground(Theme.BG_ELEVATED);
        th.setForeground(Theme.TEXT_PRIMARY);
        th.setPreferredSize(new Dimension(0, 42));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                setFont(Theme.FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) {
                    setBackground(new Color(82, 160, 230, 60));
                    setForeground(Theme.TEXT_PRIMARY);
                } else {
                    setBackground(r % 2 == 0 ? Theme.BG_SURFACE : Theme.BG_ELEVATED);
                    setForeground(Theme.TEXT_PRIMARY);
                }
                return this;
            }
        });

        int[] widths = {50, 150, 140, 170, 180, 300, 110, 180, 170, 220};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(actionBar, BorderLayout.NORTH);
        JScrollPane tableScroll = Theme.scrollPane(table);
        tableScroll.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 20),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        center.add(tableScroll, BorderLayout.CENTER);

        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        refreshBtn.addActionListener(e -> loadData());
        prosesBtn.addActionListener(e -> updateStatus("diproses"));
        setujuBtn.addActionListener(e -> updateStatus("disetujui"));
        tolakBtn.addActionListener(e -> updateStatus("ditolak"));
        detailBtn.addActionListener(e -> showDetail());
        bukaFileBtn.addActionListener(e -> openFile());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showDetail();
            }
        });

        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            PreparedStatement ps = conn.prepareStatement(
                "SELECT p.id, p.nik, COALESCE(w.nama, '-') AS nama, p.jenis_surat, p.keperluan, " +
                "p.status, COALESCE(p.catatan_admin, '') AS catatan_admin, p.tanggal_pengajuan, " +
                "COALESCE(p.nomor_surat, '') AS nomor_surat, COALESCE(p.file_path, '') AS file_path " +
                "FROM pengajuan_surat p LEFT JOIN warga w ON p.nik COLLATE utf8mb4_general_ci = w.nik COLLATE utf8mb4_general_ci " +
                "ORDER BY p.tanggal_pengajuan DESC"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getTimestamp("tanggal_pengajuan"),
                    rs.getString("nik"),
                    rs.getString("nama"),
                    rs.getString("jenis_surat"),
                    rs.getString("keperluan"),
                    rs.getString("status"),
                    rs.getString("catatan_admin"),
                    rs.getString("nomor_surat"),
                    rs.getString("file_path")
                });
            }
        } catch (Exception e) {
            showMsg("Gagal memuat pengajuan surat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih pengajuan dulu.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String catatan = JOptionPane.showInputDialog(this, "Catatan admin:", model.getValueAt(row, 7));
        if (catatan == null) return;

        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            if ("disetujui".equals(status)) {
                PreparedStatement detail = conn.prepareStatement(
                    "SELECT p.id, p.nik, p.jenis_surat, p.keperluan, COALESCE(w.nama, '-') AS nama, " +
                    "COALESCE(w.tempat_lahir, '-') AS tempat_lahir, COALESCE(w.tanggal_lahir, '-') AS tanggal_lahir, " +
                    "COALESCE(w.alamat, '-') AS alamat, COALESCE(w.agama, '-') AS agama, COALESCE(w.pekerjaan, '-') AS pekerjaan, " +
                    "COALESCE(w.no_kk, '-') AS no_kk, COALESCE(w.status_hubungan, '-') AS status_hubungan " +
                    "FROM pengajuan_surat p LEFT JOIN warga w ON p.nik COLLATE utf8mb4_general_ci = w.nik COLLATE utf8mb4_general_ci WHERE p.id=?"
                );
                detail.setInt(1, id);
                ResultSet rs = detail.executeQuery();
                if (!rs.next()) {
                    showMsg("Data pengajuan tidak ditemukan.");
                    return;
                }
                LetterTemplateGenerator.LetterArtifact artifact = LetterTemplateGenerator.generate(rs);
                RemoteStorageClient.UploadedFile uploaded = RemoteStorageClient.uploadGeneratedLetter(artifact.localPath, artifact.fileName);
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE pengajuan_surat SET status=?, catatan_admin=?, nomor_surat=?, file_path=?, file_name=?, generated_at=NOW() WHERE id=?");
                ps.setString(1, status);
                ps.setString(2, catatan.trim());
                ps.setString(3, artifact.nomorSurat);
                ps.setString(4, uploaded.filePath);
                ps.setString(5, uploaded.fileName);
                ps.setInt(6, id);
                ps.executeUpdate();
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE pengajuan_surat SET status=?, catatan_admin=? WHERE id=?");
                ps.setString(1, status);
                ps.setString(2, catatan.trim());
                ps.setInt(3, id);
                ps.executeUpdate();
            }
            loadData();
            showMsg("Status pengajuan diperbarui.");
        } catch (Exception e) {
            showMsg("Gagal update status: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showDetail() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih pengajuan dulu.");
            return;
        }

        JTextArea detail = new JTextArea();
        detail.setEditable(false);
        detail.setFont(Theme.FONT_BODY);
        detail.setForeground(Theme.TEXT_PRIMARY);
        detail.setBackground(Theme.BG_SURFACE);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setText(
            "ID: " + model.getValueAt(row, 0) + "\n" +
            "Tanggal: " + model.getValueAt(row, 1) + "\n" +
            "NIK: " + model.getValueAt(row, 2) + "\n" +
            "Nama: " + model.getValueAt(row, 3) + "\n" +
            "Jenis Surat: " + model.getValueAt(row, 4) + "\n" +
            "Status: " + model.getValueAt(row, 6) + "\n\n" +
            "Keperluan:\n" + model.getValueAt(row, 5) + "\n\n" +
            "Catatan Admin:\n" + model.getValueAt(row, 7) + "\n\n" +
            "Nomor Surat:\n" + model.getValueAt(row, 8) + "\n\n" +
            "File Surat:\n" + model.getValueAt(row, 9)
        );

        JScrollPane scroll = Theme.scrollPane(detail);
        scroll.setPreferredSize(new Dimension(560, 360));
        JOptionPane.showMessageDialog(this, scroll, "Detail Pengajuan Surat", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openFile() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih pengajuan dulu.");
            return;
        }
        String relative = model.getValueAt(row, 9) != null ? model.getValueAt(row, 9).toString().trim() : "";
        if (relative.isEmpty()) {
            showMsg("File surat belum tersedia. Setujui pengajuan dulu agar surat dibuat.");
            return;
        }
        try {
            Desktop.getDesktop().browse(new java.net.URI(AppConfig.publicFileUrl(relative)));
        } catch (Exception e) {
            showMsg("Gagal membuka file surat: " + e.getMessage());
        }
    }

    private void showMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }
}
