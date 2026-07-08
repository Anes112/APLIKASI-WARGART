import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class AdminHomePanel extends JPanel {

    private JPanel cardsPanel;
    private JLabel updateStamp;

    public AdminHomePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_BASE);
        setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel hero = Theme.cardPanel(new BorderLayout(), new Insets(22, 24, 22, 24));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel title = Theme.label("Ringkasan Operasional RT", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        JLabel subtitle = Theme.label("Pantau warga, surat, dan pembayaran dari satu workspace yang rapi.", Theme.FONT_BODY, Theme.TEXT_MUTED);
        updateStamp = Theme.label("", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);

        copy.add(title);
        copy.add(Box.createVerticalStrut(8));
        copy.add(subtitle);
        copy.add(Box.createVerticalStrut(10));
        copy.add(updateStamp);

        JButton refresh = Theme.button("Refresh Data", Theme.ACCENT);
        refresh.setPreferredSize(new Dimension(140, 42));
        refresh.addActionListener(e -> loadStats());

        hero.add(copy, BorderLayout.WEST);
        hero.add(refresh, BorderLayout.EAST);

        cardsPanel = new JPanel(new GridLayout(2, 2, 14, 14));
        cardsPanel.setOpaque(false);

        add(hero, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);

        loadStats();
    }

    private void loadStats() {
        int totalWarga = 0;
        int pengajuanAktif = 0;
        int belumBayar = 0;
        String totalTunggakan = "0";
        String bulan = new SimpleDateFormat("yyyy-MM").format(new Date());

        try (Connection conn = DBConnection.getConnection()) {
            LayananSchema.ensureTables(conn);
            totalWarga = count(conn, "SELECT COUNT(*) FROM warga");
            pengajuanAktif = count(conn, "SELECT COUNT(*) FROM pengajuan_surat WHERE status IN ('menunggu','diproses')");

            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) AS total, COALESCE(SUM(iuran_rt + uang_sampah),0) AS nominal " +
                "FROM tagihan_iuran WHERE bulan=? AND status='belum_bayar'");
            ps.setString(1, bulan);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                belumBayar = rs.getInt("total");
                totalTunggakan = rs.getBigDecimal("nominal").toPlainString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        updateStamp.setText("Terakhir diperbarui: " + new SimpleDateFormat("dd MMM yyyy, HH:mm").format(new Date()));

        cardsPanel.removeAll();
        cardsPanel.add(statCard("Total Warga", String.valueOf(totalWarga), "Penduduk yang tercatat aktif", Theme.ACCENT));
        cardsPanel.add(statCard("Surat Aktif", String.valueOf(pengajuanAktif), "Pengajuan yang menunggu atau diproses", Theme.WARNING));
        cardsPanel.add(statCard("Belum Bayar", String.valueOf(belumBayar), "Jumlah warga dengan tagihan bulan " + bulan, Theme.DANGER));
        cardsPanel.add(statCard("Total Tunggakan", "Rp " + totalTunggakan, "Akumulasi iuran dan sampah", Theme.SUCCESS));
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private int count(Connection conn, String sql) throws SQLException {
        ResultSet rs = conn.createStatement().executeQuery(sql);
        return rs.next() ? rs.getInt(1) : 0;
    }

    private JPanel statCard(String title, String value, String note, Color accent) {
        JPanel card = Theme.cardPanel(new BorderLayout(), new Insets(22, 22, 22, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel label = Theme.label(title, Theme.FONT_SUBHEAD, Theme.TEXT_SECONDARY);

        JPanel accentDot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        accentDot.setOpaque(false);
        accentDot.setPreferredSize(new Dimension(12, 12));

        top.add(label, BorderLayout.WEST);
        top.add(accentDot, BorderLayout.EAST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalStrut(18));
        text.add(Theme.label(value, new Font("SansSerif", Font.BOLD, 30), Theme.TEXT_PRIMARY));
        text.add(Box.createVerticalStrut(8));
        text.add(Theme.label(note, Theme.FONT_SMALL, Theme.TEXT_SECONDARY));

        card.add(top, BorderLayout.NORTH);
        card.add(text, BorderLayout.CENTER);
        return card;
    }
}
