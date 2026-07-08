import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.*;

public class IuranPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField bulanField, iuranField, sampahField;
    private JCheckBox belumBayarOnly;

    public IuranPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_BASE);

        JPanel header = Theme.cardPanel(new BorderLayout(), new Insets(18, 24, 18, 24));
        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(Theme.label("Iuran RT dan Uang Sampah", Theme.FONT_HEADING, Theme.TEXT_PRIMARY));
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(Theme.label("Pantau tagihan bulanan, status pembayaran, dan kirim pengingat ke warga.", Theme.FONT_SMALL, Theme.TEXT_MUTED));
        header.add(headerText, BorderLayout.WEST);

        JPanel controls = Theme.cardPanel(new BorderLayout(0, 14), new Insets(14, 16, 14, 16));

        bulanField = smallField(new SimpleDateFormat("yyyy-MM").format(new Date()));
        iuranField = smallField("50000");
        sampahField = smallField("20000");

        JButton generateBtn = Theme.button("Buat Tagihan", Theme.SUCCESS);
        JButton refreshBtn = Theme.button("Refresh", Theme.ACCENT);
        JButton paidBtn = Theme.button("Tandai Bayar", Theme.SUCCESS);
        JButton unpaidBtn = Theme.button("Belum Bayar", Theme.WARNING);
        JButton notifyBtn = Theme.button("Kirim Notif", Theme.PURPLE);
        JButton notifyAllBtn = Theme.button("Notif Semua", Theme.DANGER);
        belumBayarOnly = new JCheckBox("Belum bayar saja", true);
        belumBayarOnly.setOpaque(false);
        belumBayarOnly.setForeground(Theme.TEXT_SECONDARY);
        belumBayarOnly.setFont(Theme.FONT_BODY);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterRow.setOpaque(false);
        filterRow.add(label("Bulan"));
        filterRow.add(bulanField);
        filterRow.add(label("Iuran"));
        filterRow.add(iuranField);
        filterRow.add(label("Sampah"));
        filterRow.add(sampahField);
        filterRow.add(Box.createHorizontalStrut(8));
        filterRow.add(belumBayarOnly);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        for (JButton b : new JButton[]{generateBtn, refreshBtn, paidBtn, unpaidBtn, notifyBtn, notifyAllBtn}) {
            b.setPreferredSize(new Dimension(130, 38));
            actionRow.add(b);
        }
        controls.add(filterRow, BorderLayout.NORTH);
        controls.add(actionRow, BorderLayout.CENTER);

        String[] cols = {"ID", "Bulan", "NIK", "Nama", "Iuran RT", "Uang Sampah", "Total", "Status", "Tgl Bayar", "Catatan"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(44);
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

        int[] widths = {45, 80, 135, 170, 100, 115, 100, 110, 150, 220};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(controls, BorderLayout.NORTH);
        JScrollPane tableScroll = Theme.scrollPane(table);
        tableScroll.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 20),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        center.add(tableScroll, BorderLayout.CENTER);

        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        generateBtn.addActionListener(e -> generateTagihan());
        refreshBtn.addActionListener(e -> loadData());
        paidBtn.addActionListener(e -> updateStatus("sudah_bayar"));
        unpaidBtn.addActionListener(e -> updateStatus("belum_bayar"));
        notifyBtn.addActionListener(e -> sendSelectedNotification());
        notifyAllBtn.addActionListener(e -> sendAllUnpaidNotifications());
        belumBayarOnly.addActionListener(e -> loadData());

        loadData();
    }

    private JTextField smallField(String text) {
        JTextField field = new JTextField(text);
        field.setPreferredSize(new Dimension(92, 38));
        field.setFont(Theme.FONT_BODY);
        field.setBackground(Theme.BG_FIELD);
        field.setForeground(Theme.TEXT_PRIMARY);
        field.setCaretColor(Theme.ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 8),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return field;
    }

    private JLabel label(String text) {
        JLabel l = Theme.label(text + ":", Theme.FONT_LABEL, Theme.TEXT_SECONDARY);
        return l;
    }

    private void loadData() {
        model.setRowCount(0);
        String bulan = bulanField.getText().trim();
        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            PreparedStatement ps = conn.prepareStatement(
                "SELECT t.id, t.bulan, t.nik, COALESCE(w.nama, '-') AS nama, t.iuran_rt, t.uang_sampah, " +
                "(t.iuran_rt + t.uang_sampah) AS total, t.status, t.tanggal_bayar, COALESCE(t.catatan, '') AS catatan " +
                "FROM tagihan_iuran t LEFT JOIN warga w ON t.nik COLLATE utf8mb4_general_ci = w.nik COLLATE utf8mb4_general_ci " +
                "WHERE (? = '' OR t.bulan = ?) AND (? = 0 OR t.status = 'belum_bayar') " +
                "ORDER BY t.bulan DESC, w.nama"
            );
            ps.setString(1, bulan);
            ps.setString(2, bulan);
            ps.setInt(3, belumBayarOnly.isSelected() ? 1 : 0);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("bulan"),
                    rs.getString("nik"),
                    rs.getString("nama"),
                    rs.getBigDecimal("iuran_rt"),
                    rs.getBigDecimal("uang_sampah"),
                    rs.getBigDecimal("total"),
                    rs.getString("status"),
                    rs.getTimestamp("tanggal_bayar"),
                    rs.getString("catatan")
                });
            }
        } catch (Exception e) {
            showMsg("Gagal memuat tagihan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateTagihan() {
        String bulan = bulanField.getText().trim();
        if (!bulan.matches("\\d{4}-\\d{2}")) {
            showMsg("Format bulan harus yyyy-MM, contoh 2026-06.");
            return;
        }

        BigDecimal iuran;
        BigDecimal sampah;
        try {
            iuran = new BigDecimal(iuranField.getText().trim());
            sampah = new BigDecimal(sampahField.getText().trim());
        } catch (NumberFormatException ex) {
            showMsg("Nominal iuran dan sampah harus angka.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Buat/update tagihan bulan " + bulan + " untuk semua warga?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO tagihan_iuran (nik, bulan, iuran_rt, uang_sampah, status) " +
                "SELECT nik, ?, ?, ?, 'belum_bayar' FROM warga " +
                "ON DUPLICATE KEY UPDATE iuran_rt=VALUES(iuran_rt), uang_sampah=VALUES(uang_sampah), updated_at=CURRENT_TIMESTAMP"
            );
            ps.setString(1, bulan);
            ps.setBigDecimal(2, iuran);
            ps.setBigDecimal(3, sampah);
            int count = ps.executeUpdate();
            loadData();
            showMsg("Tagihan dibuat/diperbarui. Baris terdampak: " + count);
        } catch (Exception e) {
            showMsg("Gagal membuat tagihan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih tagihan dulu.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String catatan = JOptionPane.showInputDialog(this, "Catatan:", model.getValueAt(row, 9));
        if (catatan == null) return;

        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE tagihan_iuran SET status=?, tanggal_bayar=?, catatan=? WHERE id=?");
            ps.setString(1, status);
            if ("sudah_bayar".equals(status)) ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            else ps.setNull(2, Types.TIMESTAMP);
            ps.setString(3, catatan.trim());
            ps.setInt(4, id);
            ps.executeUpdate();
            loadData();
            showMsg("Status tagihan diperbarui.");
        } catch (Exception e) {
            showMsg("Gagal update tagihan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendSelectedNotification() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih warga yang belum bayar dulu.");
            return;
        }

        String nik = model.getValueAt(row, 2).toString();
        String nama = model.getValueAt(row, 3).toString();
        String bulan = model.getValueAt(row, 1).toString();
        String total = model.getValueAt(row, 6).toString();
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String pesanDefault = "Halo " + nama + ", tagihan iuran RT dan uang sampah bulan " + bulan +
            " sebesar Rp " + total + " masih belum dibayar. Mohon segera diselesaikan. Terima kasih.";
        String pesan = JOptionPane.showInputDialog(this, "Pesan notifikasi untuk " + nama + ":", pesanDefault);
        if (pesan == null || pesan.trim().isEmpty()) return;

        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            insertNotification(conn, nik, "Pengingat tagihan " + bulan, pesan.trim(), "tagihan", id);
            showMsg("Notifikasi terkirim ke " + nama + ".");
        } catch (Exception e) {
            showMsg("Gagal kirim notifikasi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendAllUnpaidNotifications() {
        String bulan = bulanField.getText().trim();
        if (!bulan.matches("\\d{4}-\\d{2}")) {
            showMsg("Isi bulan dulu dengan format yyyy-MM.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Kirim notifikasi ke semua warga yang belum bayar bulan " + bulan + "?",
            "Konfirmasi Notifikasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            PreparedStatement ps = conn.prepareStatement(
                "SELECT t.id, t.nik, COALESCE(w.nama, 'Warga') AS nama, (t.iuran_rt + t.uang_sampah) AS total " +
                "FROM tagihan_iuran t LEFT JOIN warga w ON t.nik COLLATE utf8mb4_general_ci = w.nik COLLATE utf8mb4_general_ci " +
                "WHERE t.bulan=? AND t.status='belum_bayar'"
            );
            ps.setString(1, bulan);
            ResultSet rs = ps.executeQuery();

            int count = 0;
            while (rs.next()) {
                String nama = rs.getString("nama");
                String pesan = "Halo " + nama + ", tagihan iuran RT dan uang sampah bulan " + bulan +
                    " sebesar Rp " + rs.getBigDecimal("total") + " masih belum dibayar. Mohon segera diselesaikan. Terima kasih.";
                insertNotification(conn, rs.getString("nik"), "Pengingat tagihan " + bulan, pesan, "tagihan", rs.getInt("id"));
                count++;
            }
            showMsg("Notifikasi terkirim ke " + count + " warga belum bayar.");
        } catch (Exception e) {
            showMsg("Gagal kirim notifikasi massal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void insertNotification(Connection conn, String nik, String judul, String pesan, String tipe, int refId) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO notifikasi (nik, judul, pesan, tipe, ref_id) VALUES (?,?,?,?,?)");
        ps.setString(1, nik);
        ps.setString(2, judul);
        ps.setString(3, pesan);
        ps.setString(4, tipe);
        ps.setInt(5, refId);
        ps.executeUpdate();
    }

    private void showMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }
}
