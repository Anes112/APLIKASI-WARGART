import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;

public class UserDashboard extends JFrame {

    JPanel feedPanel;
    JTextField searchField;
    String loggedInUsername;
    String loggedInNik;

    public UserDashboard(String username, String nik) {
        this.loggedInUsername = username;
        this.loggedInNik = nik;

        setTitle("WargaRT — Portal Warga");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_BASE);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG_BASE);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setFont(Theme.FONT_SUBHEAD);
        tabs.setBorder(BorderFactory.createEmptyBorder());

        tabs.addTab("  👤  Profil Saya  ", buildProfilTab());
        tabs.addTab("  📋  Berita RT  ",   buildBeritaTab());

        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    public UserDashboard(String username) { this(username, ""); }
    public UserDashboard() { this("User", ""); }

    // ── HEADER ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0,0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.BG_ELEVATED);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(Theme.BORDER);
                g2.fillRect(0,getHeight()-1,getWidth(),1);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(14,28,14,28));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel logo = new JLabel("🏘");
        logo.setFont(new Font("SansSerif",Font.PLAIN,26));
        JLabel appName = Theme.label("WargaRT", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel pipe = Theme.label("  |", Theme.FONT_BODY, Theme.BORDER);
        JLabel sub = Theme.label("Portal Warga", Theme.FONT_BODY, Theme.TEXT_MUTED);
        left.add(logo); left.add(appName); left.add(pipe); left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_FIELD); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                g2.setColor(Theme.BORDER); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20); super.paintComponent(g);
            }
        };
        userBadge.setOpaque(false);
        userBadge.setBorder(BorderFactory.createEmptyBorder(4,12,4,12));
        JLabel userIcon = new JLabel("👤");
        JLabel userLbl = Theme.label(loggedInUsername, Theme.FONT_BODY, Theme.TEXT_PRIMARY);
        userBadge.add(userIcon); userBadge.add(userLbl);

        JButton logoutBtn = Theme.button("Keluar", Theme.DANGER);
        logoutBtn.setPreferredSize(new Dimension(90, 36));
        logoutBtn.addActionListener(e -> { dispose(); new LoginForm(); });

        right.add(userBadge); right.add(logoutBtn);
        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ── TAB PROFIL ────────────────────────────────────────────────────────────
    private JPanel buildProfilTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_BASE);

        if (loggedInNik==null||loggedInNik.isEmpty()) {
            // Belum ada data
            JPanel center = new JPanel(new GridBagLayout());
            center.setBackground(Theme.BG_BASE);
            GridBagConstraints c = new GridBagConstraints(); c.anchor=GridBagConstraints.CENTER;

            c.gridy=0; JLabel ico = new JLabel("👤"); ico.setFont(new Font("SansSerif",Font.PLAIN,60)); center.add(ico,c);
            c.gridy=1; c.insets=new Insets(14,0,0,0);
            center.add(Theme.label("Data diri Anda belum terdaftar", Theme.FONT_HEADING, Theme.TEXT_PRIMARY),c);
            c.gridy=2; c.insets=new Insets(8,0,0,0);
            center.add(Theme.label("Tambahkan data diri untuk melihat profil di sini.", Theme.FONT_BODY, Theme.TEXT_MUTED),c);
            c.gridy=3; c.insets=new Insets(24,0,0,0);
            JButton addBtn = Theme.button("  ＋  Tambah Data Diri", Theme.ACCENT);
            addBtn.setPreferredSize(new Dimension(220,46));
            addBtn.addActionListener(e -> new Tambahdataformuser(this));
            center.add(addBtn,c);
            panel.add(center, BorderLayout.CENTER);
            return panel;
        }

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BG_BASE);
        content.setBorder(BorderFactory.createEmptyBorder(30,44,30,44));

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM warga WHERE nik=?");
            ps.setString(1, loggedInNik); ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                // NIK ada di tabel users tapi data warga sudah dihapus admin
                JPanel center = new JPanel(new GridBagLayout());
                center.setBackground(Theme.BG_BASE);
                GridBagConstraints c = new GridBagConstraints(); c.anchor=GridBagConstraints.CENTER;

                c.gridy=0;
                JLabel ico = new JLabel("⚠️"); ico.setFont(new Font("SansSerif",Font.PLAIN,56)); center.add(ico,c);

                c.gridy=1; c.insets=new Insets(14,0,0,0);
                center.add(Theme.label("Data diri Anda telah dihapus oleh Admin", Theme.FONT_HEADING, Theme.TEXT_PRIMARY),c);

                c.gridy=2; c.insets=new Insets(8,0,0,0);
                center.add(Theme.label("Silakan daftarkan kembali data diri Anda.", Theme.FONT_BODY, Theme.TEXT_MUTED),c);

                c.gridy=3; c.insets=new Insets(24,0,0,0);
                JButton addBtn = Theme.button("  ＋  Daftarkan Data Diri", Theme.ACCENT);
                addBtn.setPreferredSize(new Dimension(240,46));
                addBtn.addActionListener(e -> new Tambahdataformuser(UserDashboard.this));
                center.add(addBtn,c);

                panel.add(center, BorderLayout.CENTER);
                return panel;
            }

            // Data ditemukan — lanjut tampilkan profil
            if (true) {
                content.add(buildProfileCard(rs));
                content.add(Box.createVerticalStrut(28));

                String noKK = rs.getString("no_kk");
                if (noKK!=null&&!noKK.isEmpty()) {
                    PreparedStatement ps2 = conn.prepareStatement("SELECT * FROM warga WHERE no_kk=? AND nik!=?");
                    ps2.setString(1,noKK); ps2.setString(2,loggedInNik);
                    ResultSet rs2 = ps2.executeQuery();

                    JLabel famTitle = Theme.label("👨‍👩‍👧  Anggota Keluarga (No. KK: " + noKK + ")", Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY);
                    famTitle.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));
                    famTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                    content.add(famTitle);

                    boolean ada = false;
                    while (rs2.next()) {
                        ada=true;
                        content.add(buildFamCard(rs2));
                        content.add(Box.createVerticalStrut(10));
                    }
                    if (!ada) {
                        JLabel noFam = Theme.label("Belum ada anggota keluarga lain.", Theme.FONT_BODY, Theme.TEXT_MUTED);
                        noFam.setAlignmentX(Component.LEFT_ALIGNMENT);
                        content.add(noFam);
                    }
                }
            } // end if(true)
        } catch (Exception e) { e.printStackTrace(); }

        panel.add(Theme.scrollPane(content), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildProfileCard(ResultSet rs) throws SQLException {
        JPanel card = new JPanel(new BorderLayout(24,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_SURFACE); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(Theme.BORDER); g2.setStroke(new BasicStroke(1)); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                // top accent line
                g2.setColor(Theme.ACCENT); g2.setStroke(new BasicStroke(3));
                g2.drawLine(14,0,getWidth()-14,0);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Foto
        JPanel photoPanel = new JPanel();
        photoPanel.setOpaque(false);
        photoPanel.setLayout(new BoxLayout(photoPanel, BoxLayout.Y_AXIS));
        String foto = rs.getString("foto");
        JLabel photoLbl;
        if (foto!=null&&!foto.isEmpty()) {
            try {
                Image img = new ImageIcon(foto).getImage().getScaledInstance(110,130,Image.SCALE_SMOOTH);
                photoLbl = new JLabel(new ImageIcon(img));
            } catch (Exception ex) { photoLbl = noPhotoLbl(); }
        } else { photoLbl = noPhotoLbl(); }
        photoLbl.setBorder(new Theme.RoundBorder(Theme.BORDER,8));
        photoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        photoPanel.add(photoLbl);
        photoPanel.setPreferredSize(new Dimension(120,150));

        // Data
        JPanel dataPanel = new JPanel();
        dataPanel.setOpaque(false);
        dataPanel.setLayout(new BoxLayout(dataPanel, BoxLayout.Y_AXIS));

        JLabel namaLbl = Theme.label(safe(rs.getString("nama")), Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        namaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel hubBadge = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(82,160,230,30)); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                super.paintComponent(g);
            }
        };
        hubBadge.setOpaque(false); hubBadge.setBorder(BorderFactory.createEmptyBorder(3,10,3,10));
        hubBadge.add(Theme.label(safe(rs.getString("status_hubungan")), Theme.FONT_SMALL, Theme.ACCENT));
        hubBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        dataPanel.add(namaLbl); dataPanel.add(Box.createVerticalStrut(6)); dataPanel.add(hubBadge);
        dataPanel.add(Box.createVerticalStrut(18));

        String[][] fields = {
            {"NIK", rs.getString("nik")},
            {"Tempat, Tgl Lahir", safe(rs.getString("tempat_lahir"))+", "+safe(String.valueOf(rs.getDate("tanggal_lahir")))},
            {"Jenis Kelamin", rs.getString("jenis_kelamin")},
            {"Alamat", rs.getString("alamat")},
            {"Agama", rs.getString("agama")},
            {"Status Kawin", rs.getString("status_perkawinan")},
            {"Pekerjaan", rs.getString("pekerjaan")},
            {"Kewarganegaraan", rs.getString("kewarganegaraan")},
            {"Berlaku Hingga", rs.getString("berlaku_hingga")},
            {"No. KK", rs.getString("no_kk")},
        };
        for (String[] f : fields) {
            JPanel rowP = new JPanel(new BorderLayout(10,0));
            rowP.setOpaque(false); rowP.setAlignmentX(Component.LEFT_ALIGNMENT);
            rowP.setMaximumSize(new Dimension(Integer.MAX_VALUE,26));
            JLabel key = Theme.label(f[0]+":", Theme.FONT_LABEL, Theme.TEXT_MUTED);
            key.setPreferredSize(new Dimension(170,20));
            JLabel val = Theme.label(f[1]!=null?f[1]:"-", Theme.FONT_BODY, Theme.TEXT_PRIMARY);
            rowP.add(key,BorderLayout.WEST); rowP.add(val,BorderLayout.CENTER);
            dataPanel.add(rowP); dataPanel.add(Box.createVerticalStrut(5));
        }

        card.add(photoPanel, BorderLayout.WEST);
        card.add(dataPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFamCard(ResultSet rs) throws SQLException {
        JPanel card = new JPanel(new BorderLayout(14,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_SURFACE); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(Theme.BORDER); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14,18,14,18));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE,68));

        JLabel nama = Theme.label(safe(rs.getString("nama")), Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY);
        JLabel info = Theme.label(safe(rs.getString("status_hubungan"))+"  ·  "+safe(rs.getString("jenis_kelamin"))+"  ·  NIK: "+safe(rs.getString("nik")), Theme.FONT_SMALL, Theme.TEXT_MUTED);

        JPanel txt = new JPanel(); txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(nama); txt.add(Box.createVerticalStrut(4)); txt.add(info);
        card.add(txt, BorderLayout.CENTER);
        return card;
    }

    private JLabel noPhotoLbl() {
        JLabel l = new JLabel("👤", SwingConstants.CENTER);
        l.setFont(new Font("SansSerif",Font.PLAIN,44));
        l.setPreferredSize(new Dimension(110,130));
        l.setBackground(Theme.BG_FIELD); l.setOpaque(true);
        return l;
    }

    private String safe(String s) { return s!=null?s:"-"; }

    // ── TAB BERITA ────────────────────────────────────────────────────────────
    private JPanel buildBeritaTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_BASE);

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 14));
        searchBar.setBackground(Theme.BG_ELEVATED);
        searchBar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(320, 40));
        searchField.setFont(Theme.FONT_BODY);
        searchField.setBackground(Theme.BG_FIELD);
        searchField.setForeground(Theme.TEXT_PRIMARY);
        searchField.setCaretColor(Theme.ACCENT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER,8), BorderFactory.createEmptyBorder(6,12,6,12)));
        searchField.putClientProperty("JTextField.placeholderText", "Cari berdasarkan NIK...");

        JButton cariBtn = Theme.button("🔍  Cari Warga", Theme.ACCENT);
        cariBtn.setPreferredSize(new Dimension(140, 40));


        searchBar.add(searchField); searchBar.add(cariBtn);
        searchBar.add(new JSeparator(JSeparator.VERTICAL) {{ setPreferredSize(new Dimension(1,28)); setForeground(Theme.BORDER); }});
        

        cariBtn.addActionListener(e -> cariWarga());
        searchField.addActionListener(e -> cariWarga());
       

        // Feed
        feedPanel = new JPanel();
        feedPanel.setLayout(new BoxLayout(feedPanel, BoxLayout.Y_AXIS));
        feedPanel.setBackground(Theme.BG_BASE);
        feedPanel.setBorder(BorderFactory.createEmptyBorder(24,0,24,0));

        JPanel sectionHdr = new JPanel(new FlowLayout(FlowLayout.LEFT,30,0));
        sectionHdr.setBackground(Theme.BG_BASE);
        sectionHdr.add(Theme.label("📋  Berita & Pengumuman", Theme.FONT_HEADING, Theme.TEXT_PRIMARY));

        feedPanel.add(sectionHdr);
        feedPanel.add(Box.createVerticalStrut(16));

        JScrollPane feedScroll = Theme.scrollPane(feedPanel);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(feedScroll, BorderLayout.CENTER);

        loadBerita();
        return panel;
    }

    private void loadBerita() {
        while (feedPanel.getComponentCount()>2) feedPanel.remove(feedPanel.getComponentCount()-1);
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM berita ORDER BY tanggal_posting DESC");
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy");
            boolean ada = false;
            while (rs.next()) {
                ada=true;
                feedPanel.add(beritaCard(rs.getInt("id"), rs.getString("judul"), rs.getString("isi"),
                    rs.getString("gambar"), rs.getTimestamp("tanggal_posting")!=null?sdf.format(rs.getTimestamp("tanggal_posting")):"-"));
                feedPanel.add(Box.createVerticalStrut(16));
            }
            if (!ada) {
                JLabel empty = Theme.label("Belum ada berita tersedia.", Theme.FONT_BODY, Theme.TEXT_MUTED);
                empty.setAlignmentX(Component.CENTER_ALIGNMENT);
                feedPanel.add(Box.createVerticalStrut(40)); feedPanel.add(empty);
            }
        } catch (Exception e) { e.printStackTrace(); }
        feedPanel.revalidate(); feedPanel.repaint();
    }

    private JPanel beritaCard(int id, String judul, String isi, String gambarPath, String tanggal) {
        JPanel card = new JPanel(new BorderLayout(0,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_SURFACE); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.setColor(Theme.BORDER); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(0,30,0,30));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE,200));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Gambar
        if (gambarPath!=null&&!gambarPath.isEmpty()) {
            try {
                Image img = new ImageIcon(gambarPath).getImage().getScaledInstance(200,200,Image.SCALE_SMOOTH);
                JLabel imgLbl = new JLabel(new ImageIcon(img));
                imgLbl.setPreferredSize(new Dimension(200,200));
                card.add(imgLbl, BorderLayout.WEST);
            } catch (Exception ignored) {}
        }

        JPanel txt = new JPanel(); txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.setBorder(BorderFactory.createEmptyBorder(18,22,18,22));

        JLabel tglLbl = Theme.label("📅  "+tanggal, Theme.FONT_SMALL, Theme.TEXT_MUTED);
        tglLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel judulLbl = Theme.label("<html><b>"+judul+"</b></html>", Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY);
        judulLbl.setFont(new Font("SansSerif",Font.BOLD,16));
        judulLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        String preview = (isi!=null&&isi.length()>180)?isi.substring(0,180)+"...":isi;
        JLabel isiLbl = new JLabel("<html><p style='width:400px;color:#8CA0C8'>"+preview+"</p></html>");
        isiLbl.setFont(Theme.FONT_BODY);
        isiLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton bacaBtn = new JButton("Baca Selengkapnya  →");
        bacaBtn.setFont(new Font("SansSerif",Font.BOLD,12));
        bacaBtn.setForeground(Theme.ACCENT); bacaBtn.setBackground(new Color(0,0,0,0));
        bacaBtn.setBorderPainted(false); bacaBtn.setContentAreaFilled(false);
        bacaBtn.setFocusPainted(false); bacaBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bacaBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        bacaBtn.addActionListener(e -> bukaBeritaFull(judul, isi, gambarPath, tanggal));

        txt.add(tglLbl); txt.add(Box.createVerticalStrut(6));
        txt.add(judulLbl); txt.add(Box.createVerticalStrut(8));
        txt.add(isiLbl); txt.add(Box.createVerticalStrut(10));
        txt.add(bacaBtn);

        card.add(txt, BorderLayout.CENTER);
        return card;
    }

    private void bukaBeritaFull(String judul, String isi, String gambarPath, String tanggal) {
        JDialog dlg = new JDialog(this, judul, true);
        dlg.setSize(700, 600); dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Theme.BG_SURFACE);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(28,36,28,36));
        content.setBackground(Theme.BG_SURFACE);

        if (gambarPath!=null&&!gambarPath.isEmpty()) {
            try {
                Image img = new ImageIcon(gambarPath).getImage().getScaledInstance(600,260,Image.SCALE_SMOOTH);
                JLabel il = new JLabel(new ImageIcon(img)); il.setAlignmentX(Component.CENTER_ALIGNMENT);
                content.add(il); content.add(Box.createVerticalStrut(18));
            } catch (Exception ignored) {}
        }

        JLabel tglLbl = Theme.label("📅  "+tanggal, Theme.FONT_SMALL, Theme.TEXT_MUTED); tglLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel judulLbl = Theme.label(judul, Theme.FONT_TITLE, Theme.TEXT_PRIMARY); judulLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JSeparator sep = Theme.separator(); sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea isiArea = new JTextArea(isi);
        isiArea.setFont(Theme.FONT_BODY); isiArea.setForeground(Theme.TEXT_SECONDARY);
        isiArea.setBackground(Theme.BG_SURFACE); isiArea.setEditable(false);
        isiArea.setLineWrap(true); isiArea.setWrapStyleWord(true);
        isiArea.setBorder(BorderFactory.createEmptyBorder());

        content.add(tglLbl); content.add(Box.createVerticalStrut(8));
        content.add(judulLbl); content.add(Box.createVerticalStrut(12));
        content.add(sep); content.add(Box.createVerticalStrut(14));
        content.add(isiArea);

        JButton tutup = Theme.button("  Tutup", Theme.BG_ELEVATED);
        tutup.setFont(Theme.FONT_SUBHEAD);
        tutup.setPreferredSize(new Dimension(0,46));
        tutup.addActionListener(e -> dlg.dispose());

        dlg.add(Theme.scrollPane(content), BorderLayout.CENTER);
        dlg.add(tutup, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void cariWarga() {
        String nik = searchField.getText().trim();
        if (nik.isEmpty()) { JOptionPane.showMessageDialog(this,"Masukkan NIK terlebih dahulu!"); return; }
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM warga WHERE nik=?");
            ps.setString(1,nik); ResultSet rs = ps.executeQuery();
            if (!rs.next()) { JOptionPane.showMessageDialog(this,"Data NIK "+nik+" tidak ditemukan.","Tidak Ditemukan",JOptionPane.INFORMATION_MESSAGE); return; }

            JDialog dlg = new JDialog(this,"Data Warga",true);
            dlg.setSize(520,500); dlg.setLocationRelativeTo(this);
            dlg.setLayout(new BorderLayout());
            dlg.getContentPane().setBackground(Theme.BG_SURFACE);

            JPanel hdr = new JPanel(new BorderLayout());
            hdr.setBackground(Theme.BG_ELEVATED);
            hdr.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),BorderFactory.createEmptyBorder(14,22,14,22)));
            hdr.add(Theme.label(safe(rs.getString("nama")), Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY));

            JPanel content = new JPanel(new GridBagLayout());
            content.setBackground(Theme.BG_SURFACE);
            content.setBorder(BorderFactory.createEmptyBorder(18,24,18,24));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets=new Insets(5,5,5,5); gbc.anchor=GridBagConstraints.WEST;

            String[][] fields = {{"NIK",rs.getString("nik")},{"Tempat Lahir",rs.getString("tempat_lahir")},{"Tanggal Lahir",String.valueOf(rs.getDate("tanggal_lahir"))},{"Jenis Kelamin",rs.getString("jenis_kelamin")},{"Alamat",rs.getString("alamat")},{"Agama",rs.getString("agama")},{"Status Kawin",rs.getString("status_perkawinan")},{"Pekerjaan",rs.getString("pekerjaan")},{"Kewarganegaraan",rs.getString("kewarganegaraan")},{"Berlaku Hingga",rs.getString("berlaku_hingga")},{"No. KK",rs.getString("no_kk")},{"Hub. Keluarga",rs.getString("status_hubungan")}};

            for (int i=0; i<fields.length; i++) {
                gbc.gridx=0; gbc.gridy=i; gbc.weightx=0;
                JLabel key = Theme.label(fields[i][0]+":", Theme.FONT_LABEL, Theme.TEXT_MUTED);
                key.setPreferredSize(new Dimension(150,20)); content.add(key,gbc);
                gbc.gridx=1; gbc.weightx=1;
                content.add(Theme.label(fields[i][1]!=null?fields[i][1]:"-", Theme.FONT_BODY, Theme.TEXT_PRIMARY),gbc);
            }

            JButton tutup = Theme.button("  Tutup", Theme.BG_ELEVATED);
            tutup.setPreferredSize(new Dimension(0,44));
            tutup.addActionListener(e -> dlg.dispose());

            dlg.add(hdr, BorderLayout.NORTH);
            dlg.add(Theme.scrollPane(content), BorderLayout.CENTER);
            dlg.add(tutup, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void refreshFeed() { loadBerita(); }
}
