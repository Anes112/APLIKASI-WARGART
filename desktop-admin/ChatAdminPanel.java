import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.swing.*;

public class ChatAdminPanel extends JPanel {

    JList<String> sessionList;
    DefaultListModel<String> sessionModel;
    JPanel chatArea;
    JTextField inputField;
    JButton kirimBtn, tutupBtn, statusBtn;
    JLabel lblStatus, lblSession;
    Timer pollingTimer;
    java.util.Map<String, String> sessionMap = new java.util.HashMap<>();
    String currentSessionId = "";
    String lastMessageId = "0";
    String adminId = "";
    String adminUsername = "";
    String apiUrl = AppConfig.apiBaseUrl();

    public ChatAdminPanel(String adminId, String adminUsername) {
        this.adminId = adminId;
        this.adminUsername = adminUsername;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG_BASE);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = Theme.cardPanel(new BorderLayout(12, 0), new Insets(18, 24, 18, 24));
        JLabel title = Theme.label("Live Chat Warga", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel subtitle = Theme.label("Kelola antrean percakapan dan balas pesan warga secara real-time.", Theme.FONT_SMALL, Theme.TEXT_MUTED);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);
        lblStatus = Theme.label("Online", Theme.FONT_SUBHEAD, Theme.SUCCESS);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(new Color(45, 166, 103, 26));
        lblStatus.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(new Color(45, 166, 103, 80), 16),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)));

        statusBtn = Theme.button("Ubah Status", Theme.BG_ELEVATED);
        statusBtn.setPreferredSize(new Dimension(124, 40));
        statusBtn.addActionListener(e -> gantiStatus());

        headerRight.add(lblStatus);
        headerRight.add(statusBtn);
        header.add(titleBlock, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(310);
        split.setDividerSize(12);
        split.setOpaque(false);
        split.setBorder(null);
        split.setBackground(Theme.BG_BASE);

        JPanel leftPanel = Theme.cardPanel(new BorderLayout(0, 14), new Insets(18, 18, 18, 18));
        leftPanel.setPreferredSize(new Dimension(310, 0));
        JLabel sessionTitle = Theme.label("Antrean Percakapan", Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY);
        JLabel sessionHint = Theme.label("Sesi baru dan sesi aktif muncul di sini.", Theme.FONT_SMALL, Theme.TEXT_MUTED);

        JPanel sessionHeader = new JPanel();
        sessionHeader.setOpaque(false);
        sessionHeader.setLayout(new BoxLayout(sessionHeader, BoxLayout.Y_AXIS));
        sessionHeader.add(sessionTitle);
        sessionHeader.add(Box.createVerticalStrut(4));
        sessionHeader.add(sessionHint);

        sessionModel = new DefaultListModel<>();
        sessionList = new JList<>(sessionModel);
        sessionList.setBackground(Theme.BG_SURFACE);
        sessionList.setForeground(Theme.TEXT_PRIMARY);
        sessionList.setFont(Theme.FONT_BODY);
        sessionList.setFixedCellHeight(58);
        sessionList.setSelectionBackground(new Color(39, 110, 241, 28));
        sessionList.setSelectionForeground(Theme.TEXT_PRIMARY);
        sessionList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(Theme.FONT_BODY);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(4, 0, 4, 0),
                    BorderFactory.createCompoundBorder(
                        new Theme.RoundBorder(isSelected ? new Color(39, 110, 241, 110) : Theme.BORDER, 16),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))));
                lbl.setBackground(isSelected ? new Color(39, 110, 241, 20) : (index % 2 == 0 ? Theme.BG_SURFACE : Theme.BG_ELEVATED));
                lbl.setForeground(Theme.TEXT_PRIMARY);
                return lbl;
            }
        });
        sessionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = sessionList.getSelectedValue();
                if (selected != null && sessionMap.containsKey(selected)) {
                    String selectedSessionId = sessionMap.get(selected);
                    if (!selectedSessionId.equals(currentSessionId)) {
                        bukaSession(selectedSessionId, selected);
                    }
                }
            }
        });

        JScrollPane sessionScroll = Theme.scrollPane(sessionList);
        sessionScroll.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 18),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        leftPanel.add(sessionHeader, BorderLayout.NORTH);
        leftPanel.add(sessionScroll, BorderLayout.CENTER);

        JPanel rightPanel = Theme.cardPanel(new BorderLayout(0, 16), new Insets(18, 18, 18, 18));

        JPanel chatHeader = new JPanel(new BorderLayout(8, 0));
        chatHeader.setOpaque(false);
        JPanel chatHeaderLeft = new JPanel();
        chatHeaderLeft.setOpaque(false);
        chatHeaderLeft.setLayout(new BoxLayout(chatHeaderLeft, BoxLayout.Y_AXIS));

        lblSession = Theme.label("Pilih sesi chat dari daftar", Theme.FONT_SUBHEAD, Theme.TEXT_PRIMARY);
        JLabel sessionInfo = Theme.label("Balasan admin akan langsung tampil ke aplikasi warga.", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        chatHeaderLeft.add(lblSession);
        chatHeaderLeft.add(Box.createVerticalStrut(4));
        chatHeaderLeft.add(sessionInfo);

        tutupBtn = Theme.button("Selesaikan Chat", Theme.SUCCESS);
        tutupBtn.setPreferredSize(new Dimension(148, 40));
        tutupBtn.setEnabled(false);
        tutupBtn.addActionListener(e -> tutupChat());

        chatHeader.add(chatHeaderLeft, BorderLayout.WEST);
        chatHeader.add(tutupBtn, BorderLayout.EAST);

        chatArea = new JPanel();
        chatArea.setLayout(new BoxLayout(chatArea, BoxLayout.Y_AXIS));
        chatArea.setBackground(Theme.BG_BASE);
        chatArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane chatScroll = Theme.scrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(Theme.BORDER, 20),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        chatScroll.getViewport().setBackground(Theme.BG_BASE);

        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setOpaque(false);
        inputField = Theme.field("Tulis balasan untuk warga...");
        inputField.setPreferredSize(new Dimension(0, 44));
        inputField.addActionListener(e -> kirimPesan());

        kirimBtn = Theme.button("Kirim", Theme.ACCENT);
        kirimBtn.setPreferredSize(new Dimension(100, 44));
        kirimBtn.setEnabled(false);
        kirimBtn.addActionListener(e -> kirimPesan());

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(kirimBtn, BorderLayout.EAST);

        rightPanel.add(chatHeader, BorderLayout.NORTH);
        rightPanel.add(chatScroll, BorderLayout.CENTER);
        rightPanel.add(inputPanel, BorderLayout.SOUTH);

        split.setLeftComponent(leftPanel);
        split.setRightComponent(rightPanel);

        add(header, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        startPolling();
        setAdminStatusAPI("online");
    }

    private void startPolling() {
        pollingTimer = new Timer(3000, e -> {
            loadSessions();
            if (!currentSessionId.isEmpty()) loadMessages();
        });
        pollingTimer.start();
        loadSessions();
    }

    private void loadSessions() {
        String selected = sessionList.getSelectedValue();
        new Thread(() -> {
            try {
                String response = httpGet(apiUrl + "get_sessions.php?admin_id=" + urlEncode(adminId));
                java.util.List<String> displays = new java.util.ArrayList<>();
                java.util.Map<String, String> newMap = new java.util.HashMap<>();

                collectSessions(response, "waiting", "Menunggu  ", displays, newMap);
                collectSessions(response, "data", "Aktif  ", displays, newMap);

                SwingUtilities.invokeLater(() -> {
                    sessionModel.clear();
                    sessionMap.clear();
                    for (String display : displays) sessionModel.addElement(display);
                    sessionMap.putAll(newMap);
                    if (selected != null && newMap.containsKey(selected)) {
                        sessionList.setSelectedValue(selected, false);
                    }
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void collectSessions(String response, String key, String prefix,
                                 java.util.List<String> displays,
                                 java.util.Map<String, String> newMap) {
        String arr = extractArray(response, key);
        if (arr == null) return;
        for (String item : splitJsonObjects(arr)) {
            String id = extractValue(item, "id");
            String username = extractValue(item, "username");
            if (id != null && username != null) {
                String display = prefix + username;
                displays.add(display);
                newMap.put(display, id);
            }
        }
    }

    private void bukaSession(String sessionId, String displayName) {
        currentSessionId = sessionId;
        lastMessageId = "0";
        chatArea.removeAll();
        chatArea.revalidate();
        chatArea.repaint();
        lblSession.setText(displayName.replace("Aktif  ", "").replace("Menunggu  ", ""));
        lblSession.setForeground(Theme.TEXT_PRIMARY);
        kirimBtn.setEnabled(true);
        tutupBtn.setEnabled(true);

        new Thread(() -> {
            try {
                String body = "{\"session_id\":\"" + jsonEscape(sessionId) + "\",\"admin_id\":\"" + jsonEscape(adminId) + "\"}";
                httpPost(apiUrl + "assign_chat.php", body);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();

        loadMessages();
    }

    private void loadMessages() {
        final String sessionIdSnapshot = currentSessionId;
        final String lastIdSnapshot = lastMessageId;
        new Thread(() -> {
            try {
                String response = httpGet(apiUrl + "get_messages.php?session_id=" + urlEncode(sessionIdSnapshot) + "&last_id=" + urlEncode(lastIdSnapshot));
                String dataArr = extractArray(response, "data");
                if (dataArr == null) return;
                String[] items = splitJsonObjects(dataArr);
                for (String item : items) {
                    if (!sessionIdSnapshot.equals(currentSessionId)) return;
                    String id = extractValue(item, "id");
                    String sender = extractValue(item, "sender");
                    String senderName = extractValue(item, "sender_name");
                    String pesan = extractValue(item, "pesan");
                    String waktu = extractValue(item, "created_at");
                    if (id != null) lastMessageId = id;
                    SwingUtilities.invokeLater(() -> {
                        if (sessionIdSnapshot.equals(currentSessionId)) {
                            tampilPesan(sender, senderName, pesan, waktu);
                        }
                    });
                }
                if (items.length > 0) SwingUtilities.invokeLater(this::scrollToBottom);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void tampilPesan(String sender, String nama, String pesan, String waktu) {
        if (pesan == null || pesan.isEmpty()) return;
        boolean isAdmin = "admin".equals(sender);
        if (waktu != null && waktu.length() >= 16) waktu = waktu.substring(11, 16);

        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setOpaque(true);
        bubble.setBackground(isAdmin ? new Color(39, 110, 241) : Theme.BG_SURFACE);
        bubble.setBorder(BorderFactory.createCompoundBorder(
            new Theme.RoundBorder(isAdmin ? new Color(26, 84, 194) : Theme.BORDER, 16),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        bubble.setMaximumSize(new Dimension(430, Integer.MAX_VALUE));

        if (!isAdmin && nama != null) {
            JLabel namaLbl = Theme.label(nama, Theme.FONT_SMALL, Theme.ACCENT);
            namaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            bubble.add(namaLbl);
            bubble.add(Box.createVerticalStrut(4));
        }

        JLabel pesanLbl = new JLabel("<html><div style='width:300px'>" + escapeHtml(pesan) + "</div></html>");
        pesanLbl.setFont(Theme.FONT_BODY);
        pesanLbl.setForeground(isAdmin ? Color.WHITE : Theme.TEXT_PRIMARY);
        pesanLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        bubble.add(pesanLbl);

        if (waktu != null) {
            bubble.add(Box.createVerticalStrut(6));
            JLabel waktuLbl = Theme.label(waktu, Theme.FONT_SMALL, isAdmin ? new Color(214, 228, 255) : Theme.TEXT_MUTED);
            waktuLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            bubble.add(waktuLbl);
        }

        JPanel wrapper = new JPanel(new FlowLayout(isAdmin ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 4));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        wrapper.add(bubble);

        chatArea.add(wrapper);
        chatArea.revalidate();
        chatArea.repaint();
    }

    private void kirimPesan() {
        String pesan = inputField.getText().trim();
        if (pesan.isEmpty() || currentSessionId.isEmpty()) return;
        inputField.setText("");
        kirimBtn.setEnabled(false);
        new Thread(() -> {
            try {
                String body = "{\"session_id\":\"" + jsonEscape(currentSessionId)
                    + "\",\"sender\":\"admin\",\"sender_name\":\"" + jsonEscape(adminUsername)
                    + "\",\"pesan\":\"" + jsonEscape(pesan) + "\"}";
                httpPost(apiUrl + "send_message.php", body);
                SwingUtilities.invokeLater(() -> kirimBtn.setEnabled(true));
            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> kirimBtn.setEnabled(true));
            }
        }).start();
    }

    private void tutupChat() {
        if (currentSessionId.isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Tandai percakapan ini sebagai selesai?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        new Thread(() -> {
            try {
                String body = "{\"session_id\":\"" + jsonEscape(currentSessionId) + "\"}";
                httpPost(apiUrl + "close_chat.php", body);
                SwingUtilities.invokeLater(() -> {
                    currentSessionId = "";
                    lastMessageId = "0";
                    chatArea.removeAll();
                    chatArea.revalidate();
                    chatArea.repaint();
                    lblSession.setText("Pilih sesi chat dari daftar");
                    lblSession.setForeground(Theme.TEXT_MUTED);
                    kirimBtn.setEnabled(false);
                    tutupBtn.setEnabled(false);
                    JOptionPane.showMessageDialog(this, "Chat berhasil diselesaikan.");
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void gantiStatus() {
        String[] options = {"online", "cuti", "sibuk"};
        String pilihan = (String) JOptionPane.showInputDialog(this, "Pilih status admin:", "Ubah Status", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (pilihan != null) {
            new Thread(() -> {
                try {
                    String body = "{\"admin_id\":\"" + jsonEscape(adminId) + "\",\"status\":\"" + jsonEscape(pilihan) + "\"}";
                    httpPost(apiUrl + "admin_status.php", body);
                    SwingUtilities.invokeLater(() -> setAdminStatusLabel(pilihan));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        }
    }

    private void setAdminStatusAPI(String status) {
        new Thread(() -> {
            try {
                String body = "{\"admin_id\":\"" + jsonEscape(adminId) + "\",\"status\":\"" + jsonEscape(status) + "\"}";
                httpPost(apiUrl + "admin_status.php", body);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
        setAdminStatusLabel(status);
    }

    private void setAdminStatusLabel(String status) {
        switch (status) {
            case "online":
                lblStatus.setText("Online");
                lblStatus.setForeground(Theme.SUCCESS);
                lblStatus.setBackground(new Color(45, 166, 103, 26));
                lblStatus.setBorder(BorderFactory.createCompoundBorder(
                    new Theme.RoundBorder(new Color(45, 166, 103, 80), 16),
                    BorderFactory.createEmptyBorder(8, 14, 8, 14)));
                break;
            case "cuti":
                lblStatus.setText("Cuti");
                lblStatus.setForeground(Theme.DANGER);
                lblStatus.setBackground(new Color(215, 83, 74, 22));
                lblStatus.setBorder(BorderFactory.createCompoundBorder(
                    new Theme.RoundBorder(new Color(215, 83, 74, 80), 16),
                    BorderFactory.createEmptyBorder(8, 14, 8, 14)));
                break;
            case "sibuk":
                lblStatus.setText("Sibuk");
                lblStatus.setForeground(Theme.WARNING);
                lblStatus.setBackground(new Color(217, 139, 36, 22));
                lblStatus.setBorder(BorderFactory.createCompoundBorder(
                    new Theme.RoundBorder(new Color(217, 139, 36, 80), 16),
                    BorderFactory.createEmptyBorder(8, 14, 8, 14)));
                break;
            default:
                lblStatus.setText(status);
        }
    }

    private void scrollToBottom() {
        JScrollPane sp = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, chatArea);
        if (sp != null) {
            JScrollBar bar = sp.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        }
    }

    public void stopPolling() {
        if (pollingTimer != null) pollingTimer.stop();
        setAdminStatusAPI("cuti");
    }

    private String httpGet(String urlStr) throws Exception {
        URI uri = new URI(urlStr.replace(" ", "%20"));
        HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    private String httpPost(String urlStr, String body) throws Exception {
        URI uri = new URI(urlStr);
        HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        OutputStream os = conn.getOutputStream();
        os.write(body.getBytes(StandardCharsets.UTF_8));
        os.close();
        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    private String urlEncode(String value) throws UnsupportedEncodingException {
        return URLEncoder.encode(value != null ? value : "", "UTF-8");
    }

    private String jsonEscape(String value) {
        if (value == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 32) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
            .replace("\n", "<br>");
    }

    private int findJsonStringEnd(String json, int start) {
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    private String unescapeJson(String value) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '\\' || i + 1 >= value.length()) {
                sb.append(c);
                continue;
            }

            char next = value.charAt(++i);
            switch (next) {
                case '"':
                    sb.append('"');
                    break;
                case '\\':
                    sb.append('\\');
                    break;
                case '/':
                    sb.append('/');
                    break;
                case 'b':
                    sb.append('\b');
                    break;
                case 'f':
                    sb.append('\f');
                    break;
                case 'n':
                    sb.append('\n');
                    break;
                case 'r':
                    sb.append('\r');
                    break;
                case 't':
                    sb.append('\t');
                    break;
                case 'u':
                    if (i + 4 < value.length()) {
                        try {
                            sb.append((char) Integer.parseInt(value.substring(i + 1, i + 5), 16));
                            i += 4;
                        } catch (NumberFormatException ex) {
                            sb.append("\\u");
                        }
                    } else {
                        sb.append("\\u");
                    }
                    break;
                default:
                    sb.append(next);
            }
        }
        return sb.toString();
    }

    private String extractValue(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        idx += search.length();
        while (idx < json.length() && json.charAt(idx) == ' ') idx++;
        if (idx >= json.length()) return null;
        char first = json.charAt(idx);
        if (first == '"') {
            int end = findJsonStringEnd(json, idx + 1);
            return end == -1 ? null : unescapeJson(json.substring(idx + 1, end));
        } else if (first == 'n') {
            return null;
        } else {
            int end = idx;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
            return json.substring(idx, end).trim();
        }
    }

    private String extractArray(String json, String key) {
        String search = "\"" + key + "\":[";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        idx += search.length() - 1;
        int depth = 0;
        int start = idx;
        for (int i = idx; i < json.length(); i++) {
            if (json.charAt(i) == '[') depth++;
            else if (json.charAt(i) == ']') {
                depth--;
                if (depth == 0) return json.substring(start + 1, i);
            }
        }
        return null;
    }

    private String[] splitJsonObjects(String arr) {
        if (arr == null || arr.trim().isEmpty()) return new String[0];
        java.util.List<String> result = new java.util.ArrayList<>();
        int depth = 0;
        int start = -1;
        for (int i = 0; i < arr.length(); i++) {
            char c = arr.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) result.add(arr.substring(start, i + 1));
            }
        }
        return result.toArray(new String[0]);
    }
}
