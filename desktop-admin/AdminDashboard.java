import java.awt.*;
import java.io.File;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

public class AdminDashboard extends JFrame {

    CardLayout cardLayout;
    JPanel contentPanel;
    JTable wargaTable;
    DefaultTableModel wargaModel;
    JTextField searchField;
    JComboBox<String> searchTypeBox;
    ChatAdminPanel chatPanel;
    BeritaPanel beritaPanel;
    SuratPanel suratPanel;
    IuranPanel iuranPanel;
    AdminHomePanel homePanel;
    JPanel wargaPanel;
    JLabel pageTitle, pageSubtitle;
    java.util.Map<String, JButton> navButtons = new java.util.HashMap<>();
    java.util.Set<String> initializedPages = new java.util.HashSet<>();

    String adminId, adminUsername;

    public AdminDashboard(int adminId, String adminUsername) {
        this.adminId = String.valueOf(adminId);
        this.adminUsername = adminUsername;

        setTitle("WargaRT - Admin Workspace");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                stopChatPolling();
            }
        });

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(Theme.BG_BASE);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_BASE);
        homePanel = new AdminHomePanel();
        wargaPanel = buildWargaPanel();
        contentPanel.add(homePanel, "HOME");
        contentPanel.add(wargaPanel, "WARGA");
        initializedPages.add("HOME");
        initializedPages.add("WARGA");

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout(0, 14));
        workspace.setOpaque(false);
        workspace.add(buildTopBar(), BorderLayout.NORTH);
        workspace.add(contentPanel, BorderLayout.CENTER);

        root.add(workspace, BorderLayout.CENTER);
        add(root);
        SwingUtilities.invokeLater(() -> loadWargaData("", "Semua"));
        showPage("HOME", "Dashboard", "Ringkasan aktivitas admin RT hari ini");
        setVisible(true);
    }

    private JPanel buildTopBar() {
        JPanel top = Theme.cardPanel(new BorderLayout(), new Insets(18, 24, 18, 24));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        pageTitle = Theme.label("Dashboard", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        pageSubtitle = Theme.label("Ringkasan aktivitas admin RT hari ini", Theme.FONT_BODY, Theme.TEXT_MUTED);
        text.add(pageTitle);
        text.add(Box.createVerticalStrut(4));
        text.add(pageSubtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        right.setOpaque(false);
        JLabel admin = Theme.label("Signed in as " + adminUsername, Theme.FONT_SUBHEAD, Theme.ACCENT_DARK);
        right.add(admin);

        top.add(text, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = Theme.cardPanel(new BorderLayout(), new Insets(20, 18, 20, 18));
        sidebar.setPreferredSize(new Dimension(285, 0));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel appName = Theme.label("WargaRT", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel roleLbl = Theme.label("ADMIN WORKSPACE", Theme.FONT_SMALL, Theme.ACCENT_DARK);
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(appName);
        body.add(Box.createVerticalStrut(6));
        body.add(roleLbl);
        body.add(Box.createVerticalStrut(18));
        body.add(Theme.separator());
        body.add(Box.createVerticalStrut(18));

        JLabel menuLbl = Theme.label("NAVIGASI", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        menuLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(menuLbl);
        body.add(Box.createVerticalStrut(10));

        JButton homeBtn = Theme.sidebarBtn("Dashboard");
        JButton wargaBtn = Theme.sidebarBtn("Data Warga");
        JButton beritaBtn = Theme.sidebarBtn("Berita RT");
        JButton suratBtn = Theme.sidebarBtn("Pengajuan Surat");
        JButton iuranBtn = Theme.sidebarBtn("Iuran dan Sampah");
        JButton chatBtn = Theme.sidebarBtn("Live Chat");

        body.add(homeBtn);
        body.add(Box.createVerticalStrut(6));
        body.add(wargaBtn);
        body.add(Box.createVerticalStrut(6));
        body.add(beritaBtn);
        body.add(Box.createVerticalStrut(6));
        body.add(suratBtn);
        body.add(Box.createVerticalStrut(6));
        body.add(iuranBtn);
        body.add(Box.createVerticalStrut(6));
        body.add(chatBtn);
        body.add(Box.createVerticalGlue());
        body.add(Theme.separator());
        body.add(Box.createVerticalStrut(14));

        JButton logoutBtn = Theme.button("Keluar", Theme.DANGER);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(logoutBtn);

        registerNav("HOME", homeBtn);
        registerNav("WARGA", wargaBtn);
        registerNav("BERITA", beritaBtn);
        registerNav("SURAT", suratBtn);
        registerNav("IURAN", iuranBtn);
        registerNav("CHAT", chatBtn);

        homeBtn.addActionListener(e -> showPage("HOME", "Dashboard", "Ringkasan aktivitas admin RT hari ini"));
        wargaBtn.addActionListener(e -> showPage("WARGA", "Data Warga", "Kelola identitas, keluarga, dan status warga"));
        beritaBtn.addActionListener(e -> showPage("BERITA", "Berita RT", "Kelola pengumuman untuk aplikasi warga"));
        suratBtn.addActionListener(e -> showPage("SURAT", "Pengajuan Surat", "Tinjau dan proses permintaan surat warga"));
        iuranBtn.addActionListener(e -> showPage("IURAN", "Iuran dan Uang Sampah", "Pantau pembayaran dan kirim notifikasi tagihan"));
        chatBtn.addActionListener(e -> showPage("CHAT", "Live Chat", "Tangani percakapan warga yang membutuhkan bantuan"));
        logoutBtn.addActionListener(e -> logout());

        sidebar.add(body, BorderLayout.CENTER);
        return sidebar;
    }

    private void registerNav(String key, JButton button) {
        navButtons.put(key, button);
    }

    private void showPage(String key, String title, String subtitle) {
        ensurePageInitialized(key);
        cardLayout.show(contentPanel, key);
        if (pageTitle != null) pageTitle.setText(title);
        if (pageSubtitle != null) pageSubtitle.setText(subtitle);
        for (java.util.Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            entry.getValue().setSelected(entry.getKey().equals(key));
            entry.getValue().repaint();
        }
    }

    private void ensurePageInitialized(String key) {
        if (initializedPages.contains(key)) return;

        switch (key) {
            case "BERITA":
                beritaPanel = new BeritaPanel();
                contentPanel.add(beritaPanel, key);
                break;
            case "SURAT":
                suratPanel = new SuratPanel();
                contentPanel.add(suratPanel, key);
                break;
            case "IURAN":
                iuranPanel = new IuranPanel();
                contentPanel.add(iuranPanel, key);
                break;
            case "CHAT":
                chatPanel = new ChatAdminPanel(this.adminId, this.adminUsername);
                contentPanel.add(chatPanel, key);
                break;
            default:
                return;
        }
        initializedPages.add(key);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        stopChatPolling();
        dispose();
        new LoginForm();
    }

    private void stopChatPolling() {
        if (chatPanel != null) chatPanel.stopPolling();
    }

    private JPanel buildWargaPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel header = Theme.cardPanel(new BorderLayout(12, 0), new Insets(16, 20, 16, 20));
        JLabel title = Theme.label("Data Warga RT", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchRow.setOpaque(false);

        searchTypeBox = new JComboBox<>(new String[]{"Semua", "NIK", "Nama", "No KK"});
        searchTypeBox.setFont(Theme.FONT_BODY);
        searchTypeBox.setBackground(Theme.BG_FIELD);
        searchTypeBox.setForeground(Theme.TEXT_PRIMARY);
        searchTypeBox.setPreferredSize(new Dimension(110, 40));
        searchTypeBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? Theme.ACCENT_SOFT : Theme.BG_SURFACE);
                setForeground(Theme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return this;
            }
        });

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(240, 40));
        searchField.setFont(Theme.FONT_BODY);
        searchField.setBackground(Theme.BG_FIELD);
        searchField.setForeground(Theme.TEXT_PRIMARY);
        searchField.setCaretColor(Theme.ACCENT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER_STRONG, 14),
            BorderFactory.createEmptyBorder(7, 12, 7, 12)));

        JButton cariBtn = Theme.button("Cari", Theme.ACCENT);
        cariBtn.setPreferredSize(new Dimension(92, 40));
        JButton resetBtn = Theme.button("Reset", Theme.BG_ELEVATED);
        resetBtn.setPreferredSize(new Dimension(86, 40));

        JLabel filterLbl = Theme.label("Filter:", Theme.FONT_BODY, Theme.TEXT_SECONDARY);
        searchRow.add(filterLbl);
        searchRow.add(searchTypeBox);
        searchRow.add(searchField);
        searchRow.add(cariBtn);
        searchRow.add(resetBtn);

        header.add(title, BorderLayout.WEST);
        header.add(searchRow, BorderLayout.EAST);

        cariBtn.addActionListener(e -> loadWargaData(searchField.getText().trim(), searchTypeBox.getSelectedItem().toString()));
        searchField.addActionListener(e -> loadWargaData(searchField.getText().trim(), searchTypeBox.getSelectedItem().toString()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            searchTypeBox.setSelectedIndex(0);
            loadWargaData("", "Semua");
        });

        JPanel actionBar = Theme.cardPanel(new FlowLayout(FlowLayout.LEFT, 10, 0), new Insets(14, 16, 14, 16));
        JButton tambahBtn = Theme.button("Tambah Warga", Theme.SUCCESS);
        JButton editBtn = Theme.button("Edit Data", Theme.WARNING);
        JButton hapusBtn = Theme.button("Hapus", Theme.DANGER);
        JButton keluargaBtn = Theme.button("Lihat Keluarga", Theme.PURPLE);

        for (JButton b : new JButton[]{tambahBtn, editBtn, hapusBtn, keluargaBtn}) {
            b.setPreferredSize(new Dimension(160, 42));
            actionBar.add(b);
        }

        String[] cols = {"NIK", "Nama", "Tempat Lahir", "Tgl Lahir", "JK", "Alamat", "Agama", "Status", "Pekerjaan", "WN", "Berlaku", "Foto", "No KK", "Hub. Keluarga"};
        wargaModel = new DefaultTableModel(cols, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 11 ? ImageIcon.class : Object.class; }
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        wargaTable = new JTable(wargaModel);
        wargaTable.setRowHeight(66);
        wargaTable.setFont(Theme.FONT_BODY);
        wargaTable.setBackground(Theme.BG_SURFACE);
        wargaTable.setForeground(Theme.TEXT_PRIMARY);
        wargaTable.setGridColor(Theme.BORDER);
        wargaTable.setSelectionBackground(new Color(57, 123, 247, 46));
        wargaTable.setSelectionForeground(Theme.TEXT_PRIMARY);
        wargaTable.setShowHorizontalLines(true);
        wargaTable.setShowVerticalLines(false);
        wargaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        wargaTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader th = wargaTable.getTableHeader();
        th.setFont(Theme.FONT_SUBHEAD);
        th.setBackground(Theme.BG_ELEVATED);
        th.setForeground(Theme.TEXT_PRIMARY);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        th.setPreferredSize(new Dimension(0, 44));
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBackground(Theme.BG_ELEVATED);
                lbl.setForeground(Theme.TEXT_PRIMARY);
                lbl.setFont(Theme.FONT_SUBHEAD);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        wargaTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                setFont(Theme.FONT_BODY);
                if (sel) {
                    setBackground(new Color(57, 123, 247, 46));
                    setForeground(Theme.TEXT_PRIMARY);
                } else {
                    setBackground(r % 2 == 0 ? Theme.BG_SURFACE : Theme.BG_ELEVATED);
                    setForeground(Theme.TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        int[] widths = {130, 150, 110, 90, 70, 160, 70, 100, 110, 55, 80, 75, 120, 110};
        for (int i = 0; i < widths.length; i++) {
            wargaTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = Theme.scrollPane(wargaTable);
        scroll.setBorder(new Theme.RoundBorder(Theme.BORDER, 24));

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(actionBar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        tambahBtn.addActionListener(e -> new Tambahdataformuser(this));
        editBtn.addActionListener(e -> {
            int row = wargaTable.getSelectedRow();
            if (row == -1) {
                showMsg("Pilih data dulu.");
                return;
            }
            new EditWargaForm(this, wargaTable.getValueAt(row, 0).toString());
        });
        hapusBtn.addActionListener(e -> hapusWarga());
        keluargaBtn.addActionListener(e -> lihatKeluarga());
        wargaTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) lihatKeluarga();
            }
        });

        return panel;
    }

    private void lihatKeluarga() {
        int row = wargaTable.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih data warga dulu.");
            return;
        }

        String noKK = wargaTable.getValueAt(row, 12) != null ? wargaTable.getValueAt(row, 12).toString() : "";
        String nama = wargaTable.getValueAt(row, 1).toString();
        String nik = wargaTable.getValueAt(row, 0).toString();

        if (noKK.isEmpty()) {
            showMsg(nama + " tidak memiliki No KK.");
            return;
        }

        JDialog dlg = new JDialog(this, "Keluarga - " + nama, true);
        dlg.setSize(920, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(0, 12));
        dlg.getContentPane().setBackground(Theme.BG_BASE);
        dlg.getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel hdr = Theme.cardPanel(new BorderLayout(), new Insets(14, 20, 14, 20));
        JLabel hdrLbl = Theme.label("No. KK: " + noKK, Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY);
        JLabel hdrSub = Theme.label("", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        hdr.add(hdrLbl, BorderLayout.WEST);
        hdr.add(hdrSub, BorderLayout.EAST);

        String[] cols = {"NIK", "Nama", "Tgl Lahir", "JK", "Alamat", "Agama", "Status", "Pekerjaan", "Hub. Keluarga", "Foto"};
        DefaultTableModel fm = new DefaultTableModel(cols, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 9 ? ImageIcon.class : Object.class; }
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable ft = new JTable(fm);
        ft.setRowHeight(66);
        ft.setFont(Theme.FONT_BODY);
        ft.setBackground(Theme.BG_SURFACE);
        ft.setForeground(Theme.TEXT_PRIMARY);
        ft.setGridColor(Theme.BORDER);
        ft.setShowVerticalLines(false);
        ft.setSelectionBackground(new Color(57, 123, 247, 42));

        JTableHeader fth = ft.getTableHeader();
        fth.setBackground(Theme.BG_ELEVATED);
        fth.setForeground(Theme.TEXT_PRIMARY);
        fth.setFont(Theme.FONT_SUBHEAD);
        fth.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        fth.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBackground(Theme.BG_ELEVATED);
                lbl.setForeground(Theme.TEXT_PRIMARY);
                lbl.setFont(Theme.FONT_SUBHEAD);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return lbl;
            }
        });

        ft.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                setFont(Theme.FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                String rowNik = t.getValueAt(r, 0).toString();
                if (rowNik.equals(nik)) {
                    setBackground(new Color(57, 123, 247, 48));
                } else if (sel) {
                    setBackground(new Color(57, 123, 247, 34));
                } else {
                    setBackground(r % 2 == 0 ? Theme.BG_SURFACE : Theme.BG_ELEVATED);
                }
                setForeground(Theme.TEXT_PRIMARY);
                return this;
            }
        });

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM warga WHERE no_kk=? ORDER BY status_hubungan");
            ps.setString(1, noKK);
            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                count++;
                ImageIcon icon = null;
                String foto = rs.getString("foto");
                if (foto != null && !foto.isEmpty()) {
                    Image img = new ImageIcon(foto).getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                    icon = new ImageIcon(img);
                }
                fm.addRow(new Object[]{
                    rs.getString("nik"),
                    rs.getString("nama"),
                    rs.getDate("tanggal_lahir"),
                    rs.getString("jenis_kelamin"),
                    rs.getString("alamat"),
                    rs.getString("agama"),
                    rs.getString("status_perkawinan"),
                    rs.getString("pekerjaan"),
                    rs.getString("status_hubungan"),
                    icon
                });
            }
            hdrSub.setText("Total anggota keluarga: " + count + " orang");
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JPanel footer = Theme.cardPanel(new FlowLayout(FlowLayout.LEFT, 12, 0), new Insets(10, 18, 10, 18));
        JLabel info = Theme.label("Baris yang diberi aksen menandai warga yang sedang dipilih.", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        footer.add(info);

        dlg.add(hdr, BorderLayout.NORTH);
        dlg.add(Theme.scrollPane(ft), BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void hapusWarga() {
        int row = wargaTable.getSelectedRow();
        if (row == -1) {
            showMsg("Pilih data dulu.");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            Connection conn = DBConnection.getConnection();
            String nik = wargaTable.getValueAt(row, 0).toString();
            PreparedStatement gf = conn.prepareStatement("SELECT foto FROM warga WHERE nik=?");
            gf.setString(1, nik);
            ResultSet rs = gf.executeQuery();
            String fp = rs.next() ? rs.getString("foto") : null;
            PreparedStatement del = conn.prepareStatement("DELETE FROM warga WHERE nik=?");
            del.setString(1, nik);
            del.executeUpdate();
            if (fp != null && !fp.isEmpty()) {
                File f = new File(fp);
                if (f.exists()) f.delete();
            }
            showMsg("Data berhasil dihapus.");
            refreshWargaTable();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadWargaData(String kw, String type) {
        wargaModel.setRowCount(0);
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps;
            if (kw.isEmpty() || type.equals("Semua")) {
                ps = conn.prepareStatement("SELECT * FROM warga ORDER BY nama");
            } else {
                String col = type.equals("NIK") ? "nik" : type.equals("No KK") ? "no_kk" : "nama";
                ps = conn.prepareStatement("SELECT * FROM warga WHERE " + col + " LIKE ? ORDER BY nama");
                ps.setString(1, "%" + kw + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ImageIcon icon = null;
                String foto = rs.getString("foto");
                if (foto != null && !foto.isEmpty()) {
                    Image img = new ImageIcon(foto).getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                    icon = new ImageIcon(img);
                }
                wargaModel.addRow(new Object[]{
                    rs.getString("nik"),
                    rs.getString("nama"),
                    rs.getString("tempat_lahir"),
                    rs.getDate("tanggal_lahir"),
                    rs.getString("jenis_kelamin"),
                    rs.getString("alamat"),
                    rs.getString("agama"),
                    rs.getString("status_perkawinan"),
                    rs.getString("pekerjaan"),
                    rs.getString("kewarganegaraan"),
                    rs.getString("berlaku_hingga"),
                    icon,
                    rs.getString("no_kk"),
                    rs.getString("status_hubungan")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showMsg(String m) {
        JOptionPane.showMessageDialog(this, m);
    }

    public void refreshWargaTable() {
        loadWargaData(searchField != null ? searchField.getText().trim() : "",
                searchTypeBox != null ? searchTypeBox.getSelectedItem().toString() : "Semua");
    }
}
