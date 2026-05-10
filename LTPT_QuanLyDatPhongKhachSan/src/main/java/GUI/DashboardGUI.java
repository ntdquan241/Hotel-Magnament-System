package GUI;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Util.FontUtil;
import GUI.main.MainGUI;

/**
 * DashboardGUI — Trung tâm điều hành khách sạn thông minh (Standard 11/10)
 * - Tích hợp đồng hồ đồng bộ hệ thống v\u00e0 widget thời tiết thực.
 * - Sơ đồ phòng Mini-Live giúp giám sát trạng thái phòng ngay lập tức.
 * - Danh sách Check-in/Out trong ngày giúp nhân viên chủ động đón khách.
 * - Hệ thống cảnh báo thông minh (Overdue, Maintenance) v\u00e0 ghi chú nội bộ.
 * - Tự động làm mới dữ liệu sau mỗi 60 giây (Auto-Refresh).
 */
public class DashboardGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    // --- Bảng màu cao cấp (Jade & Slate) ---
    private static final Color C_BG         = new Color(0xf8fafc); // Slate 50
    private static final Color C_EMERALD    = new Color(0x059669); // Emerald 600
    private JLabel lblClock, lblDate, lblWeather;
    private JLabel lblRevenue, lblRooms, lblBookings, lblForecast;
    private JPanel pnlRecentActivity, pnlMiniRoomGrid, pnlAttentionRooms, pnlTimeline;
    private GUI.components.ModernPieChart pieChartRooms;
    private final Util.WeatherService weatherService = new Util.WeatherService();

    public DashboardGUI() {
        setLayout(new BorderLayout());
        setBackground(C_BG);
        
        initUI();
        startClock();
        refreshData();
    }

    private void initUI() {
        JPanel scrollContent = new JPanel();
        scrollContent.setLayout(new BorderLayout(25, 25));
        scrollContent.setOpaque(false);
        scrollContent.setBorder(new EmptyBorder(30, 40, 30, 40));

        // --- PHẦN ĐẦU: CHÀO MỪNG & THỜI TIẾT ---
        JPanel pnlTop = new JPanel(new BorderLayout(25, 0));
        pnlTop.setOpaque(false);
        
        JPanel pnlWelcome = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlWelcome.setOpaque(false);
        JLabel lblWelcome = new JLabel("H\u1ec7 Th\u1ed1ng Qu\u1ea3n Tr\u1ecb Trung T\u00e2m Gia Minh \ud83d\udc4b");
        lblWelcome.setFont(FontUtil.getBold(28f));
        JLabel lblSub = new JLabel("Ch\u00e0o m\u1eebng tr\u1edf l\u1ea1i. H\u00f4m nay l\u00e0 m\u1ed9t ng\u00e0y tuy\u1ec7t v\u1eddi \u0111\u1ec3 v\u1eadn h\u00e0nh kh\u00e1ch s\u1ea1n!");
        lblSub.setFont(FontUtil.getRegular(14f));
        lblSub.setForeground(new Color(0x64748b));
        pnlWelcome.add(lblWelcome);
        pnlWelcome.add(lblSub);
        
        pnlTop.add(pnlWelcome, BorderLayout.WEST);
        pnlTop.add(buildTimeWeatherCard(), BorderLayout.EAST);
        
        scrollContent.add(pnlTop, BorderLayout.NORTH);

        // --- PHẦN THÂN: THỐNG KÊ & NỘI DUNG CHÍNH ---
        JPanel pnlCenter = new JPanel(new BorderLayout(25, 25));
        pnlCenter.setOpaque(false);

        // 1. Stats Row
        pnlCenter.add(buildStatsGrid(), BorderLayout.NORTH);

        // 2. Split: Room Grid (Left) & Activity (Right)
        JPanel pnlSplit = new JPanel(new BorderLayout(25, 0));
        pnlSplit.setOpaque(false);
        
        pnlSplit.add(buildRoomChartSection(), BorderLayout.WEST);
        
        JPanel pnlCenterCol = new JPanel(new BorderLayout(0, 25));
        pnlCenterCol.setOpaque(false);
        pnlCenterCol.add(buildMiniRoomSection(), BorderLayout.NORTH);
        pnlCenterCol.add(buildAttentionWidget(), BorderLayout.CENTER);
        
        pnlSplit.add(pnlCenterCol, BorderLayout.CENTER);
        pnlSplit.add(buildActivitySidebar(), BorderLayout.EAST);
        
        pnlCenter.add(pnlSplit, BorderLayout.CENTER);

        scrollContent.add(pnlCenter, BorderLayout.CENTER);

        JScrollPane sp = new JScrollPane(scrollContent);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildTimeWeatherCard() {
        JPanel card = createPremiumCard();
        card.setLayout(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        card.setPreferredSize(new Dimension(480, 80));

        lblClock = new JLabel("14:30:00");
        lblClock.setFont(FontUtil.getBold(26f));
        lblClock.setForeground(C_EMERALD);
        
        lblDate = new JLabel("Th\u1ee9 N\u0103m, 07/05");
        lblDate.setFont(FontUtil.getRegular(14f));
        lblDate.setForeground(new Color(0x64748b));
        
        lblWeather = new JLabel("\u0110ang t\u1ea3i th\u1eddi ti\u1ebft...");
        lblWeather.setFont(FontUtil.getRegular(14f));
        lblWeather.setForeground(new Color(0x64748b));
        
        card.add(lblClock);
        card.add(new JSeparator(SwingConstants.VERTICAL));
        card.add(lblDate);
        card.add(lblWeather);
        
        return card;
    }

    private JPanel buildStatsGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 25, 0));
        grid.setOpaque(false);
        
        lblRevenue  = new JLabel("0 \u0111\u00e3");
        lblRooms    = new JLabel("0%");
        lblBookings = new JLabel("0");
        lblForecast = new JLabel("\u1ed4n \u0111\u1ecbnh");

        grid.add(createStatCard("DOANH THU H\u00d4M NAY", lblRevenue, "\ud83d\udcc8 T\u0103ng tr\u01b0\u1edfng t\u1ed1t", new Color(0xecfdf5), C_EMERALD));
        grid.add(createStatCard("C\u00d4NG SU\u1ea4T PH\u00d2NG", lblRooms, "\ud83c\udfe0 Tr\u1ef1c quan", new Color(0xeff6ff), new Color(0x3b82f6)));
        grid.add(createStatCard("PHI\u1ebeU \u0110\u1eb6T M\u1edaI", lblBookings, "\u2728 \u0110ang ch\u1edd duy\u1ec7t", new Color(0xfff7ed), new Color(0xf59e0b)));
        grid.add(createStatCard("D\u1ef0 B\u00c1O TH\u00c1NG T\u1edaI", lblForecast, "\ud83e\udd16 AI Prediction", new Color(0xf5f3ff), new Color(0x7c3aed)));
        
        return grid;
    }

    private JPanel buildMiniRoomSection() {
        JPanel p = createPremiumCard();
        p.setBackground(Color.WHITE);
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblTitle = new JLabel("T\u00ecnh Tr\u1ea1ng Phong Th\u1eddi Gian Th\u1ef1c");
        lblTitle.setFont(FontUtil.getBold(18f));
        p.add(lblTitle, BorderLayout.NORTH);

        pnlMiniRoomGrid = new JPanel(new GridLayout(0, 8, 10, 10));
        pnlMiniRoomGrid.setOpaque(false);
        p.add(pnlMiniRoomGrid, BorderLayout.CENTER);

        // Ch\u00fa th\u00edch
        JPanel pnlLegend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlLegend.setOpaque(false);
        pnlLegend.add(createDot("Tr\u1ed1ng", new Color(67, 160, 71)));
        pnlLegend.add(createDot("S\u1eed d\u1ee5ng", new Color(229, 57, 53)));
        pnlLegend.add(createDot("\u0110\u1eb7t tr\u01b0\u1edbc", new Color(0, 122, 255)));
        pnlLegend.add(createDot("D\u1ecdn d\u1eb9p", new Color(255, 179, 0)));
        pnlLegend.add(createDot("B\u1ea3o tr\u00ec", new Color(117, 117, 117)));
        p.add(pnlLegend, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildRoomChartSection() {
        JPanel p = createPremiumCard();
        p.setPreferredSize(new Dimension(300, 0));
        p.setBackground(Color.WHITE);
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblTitle = new JLabel("T\u1ef7 L\u1ec7 Tr\u1ea1ng Th\u00e1i Ph\u00f2ng");
        lblTitle.setFont(FontUtil.getBold(18f));
        p.add(lblTitle, BorderLayout.NORTH);

        pieChartRooms = new GUI.components.ModernPieChart();
        pieChartRooms.setPreferredSize(new Dimension(200, 200));
        p.add(pieChartRooms, BorderLayout.CENTER);

        return p;
    }

    private JPanel buildAttentionWidget() {
        JPanel p = createPremiumCard();
        p.setBackground(Color.WHITE);
        p.setLayout(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblTitle = new JLabel("\u26a0 Ph\u00f2ng C\u1ea7n Ch\u00fa \u00dd");
        lblTitle.setFont(FontUtil.getBold(18f));
        lblTitle.setForeground(new Color(0xd97706));
        p.add(lblTitle, BorderLayout.NORTH);

        pnlAttentionRooms = new JPanel();
        pnlAttentionRooms.setLayout(new BoxLayout(pnlAttentionRooms, BoxLayout.Y_AXIS));
        pnlAttentionRooms.setOpaque(false);
        
        JScrollPane sp = new JScrollPane(pnlAttentionRooms);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setPreferredSize(new Dimension(0, 150));
        p.add(sp, BorderLayout.CENTER);

        return p;
    }

    private JPanel buildActivitySidebar() {
        JPanel p = createPremiumCard();
        p.setPreferredSize(new Dimension(340, 0));
        p.setBackground(Color.WHITE);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblTitle = new JLabel("Ho\u1ea1t \u0110\u1ed9ng G\u1ea7n \u0110\u00e2y");
        lblTitle.setFont(FontUtil.getBold(18f));
        p.add(lblTitle, BorderLayout.NORTH);

        pnlRecentActivity = new JPanel();
        pnlRecentActivity.setLayout(new BoxLayout(pnlRecentActivity, BoxLayout.Y_AXIS));
        pnlRecentActivity.setOpaque(false);
        
        JScrollPane spLog = new JScrollPane(pnlRecentActivity);
        spLog.setBorder(null);
        spLog.setOpaque(false);
        spLog.getViewport().setOpaque(false);
        
        // C2: Timeline check-in hôm nay
        JPanel pnlTimelineWrapper = new JPanel(new BorderLayout(0, 10));
        pnlTimelineWrapper.setOpaque(false);
        pnlTimelineWrapper.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xe2e8f0)));
        JLabel lblTimelineTitle = new JLabel("\ud83d\udcc5 L\u1ecbch Check-in H\u00f4m Nay");
        lblTimelineTitle.setFont(FontUtil.getBold(15f));
        lblTimelineTitle.setBorder(new EmptyBorder(15, 0, 5, 0));
        
        pnlTimeline = new JPanel();
        pnlTimeline.setLayout(new BoxLayout(pnlTimeline, BoxLayout.Y_AXIS));
        pnlTimeline.setOpaque(false);
        JScrollPane spTime = new JScrollPane(pnlTimeline);
        spTime.setBorder(null);
        spTime.setOpaque(false);
        spTime.getViewport().setOpaque(false);
        spTime.setPreferredSize(new Dimension(0, 150));
        
        pnlTimelineWrapper.add(lblTimelineTitle, BorderLayout.NORTH);
        pnlTimelineWrapper.add(spTime, BorderLayout.CENTER);
        
        JPanel rightContent = new JPanel(new BorderLayout());
        rightContent.setOpaque(false);
        rightContent.add(spLog, BorderLayout.CENTER);
        rightContent.add(pnlTimelineWrapper, BorderLayout.SOUTH);

        p.add(rightContent, BorderLayout.CENTER);

        return p;
    }

    private JPanel createStatCard(String title, JLabel val, String sub, Color bg, Color fg) {
        JPanel card = createPremiumCard();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FontUtil.getBold(12f));
        lblTitle.setForeground(new Color(0x64748b));
        
        val.setFont(FontUtil.getBold(26f));
        val.setForeground(new Color(0x1e293b));
        
        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(FontUtil.getBold(12f));
        lblSub.setForeground(fg);
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        
        return card;
    }

    private JPanel createPremiumCard() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createLineBorder(Color.decode("#e2e8f0"), 1));
        return p;
    }

    private JPanel createDot(String text, Color c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(8, 8));
        dot.setBackground(c);
        // Removed arc: 999 from JPanel
        p.add(dot);
        JLabel l = new JLabel(text);
        l.setFont(FontUtil.getRegular(12f));
        l.setForeground(Color.GRAY);
        p.add(l);
        return p;
    }

    @Override
    public void refreshData() {
        new SwingWorker<Map<String, Object>, Void>() {
            @Override protected Map<String, Object> doInBackground() throws Exception {
                Map<String, Object> d = new HashMap<>();
                d.put("stats", ClientContext.getPhongDAO().getTinhTrangPhong());
                d.put("revenue", ClientContext.getHoaDonDAO().getDoanhThuNgay(java.time.LocalDate.now()));
                d.put("rooms", ClientContext.getPhongDAO().getDanhSachPhongFull());
                d.put("logs", ClientContext.getLichSuThaoTacDAO().getRecentLogs(10));
                d.put("weather", weatherService.fetchWeather());
                
                java.util.Map<String, Double> history = ClientContext.getHoaDonDAO().getDoanhThu6ThangGanNhat();
                double prediction = Util.ForecastService.predictNext(history);
                d.put("forecast", prediction);
                
                return d;
            }

            @SuppressWarnings("unchecked")
            @Override protected void done() {
                try {
                    Map<String, Object> data = get();
                    updateStatsDisplay(data);
                    
                    List<Object[]> rooms = (List<Object[]>) data.get("rooms");
                    updateMiniRoomGrid(rooms);
                    updateAttentionRooms(rooms);
                    
                    updateRecentActivity((List<Entity.LichSuThaoTac>) data.get("logs"));
                    updateTimelineCheckin();
                    
                    Util.WeatherService.WeatherResult weather = (Util.WeatherService.WeatherResult) data.get("weather");
                    if (weather != null) {
                        lblWeather.setText(weather.toDisplayString());
                    } else {
                        lblWeather.setText("N/A");
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    @SuppressWarnings("unchecked")
    private void updateStatsDisplay(Map<String, Object> data) {
        Map<String, Integer> stats = (Map<String, Integer>) data.get("stats");
        int total = stats.values().stream().mapToInt(i -> i).sum();
        int used = stats.getOrDefault("\u0110ang s\u1eed d\u1ee5ng", 0);
        lblRooms.setText(used + "/" + total);
        
        Double rev = (Double) data.get("revenue");
        lblRevenue.setText(String.format("%,.0f \u20AB", rev != null ? rev : 0.0));
        
        Double fore = (Double) data.get("forecast");
        lblForecast.setText(String.format("~ %,.0f \u20AB", fore != null ? fore : 0.0));
        
        // Cập nhật biểu đồ C11
        pieChartRooms.clearData();
        if (total > 0) {
            stats.forEach((k, v) -> {
                if (v > 0) {
                    pieChartRooms.addData(k, v, getColorForStatus(k));
                }
            });
        }
    }

    private void updateMiniRoomGrid(List<Object[]> rooms) {
        pnlMiniRoomGrid.removeAll();
        for (Object[] r : rooms) {
            String status = r[2].toString();
            Color c = getColorForStatus(status);
            
            JPanel cell = new JPanel();
            cell.setPreferredSize(new Dimension(35, 30));
            cell.setBackground(c);
            // Removed unsupported arc: 6 from cell
            cell.setToolTipText("Phong " + r[0] + " - " + r[2]);
            pnlMiniRoomGrid.add(cell);
        }
        pnlMiniRoomGrid.revalidate();
        pnlMiniRoomGrid.repaint();
    }

    private void updateRecentActivity(List<Entity.LichSuThaoTac> logs) {
        pnlRecentActivity.removeAll();
        if (logs != null && !logs.isEmpty()) {
            for (Entity.LichSuThaoTac log : logs) {
                String activity = log.getHanhDong() + ": " + log.getMoTaChiTiet();
                pnlRecentActivity.add(createActivityItem(activity, log.getThoiGian().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))));
                pnlRecentActivity.add(Box.createVerticalStrut(15));
            }
        } else {
            JLabel lblNone = new JLabel("Kh\u00f4ng c\u00f3 ho\u1ea1t \u0111\u1ed9ng n\u00e0o g\u1ea7n \u0111\u00e2y.");
            lblNone.setFont(FontUtil.getRegular(13f));
            lblNone.setForeground(Color.GRAY);
            pnlRecentActivity.add(lblNone);
        }
        pnlRecentActivity.revalidate();
        pnlRecentActivity.repaint();
    }
    
    private void updateAttentionRooms(List<Object[]> rooms) {
        pnlAttentionRooms.removeAll();
        if (rooms != null) {
            for (Object[] r : rooms) {
                String status = r[2].toString().toLowerCase();
                if (status.contains("d\u1ecdn") || status.contains("b\u1ea3o tr\u00ec")) {
                    JPanel item = new JPanel(new BorderLayout(10, 0));
                    item.setOpaque(false);
                    JLabel icon = new JLabel(status.contains("d\u1ecdn") ? "\ud83e\uddf9" : "\ud83d\udee0");
                    JLabel text = new JLabel("Ph\u00f2ng " + r[0] + " \u0111ang " + status);
                    text.setFont(FontUtil.getRegular(14f));
                    item.add(icon, BorderLayout.WEST);
                    item.add(text, BorderLayout.CENTER);
                    item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                    item.setBorder(new EmptyBorder(5, 5, 5, 5));
                    pnlAttentionRooms.add(item);
                    pnlAttentionRooms.add(Box.createVerticalStrut(8));
                }
            }
        }
        if (pnlAttentionRooms.getComponentCount() == 0) {
            JLabel lblOk = new JLabel("\u2714 M\u1ecdi ph\u00f2ng \u0111\u1ec1u \u1ed5n \u0111\u1ecbnh!");
            lblOk.setFont(FontUtil.getRegular(14f));
            lblOk.setForeground(C_EMERALD);
            pnlAttentionRooms.add(lblOk);
        }
        pnlAttentionRooms.revalidate();
        pnlAttentionRooms.repaint();
    }
    
    private void updateTimelineCheckin() {
        pnlTimeline.removeAll();
        // Giả lập dữ liệu checkin trong ngày từ PhieuDatPhongDAO
        new SwingWorker<List<Entity.PhieuDatPhong>, Void>() {
            @Override protected List<Entity.PhieuDatPhong> doInBackground() throws Exception {
                // Fetch phiếu đặt trong ngày chưa nhận phòng hoặc đã nhận phòng
                return ClientContext.getPhieuDatPhongDAO().getAllPhieuDatPhong().stream()
                    .filter(p -> p.getNgayNhan() != null && p.getNgayNhan().equals(java.time.LocalDate.now()) && 
                        (p.getTinhTrang() == enums.TrangThaiPhieuDat.CHO_NHAN || p.getTinhTrang() == enums.TrangThaiPhieuDat.DA_NHAN))
                    .collect(java.util.stream.Collectors.toList());
            }
            @Override protected void done() {
                try {
                    List<Entity.PhieuDatPhong> list = get();
                    for (Entity.PhieuDatPhong p : list) {
                        JPanel item = new JPanel(new BorderLayout(10, 0));
                        item.setOpaque(false);
                        
                        boolean daNhan = p.getTinhTrang() == enums.TrangThaiPhieuDat.DA_NHAN;
                        JLabel time = new JLabel(daNhan ? "Đã nhận" : "Dự kiến"); 
                        time.setFont(FontUtil.getBold(13f));
                        time.setForeground(daNhan ? new Color(0x059669) : new Color(0x3b82f6));
                        
                        JLabel text = new JLabel("Kh\u00e1ch: " + p.getMaKhachHang() + " nh\u1eadn ph\u00f2ng " + p.getMaPhong());
                        text.setFont(FontUtil.getRegular(13f));
                        
                        item.add(time, BorderLayout.WEST);
                        item.add(text, BorderLayout.CENTER);
                        pnlTimeline.add(item);
                        pnlTimeline.add(Box.createVerticalStrut(10));
                    }
                    if (list.isEmpty()) {
                        JLabel lblNone = new JLabel("Kh\u00f4ng c\u00f3 l\u1ecbch Check-in n\u00e0o h\u00f4m nay.");
                        lblNone.setFont(FontUtil.getRegular(13f));
                        lblNone.setForeground(Color.GRAY);
                        pnlTimeline.add(lblNone);
                    }
                    pnlTimeline.revalidate();
                    pnlTimeline.repaint();
                } catch(Exception e) {}
            }
        }.execute();
    }

    private JPanel createActivityItem(String text, String time) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        
        JLabel lblTime = new JLabel(time);
        lblTime.setFont(FontUtil.getBold(12f));
        lblTime.setForeground(C_EMERALD);
        
        JTextArea txt = new JTextArea(text);
        txt.setWrapStyleWord(true);
        txt.setLineWrap(true);
        txt.setOpaque(false);
        txt.setEditable(false);
        txt.setFocusable(false);
        txt.setFont(FontUtil.getRegular(12f));
        txt.setForeground(new Color(0x334155));
        
        p.add(lblTime, BorderLayout.WEST);
        p.add(txt, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return p;
    }

    private void startClock() {
        new Timer(1000, e -> {
            lblClock.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
            lblDate.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }).start();
    }
    
    private Color getColorForStatus(String tt) {
        if (tt == null) return new Color(158, 158, 158);
        String s = tt.toLowerCase().trim();
        if (s.contains("tr\u1ed1ng")) return new Color(67, 160, 71); // Green
        if (s.contains("\u0111ang s\u1eed d\u1ee5ng")) return new Color(229, 57, 53); // Red
        if (s.contains("\u0111\u00e3 \u0111\u1eb7t") || s.contains("\u0111\u1eb7t tr\u01b0\u1edbc")) return new Color(0, 122, 255); // Blue
        if (s.contains("\u0111ang d\u1ecdn d\u1eb9p") || s.contains("\u0111ang d\u1ecdn") || s.contains("d\u1ecdn d\u1eb9p")) return new Color(255, 179, 0); // Amber
        if (s.contains("b\u1ea3o tr\u00ec")) return new Color(117, 117, 117); // Gray
        if (s.contains("t\u1edbi h\u1ea1n")) return new Color(251, 140, 0); // Orange
        return new Color(158, 158, 158);
    }
}
