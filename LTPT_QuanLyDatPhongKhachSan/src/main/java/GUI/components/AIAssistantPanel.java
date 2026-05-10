package GUI.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * AIAssistantPanel — Trợ lý ảo thông minh Gia Minh (Premium Edition).
 * Hỗ trợ: Lịch sử chat, Multi-turn conversation, Xuất chat, Gợi ý nhanh.
 */
public class AIAssistantPanel extends JPanel {

    // ── Chat State ────────────────────────────────────────────────────────────
    /** Mỗi phần tử: ["USER"/"AI", "nội dung", "timestamp"] */
    private final List<String[]> chatHistory = new ArrayList<>();
    /** Lịch sử các phiên chat đã lưu: tên phiên → danh sách tin nhắn */
    private final Map<String, List<String[]>> savedSessions = new LinkedHashMap<>();
    /** Tên phiên hiện tại */
    private String currentSessionName = "Phiên mới";
    private int sessionCounter = 1;

    // ── UI Components ─────────────────────────────────────────────────────────
    private JPanel chatContent;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JLabel lblSessionName;
    private JList<String> sessionList;
    private DefaultListModel<String> sessionListModel;
    private boolean isSidebarOpen = false;
    private JPanel sidebarPanel;

    // ── Service ───────────────────────────────────────────────────────────────
    private final Util.AIService aiService;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter SESSION_FMT = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public AIAssistantPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(420, 650));
        setBackground(new Color(0xf1f5f9));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(0xe2e8f0)));
        this.aiService = new Util.AIService();
        initUI();
        // Tin nhắn chào mừng
        addMessage("AI", "Xin chào! Tôi là Trợ lý AI Gia Minh.\n\nTôi có thể giúp bạn:\n• 📊 Tra cứu doanh thu hôm nay\n• 🏨 Kiểm tra tình trạng phòng\n• 🌤️ Xem thời tiết hiện tại\n• 🎁 Xem khuyến mãi đang có\n• 📈 Dự báo doanh thu tháng tới\n\nBạn cần hỗ trợ gì hôm nay?");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI INITIALIZATION
    // ─────────────────────────────────────────────────────────────────────────

    private void initUI() {
        // ── HEADER ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x1d4ed8));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        // Nút mở sidebar lịch sử
        JButton btnHistory = new JButton("☰");
        btnHistory.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        btnHistory.setForeground(Color.WHITE);
        btnHistory.setContentAreaFilled(false);
        btnHistory.setBorderPainted(false);
        btnHistory.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnHistory.addActionListener(e -> toggleSidebar());
        header.add(btnHistory, BorderLayout.WEST);

        // Tên phiên ở giữa header
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("GIA MINH ASSISTANT", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(Util.FontUtil.getBold(13f));
        lblSessionName = new JLabel(currentSessionName, SwingConstants.CENTER);
        lblSessionName.setForeground(new Color(0xbfdbfe));
        lblSessionName.setFont(Util.FontUtil.getRegular(11f));
        titlePanel.add(lblTitle, BorderLayout.NORTH);
        titlePanel.add(lblSessionName, BorderLayout.SOUTH);
        header.add(titlePanel, BorderLayout.CENTER);

        // Nút hành động bên phải
        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        rightBtns.setOpaque(false);

        JButton btnNew = makeHeaderBtn("＋", "Phiên chat mới");
        btnNew.addActionListener(e -> startNewSession());
        rightBtns.add(btnNew);

        JButton btnExport = makeHeaderBtn("↓", "Xuất lịch sử chat");
        btnExport.addActionListener(e -> exportChatHistory());
        rightBtns.add(btnExport);

        JButton btnClear = makeHeaderBtn("✕", "Xóa phiên hiện tại");
        btnClear.addActionListener(e -> clearCurrentSession());
        rightBtns.add(btnClear);

        header.add(rightBtns, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── MAIN PANEL (Sidebar + Chat) ────────────────────────────────────────
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        // Sidebar lịch sử (ẩn ban đầu)
        sidebarPanel = buildSidebarPanel();
        sidebarPanel.setVisible(false);
        mainPanel.add(sidebarPanel, BorderLayout.WEST);

        // Chat area
        chatContent = new JPanel();
        chatContent.setLayout(new BoxLayout(chatContent, BoxLayout.Y_AXIS));
        chatContent.setBackground(new Color(0xf0f4f8));
        chatContent.setBorder(new EmptyBorder(15, 12, 15, 12));

        scrollPane = new JScrollPane(chatContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setBackground(new Color(0xf0f4f8));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // ── BOTTOM PANEL ───────────────────────────────────────────────────────
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xe2e8f0)));

        // Suggestion chips
        JPanel pnlChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        pnlChips.setBackground(Color.WHITE);
        pnlChips.setBorder(new EmptyBorder(0, 12, 0, 12));

        String[][] chips = {
            {"📊 Doanh thu", "Doanh thu hôm nay là bao nhiêu?"},
            {"🏨 Tình trạng phòng", "Tình trạng phòng hiện tại như thế nào?"},
            {"🌤️ Thời tiết", "Thời tiết hôm nay như thế nào?"},
            {"🎁 Khuyến mãi", "Có những khuyến mãi gì đang diễn ra?"},
            {"📈 Dự báo", "Dự báo doanh thu tháng tới?"}
        };
        for (String[] chip : chips) {
            JButton btn = new JButton(chip[0]);
            btn.setFont(Util.FontUtil.getRegular(11f));
            btn.setBackground(new Color(0xeff6ff));
            btn.setForeground(new Color(0x1d4ed8));
            btn.setFocusPainted(false);
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xbfdbfe), 1),
                new EmptyBorder(4, 8, 4, 8)
            ));
            final String query = chip[1];
            btn.addActionListener(e -> { inputField.setText(query); processMessage(); });
            pnlChips.add(btn);
        }
        bottomPanel.add(pnlChips, BorderLayout.NORTH);

        // Input field
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 12, 12, 12));

        inputField = new JTextField();
        inputField.setPreferredSize(new Dimension(0, 42));
        inputField.setFont(Util.FontUtil.getRegular(14f));
        inputField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập câu hỏi của bạn...");
        inputField.putClientProperty(FlatClientProperties.STYLE, "arc: 10; focusWidth: 1; outlineColor: #3b82f6");
        inputField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isShiftDown()) processMessage();
            }
        });

        JButton btnSend = new JButton("GỬI ➤");
        btnSend.setBackground(new Color(0x2563eb));
        btnSend.setForeground(Color.WHITE);
        btnSend.setFont(Util.FontUtil.getBold(12f));
        btnSend.setPreferredSize(new Dimension(85, 0));
        btnSend.setFocusPainted(false);
        btnSend.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        btnSend.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSend.addActionListener(e -> processMessage());

        footer.add(inputField, BorderLayout.CENTER);
        footer.add(btnSend, BorderLayout.EAST);
        bottomPanel.add(footer, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel buildSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBackground(new Color(0x1e3a5f));

        JLabel lbl = new JLabel("  📋 Lịch sử Chat");
        lbl.setForeground(new Color(0x93c5fd));
        lbl.setFont(Util.FontUtil.getBold(12f));
        lbl.setBorder(new EmptyBorder(12, 8, 10, 8));
        sidebar.add(lbl, BorderLayout.NORTH);

        sessionListModel = new DefaultListModel<>();
        sessionList = new JList<>(sessionListModel);
        sessionList.setBackground(new Color(0x1e3a5f));
        sessionList.setForeground(Color.WHITE);
        sessionList.setFont(Util.FontUtil.getRegular(12f));
        sessionList.setSelectionBackground(new Color(0x2563eb));
        sessionList.setBorder(new EmptyBorder(0, 8, 0, 8));
        sessionList.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sessionList.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selected = sessionList.getSelectedValue();
                    if (selected != null) loadSession(selected);
                }
            }
        });
        sidebar.add(new JScrollPane(sessionList) {{ setBorder(null); setBackground(new Color(0x1e3a5f)); }}, BorderLayout.CENTER);

        JLabel hint = new JLabel("  (Nhấp đôi để tải)");
        hint.setForeground(new Color(0x64748b));
        hint.setFont(Util.FontUtil.getRegular(10f));
        hint.setBorder(new EmptyBorder(6, 8, 10, 8));
        sidebar.add(hint, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton makeHeaderBtn(String icon, String tooltip) {
        JButton btn = new JButton(icon);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(new Color(0xdbeafe));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        return btn;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  SESSION MANAGEMENT
    // ─────────────────────────────────────────────────────────────────────────

    private void toggleSidebar() {
        isSidebarOpen = !isSidebarOpen;
        sidebarPanel.setVisible(isSidebarOpen);
        revalidate(); repaint();
    }

    private void startNewSession() {
        if (!chatHistory.isEmpty()) {
            // Lưu phiên hiện tại
            savedSessions.put(currentSessionName, new ArrayList<>(chatHistory));
            sessionListModel.removeElement(currentSessionName);
            sessionListModel.add(0, currentSessionName);
        }
        chatHistory.clear();
        chatContent.removeAll();
        chatContent.revalidate(); chatContent.repaint();

        sessionCounter++;
        currentSessionName = "Phiên " + sessionCounter + " - " + LocalDateTime.now().format(SESSION_FMT);
        lblSessionName.setText(currentSessionName);

        addMessage("AI", "Phiên chat mới đã bắt đầu! Tôi có thể giúp gì cho bạn?");
    }

    private void loadSession(String sessionName) {
        List<String[]> session = savedSessions.get(sessionName);
        if (session == null) return;

        // Lưu phiên hiện tại trước khi chuyển
        if (!chatHistory.isEmpty()) {
            savedSessions.put(currentSessionName, new ArrayList<>(chatHistory));
        }

        chatHistory.clear();
        chatContent.removeAll();
        currentSessionName = sessionName;
        lblSessionName.setText(sessionName);

        // Tái hiện tất cả tin nhắn của phiên đã lưu
        for (String[] msg : session) {
            chatHistory.add(msg);
            renderMessage(msg[0], msg[1], msg[2]);
        }
        chatContent.revalidate(); chatContent.repaint();
        scrollToBottom();
    }

    private void clearCurrentSession() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa phiên chat hiện tại?",
            "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            chatHistory.clear();
            chatContent.removeAll();
            chatContent.revalidate(); chatContent.repaint();
            addMessage("AI", "Phiên chat đã được làm mới. Hỏi tôi bất cứ điều gì nhé!");
        }
    }

    private void exportChatHistory() {
        if (chatHistory.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có nội dung chat để xuất.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Lưu lịch sử chat");
        fc.setSelectedFile(new File("LichSuChat_" + currentSessionName.replaceAll("[^a-zA-Z0-9]", "_") + ".txt"));
        fc.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(fc.getSelectedFile()), StandardCharsets.UTF_8))) {
                pw.println("=== LỊCH SỬ CHAT - " + currentSessionName + " ===");
                pw.println("Xuất lúc: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                pw.println("═".repeat(60));
                pw.println();
                for (String[] msg : chatHistory) {
                    String prefix = "AI".equals(msg[0]) ? "🤖 Trợ lý AI" : "👤 Bạn";
                    pw.println("[" + msg[2] + "] " + prefix + ":");
                    pw.println(msg[1]);
                    pw.println();
                }
                JOptionPane.showMessageDialog(this, "Đã xuất lịch sử chat thành công!", "Hoàn tất", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xuất file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MESSAGING
    // ─────────────────────────────────────────────────────────────────────────

    private void processMessage() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;

        inputField.setText("");
        addMessage("USER", msg);

        // Hiệu ứng đang gõ (typing indicator)
        JPanel typingPanel = createTypingIndicator();
        chatContent.add(typingPanel);
        chatContent.revalidate(); chatContent.repaint();
        scrollToBottom();

        final List<String[]> historySnapshot = new ArrayList<>(chatHistory);

        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                Thread.sleep(600);
                return handleQuery(msg, historySnapshot);
            }
            @Override protected void done() {
                chatContent.remove(typingPanel);
                try {
                    addMessage("AI", get());
                } catch (Exception e) {
                    addMessage("AI", "Rất tiếc, tôi gặp lỗi khi xử lý: " + e.getCause().getMessage());
                }
            }
        }.execute();
    }

    /** Lưu vào chatHistory và render lên UI */
    private void addMessage(String sender, String text) {
        String time = LocalDateTime.now().format(TIME_FMT);
        String[] entry = {sender, text, time};
        chatHistory.add(entry);
        renderMessage(sender, text, time);
    }

    /** Chỉ render lên UI (dùng khi tải lại phiên) */
    private void renderMessage(String sender, String text, String time) {
        boolean isAI = "AI".equals(sender);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(4, 0, 10, 0));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Avatar
        JLabel avatar = new JLabel(isAI ? "🤖" : "👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setVerticalAlignment(SwingConstants.TOP);

        // Bubble
        JTextArea bubble = new JTextArea(text);
        bubble.setEditable(false);
        bubble.setLineWrap(true);
        bubble.setWrapStyleWord(true);
        bubble.setFont(Util.FontUtil.getRegular(13f));
        bubble.setBackground(isAI ? Color.WHITE : new Color(0x2563eb));
        bubble.setForeground(isAI ? new Color(0x0f172a) : Color.WHITE);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));
        int maxWidth = 300;
        bubble.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));

        // Timestamp
        JLabel lblTime = new JLabel(time);
        lblTime.setFont(Util.FontUtil.getRegular(10f));
        lblTime.setForeground(new Color(0x94a3b8));

        JPanel bubbleCol = new JPanel();
        bubbleCol.setLayout(new BoxLayout(bubbleCol, BoxLayout.Y_AXIS));
        bubbleCol.setOpaque(false);
        bubble.setAlignmentX(isAI ? Component.LEFT_ALIGNMENT : Component.RIGHT_ALIGNMENT);
        lblTime.setAlignmentX(isAI ? Component.LEFT_ALIGNMENT : Component.RIGHT_ALIGNMENT);
        bubbleCol.add(bubble);
        bubbleCol.add(Box.createVerticalStrut(3));
        bubbleCol.add(lblTime);

        if (isAI) {
            wrapper.add(avatar, BorderLayout.WEST);
            wrapper.add(Box.createHorizontalStrut(8), BorderLayout.CENTER);
            JPanel left = new JPanel(new BorderLayout());
            left.setOpaque(false);
            left.add(Box.createHorizontalStrut(8), BorderLayout.WEST);
            left.add(bubbleCol, BorderLayout.CENTER);
            left.add(Box.createHorizontalStrut(60), BorderLayout.EAST);
            wrapper.add(left, BorderLayout.CENTER);
        } else {
            JPanel right = new JPanel(new BorderLayout());
            right.setOpaque(false);
            right.add(Box.createHorizontalStrut(60), BorderLayout.WEST);
            right.add(bubbleCol, BorderLayout.CENTER);
            right.add(Box.createHorizontalStrut(8), BorderLayout.EAST);
            wrapper.add(right, BorderLayout.CENTER);
            wrapper.add(avatar, BorderLayout.EAST);
        }

        chatContent.add(wrapper);
        chatContent.revalidate(); chatContent.repaint();
        scrollToBottom();
    }

    private JPanel createTypingIndicator() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(4, 44, 8, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel dot = new JLabel("⏳ Đang xử lý...");
        dot.setFont(Util.FontUtil.getRegular(12f));
        dot.setForeground(new Color(0x64748b));
        dot.setBackground(Color.WHITE);
        dot.setOpaque(true);
        dot.setBorder(new EmptyBorder(8, 12, 8, 12));
        p.add(dot);
        return p;
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar v = scrollPane.getVerticalScrollBar();
            v.setValue(v.getMaximum());
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  QUERY HANDLING
    // ─────────────────────────────────────────────────────────────────────────

    private String handleQuery(String q, List<String[]> history) throws Exception {
        StringBuilder context = new StringBuilder();
        try {
            double todayRev = Util.ClientContext.getHoaDonDAO().getDoanhThuNgay(java.time.LocalDate.now());
            context.append(String.format("Doanh thu hôm nay: %,.0f VNĐ. ", todayRev));

            java.util.Map<String, Integer> stats = Util.ClientContext.getPhongDAO().getTinhTrangPhong();
            context.append(String.format("Trạng thái phòng: %s. ", stats));

            java.util.Map<String, Double> rev6 = Util.ClientContext.getHoaDonDAO().getDoanhThu6ThangGanNhat();
            double prediction = Util.ForecastService.predictNext(rev6);
            context.append(String.format("Dự báo doanh thu tháng tới: %,.0f VNĐ. ", prediction));

            Util.WeatherService.WeatherResult weather = new Util.WeatherService().fetchWeather();
            if (weather != null) {
                context.append(String.format("Thời tiết: %s, nhiệt độ %.1f°C, độ ẩm %d%%. ",
                    weather.description, weather.tempC, weather.humidity));
            }

            java.util.List<Entity.KhuyenMai> kms = Util.ClientContext.getKhuyenMaiDAO().getAllKhuyenMaiEntity();
            if (kms != null && !kms.isEmpty()) {
                int count = 0;
                StringBuilder kmStr = new StringBuilder("Khuyến mãi hiện có: ");
                for (Entity.KhuyenMai km : kms) {
                    if (km.getTrangThai() != null && km.getTrangThai().toString().contains("DANG_DIEN_RA")) {
                        kmStr.append(km.getTenKM()).append(" (").append(km.getChietKhau()).append("). ");
                        if (++count >= 3) break;
                    }
                }
                if (count > 0) context.append(kmStr);
            }

        } catch (Exception ignored) {
            context.append("Không thể lấy dữ liệu thời gian thực. ");
        }

        // Tạo lịch sử hội thoại để gửi kèm (giới hạn 6 tin nhắn gần nhất)
        List<String[]> recentHistory = history.size() > 6
            ? history.subList(history.size() - 6, history.size())
            : history;

        return aiService.askAIWithHistory(q, context.toString(), recentHistory);
    }
}
