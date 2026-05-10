package GUI;

import DAO.ThongKeDAO;
import Util.ClientContext;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.rmi.RemoteException;

/**
 * Màn hình Thống Kê & Báo Cáo Kinh Doanh.
 * Gồm: cards tổng quan, biểu đồ doanh thu, thống kê loại phòng.
 */
public class ThongKeGUI extends JPanel implements GUI.main.MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    private static final Color CLR_PRIMARY   = new Color(0, 179, 101);
    private static final Color CLR_BG        = new Color(245, 248, 250);
    private static final Color CLR_CARD      = Color.WHITE;
    private static final Color CLR_BLUE      = new Color(52, 152, 219);
    private static final Color CLR_ORANGE    = new Color(230, 126, 34);
    private static final Color CLR_PURPLE    = new Color(142, 68, 173);

    private final ThongKeDAO dao = ClientContext.getThongKeDAO();
    private final NumberFormat moneyFmt = NumberFormat.getNumberInstance(new Locale("vi","VN"));

    private JLabel lblSoHD, lblTongTien, lblTienPhong, lblTienDV, lblTienGiam;
    private JComboBox<Integer> cbNamThang;
    private BarChartPanel chartThang, chartNam;
    private JTabbedPane tabs;
    private JTable tableLoaiPhong;
    private DefaultTableModel modelLoaiPhong;

    public ThongKeGUI() {
        setLayout(new BorderLayout(0, 10));
        setBackground(CLR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildHeader(),   BorderLayout.NORTH);
        add(buildTabs(),     BorderLayout.CENTER);

        loadSummary();
    }

    private JPanel buildHeader() {
        JPanel outer = new JPanel(new BorderLayout(0, 12));
        outer.setBackground(CLR_BG);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(Color.WHITE);
        titleRow.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0, new Color(220,220,220)),
            BorderFactory.createEmptyBorder(14,16,14,16)));
        JLabel title = new JLabel("\uD83D\uDCC8  Th\u1ed1ng K\u00ea & B\u00e1o C\u00e1o Kinh Doanh");
        title.setFont(Util.FontUtil.getBold(22f));
        title.setForeground(new Color(30,30,30));
        JPanel topBarRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        topBarRight.setOpaque(false);
        
        JButton btnExport = styledButton("📥 Xuất Báo Cáo", new Color(0x059669), Color.WHITE);
        btnExport.addActionListener(e -> {
            if (tabs != null) {
                int idx = tabs.getSelectedIndex();
                if (idx == 2) Util.ExcelExporter.exportTable(tableLoaiPhong, "Thong_Ke_Loai_Phong_" + LocalDate.now());
                else JOptionPane.showMessageDialog(this, "Vui l\u00f2ng ch\u1ecdn tab 'Lo\u1ea1i Phong' \u0111\u1ec3 xu\u1ea5t d\u1eef li\u1ec7u b\u1ea3ng bi\u1ec3u.");
            }
        });
        
        LocalDate now = LocalDate.now();
        JLabel sub = new JLabel("T\u1ed5ng quan th\u00e1ng " + now.getMonthValue() + "/" + now.getYear());
        sub.setFont(Util.FontUtil.getRegular(13f));
        sub.setForeground(Color.GRAY);
        
        topBarRight.add(btnExport);
        topBarRight.add(sub);
        
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(topBarRight, BorderLayout.EAST);
        outer.add(titleRow, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setBackground(CLR_BG);
        cards.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        lblSoHD    = new JLabel("\u2014");
        lblTongTien= new JLabel("\u2014");
        lblTienPhong=new JLabel("\u2014");
        lblTienDV  = new JLabel("\u2014");
        lblTienGiam= new JLabel("\u2014");

        cards.add(buildCard("\ud83e\uddbf H\u00f3a \u0110\u01a1n",     lblSoHD,     CLR_PRIMARY));
        cards.add(buildCard("\uD83D\uDCB0 Doanh Thu", lblTongTien, CLR_BLUE));
        cards.add(buildCard("\ud83d\udecf\ufe0f Ti\u1ec1n Phong",   lblTienPhong, CLR_ORANGE));
        cards.add(buildCard("\ud83d\udecf\ufe0f Ti\u1ec1n D\u1ecbch V\u1ee5", lblTienDV,   CLR_PURPLE));
        cards.add(buildCard("\ud83c\udf81 Ti\u1ec1n Gi\u1ea3m",    lblTienGiam, new Color(231,76,60)));
        outer.add(cards, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CLR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220,220,220), 1, true),
            BorderFactory.createEmptyBorder(12,14,12,14)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx=0; gc.gridy=0; gc.anchor=GridBagConstraints.WEST;
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(4, 36));
        gc.insets = new Insets(0,0,0,10);
        card.add(accentBar, gc);

        JPanel textPanel = new JPanel(new BorderLayout(0,4));
        textPanel.setBackground(CLR_CARD);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Util.FontUtil.getRegular(12f));
        titleLbl.setForeground(Color.GRAY);
        valueLabel.setFont(Util.FontUtil.getBold(15f));
        valueLabel.setForeground(accent);
        textPanel.add(titleLbl, BorderLayout.NORTH);
        textPanel.add(valueLabel, BorderLayout.CENTER);

        gc.gridx=1; gc.weightx=1; gc.fill=GridBagConstraints.HORIZONTAL;
        gc.insets=new Insets(0,0,0,0);
        card.add(textPanel, gc);
        return card;
    }

    private JTabbedPane buildTabs() {
        tabs = new JTabbedPane();
        tabs.setFont(Util.FontUtil.getRegular(14f));
        tabs.setBackground(CLR_BG);

        tabs.addTab("\uD83D\uDCC5 Theo Th\u00e1ng", buildTabThang());
        tabs.addTab("\ud83d\udcc6 Theo N\u0103m",   buildTabNam());
        tabs.addTab("\ud83c\udfe8 Lo\u1ea1i Phong",  buildTabLoaiPhong());

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) loadChartThang();
            else if (idx == 1) loadChartNam();
            else loadTableLoaiPhong();
        });
        SwingUtilities.invokeLater(this::loadChartThang);
        return tabs;
    }

    private JPanel buildTabThang() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(CLR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(14,10,10,10));

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrl.setBackground(CLR_BG);
        cbNamThang = new JComboBox<>();
        try {
            for (int y : dao.getAvailableYears()) cbNamThang.addItem(y);
        } catch (RemoteException e) { cbNamThang.addItem(LocalDate.now().getYear()); }

        JButton btnLoad = styledButton("Xem bi\u1ec3u \u0111\u1ed3", CLR_PRIMARY, Color.WHITE);
        btnLoad.addActionListener(e -> loadChartThang());
        JButton btnDownload = styledButton("T\u1ea3i bi\u1ec3u \u0111\u1ed3", CLR_PRIMARY, Color.WHITE);
        btnDownload.addActionListener(e -> exportChartToImage(chartThang, "BieuDoDoanhThu_Thang"));
        ctrl.add(new JLabel("N\u0103m:")); ctrl.add(cbNamThang); ctrl.add(btnLoad); ctrl.add(btnDownload);
        p.add(ctrl, BorderLayout.NORTH);

        chartThang = new BarChartPanel(null, "Doanh Thu Theo Th\u00e1ng", CLR_PRIMARY);
        p.add(new JScrollPane(chartThang), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTabNam() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(CLR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(14,10,10,10));

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ctrl.setBackground(CLR_BG);
        JButton btnLoad = styledButton("Xem bi\u1ec3u \u0111\u1ed3", CLR_BLUE, Color.WHITE);
        btnLoad.addActionListener(e -> loadChartNam());
        JButton btnDownload = styledButton("T\u1ea3i bi\u1ec3u \u0111\u1ed3", CLR_BLUE, Color.WHITE);
        btnDownload.addActionListener(e -> exportChartToImage(chartNam, "BieuDoDoanhThu_Nam"));
        ctrl.add(btnLoad); ctrl.add(btnDownload);
        p.add(ctrl, BorderLayout.NORTH);

        chartNam = new BarChartPanel(null, "Doanh Thu Theo N\u0103m", CLR_BLUE);
        p.add(new JScrollPane(chartNam), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTabLoaiPhong() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(CLR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(14,10,10,10));

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        ctrl.setBackground(CLR_BG);
        JButton btnLoad = styledButton("Xem th\u1ed1ng k\u00ea", CLR_PURPLE, Color.WHITE);
        btnLoad.addActionListener(e -> loadTableLoaiPhong());
        JButton btnDownload = styledButton("T\u1ea3i th\u1ed1ng k\u00ea", CLR_PURPLE, Color.WHITE);
        btnDownload.addActionListener(e -> Util.ExcelExporter.exportTable(tableLoaiPhong, "ThongKe_LoaiPhong"));
        ctrl.add(btnLoad); ctrl.add(btnDownload);
        p.add(ctrl, BorderLayout.NORTH);

        modelLoaiPhong = new DefaultTableModel(new String[]{"Lo\u1ea1i Phong", "S\u1ed1 L\u01b0\u1ee3t Thu\u00ea", "Doanh Thu (\u0111)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableLoaiPhong = new JTable(modelLoaiPhong);
        tableLoaiPhong.setFont(Util.FontUtil.getRegular(14f));
        tableLoaiPhong.setRowHeight(36);
        tableLoaiPhong.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 240, 255));
                return this;
            }
        });

        p.add(new JScrollPane(tableLoaiPhong), BorderLayout.CENTER);
        return p;
    }

    private void loadSummary() {
        try {
            LocalDate now = LocalDate.now();
            Object[] data = dao.getTongQuanThang(now.getMonthValue(), now.getYear());
            lblSoHD.setText(String.valueOf(data[0]));
            lblTongTien.setText(moneyFmt.format(data[1]) + "\u0111");
            lblTienPhong.setText(moneyFmt.format(data[2]) + "\u0111");
            lblTienDV.setText(moneyFmt.format(data[3]) + "\u0111");
            lblTienGiam.setText(moneyFmt.format(data[4]) + "\u0111");
        } catch (RemoteException e) {}
    }

    @Override
    public void refreshData() {
        loadSummary();
        if (tabs != null) {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) loadChartThang();
            else if (idx == 1) loadChartNam();
            else loadTableLoaiPhong();
        }
    }

    private void loadChartThang() {
        try {
            if (cbNamThang.getSelectedItem() == null) return;
            int nam = (int) cbNamThang.getSelectedItem();
            Map<String, BigDecimal> data = dao.getDoanhThuTheoThang(nam);
            chartThang.setData(data, "Doanh Thu Theo Th\u00e1ng \u2014 N\u0103m " + nam);
            chartThang.repaint();
        } catch (RemoteException e) {}
    }

    private void loadChartNam() {
        try {
            Map<String, BigDecimal> data = dao.getDoanhThuTheoNam();
            chartNam.setData(data, "Doanh Thu Theo N\u0103m");
            chartNam.repaint();
        } catch (RemoteException e) {}
    }

    private void loadTableLoaiPhong() {
        try {
            modelLoaiPhong.setRowCount(0);
            List<Object[]> rows = dao.getTopLoaiPhong(10);
            for (Object[] r : rows) {
                modelLoaiPhong.addRow(new Object[]{r[0], r[1], moneyFmt.format(r[2]) + "\u0111"});
            }
        } catch (RemoteException e) {}
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Util.FontUtil.getRegular(13f));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void exportChartToImage(JPanel panel, String defaultName) {
        if (panel == null || panel.getWidth() == 0 || panel.getHeight() == 0) {
            JOptionPane.showMessageDialog(this, "Bi\u1ec3u \u0111\u1ed3 ch\u01b0a \u0111\u01b0\u1ee3c hi\u1ec3n th\u1ecb!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("L\u01b0u bi\u1ec3u \u0111\u1ed3");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Images", "png"));
        fileChooser.setSelectedFile(new java.io.File(defaultName + ".png"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            if (!file.getAbsolutePath().toLowerCase().endsWith(".png")) {
                file = new java.io.File(file.getAbsolutePath() + ".png");
            }
            try {
                java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(panel.getWidth(), panel.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
                panel.paint(img.getGraphics());
                javax.imageio.ImageIO.write(img, "png", file);
                JOptionPane.showMessageDialog(this, "T\u1ea3i bi\u1ec3u \u0111\u1ed3 th\u00e0nh c\u00f4ng!\n" + file.getAbsolutePath(), "Th\u00e0nh c\u00f4ng", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "L\u1ed7i khi l\u01b0u \u1ea3nh: " + ex.getMessage(), "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static class BarChartPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private Map<String, BigDecimal> data;
        private String chartTitle;
        private final Color barColor;

        BarChartPanel(Map<String, BigDecimal> data, String title, Color barColor) {
            this.data = data;
            this.chartTitle = title;
            this.barColor = barColor;
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(700, 380));
        }

        void setData(Map<String, BigDecimal> data, String title) {
            this.data = data;
            this.chartTitle = title;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();
            int padL=60, padR=20, padT=40, padB=50;
            int cW = W - padL - padR, cH = H - padT - padB;
            BigDecimal maxVal = data.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
            if (maxVal.compareTo(BigDecimal.ZERO) == 0) maxVal = BigDecimal.ONE;
            int n = data.size();
            int barW = Math.min(55, cW / (n + 1));
            int gap = (cW - n * barW) / (n + 1);
            int i = 0;
            for (Map.Entry<String, BigDecimal> e : data.entrySet()) {
                int barH = (int)((e.getValue().doubleValue() / maxVal.doubleValue()) * cH);
                int x = padL + gap + i * (barW + gap);
                int y = padT + cH - barH;
                g2.setColor(barColor);
                g2.fillRect(x, y, barW, barH);
                g2.setColor(Color.BLACK);
                g2.drawString(e.getKey(), x + (barW/4), padT + cH + 20);
                i++;
            }
        }
    }
}
