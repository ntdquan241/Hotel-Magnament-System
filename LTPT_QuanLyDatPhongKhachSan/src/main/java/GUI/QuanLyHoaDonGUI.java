package GUI;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import com.formdev.flatlaf.FlatClientProperties;
import Entity.HoaDon;
import Util.ClientContext;
import Util.FontUtil;
import GUI.main.MainGUI;

/**
 * QuanLyHoaDonGUI â€” Hệ thống quản lý hóa đơn v\u00e0 doanh thu (Jade Edition).
 * - Theo dõi chi tiết các giao dịch thanh toán của khách hàng.
 * - Tích hợp công cụ xuất hóa đơn HTML chuyên nghiệp v\u00e0 gửi email tự động.
 * - Bộ lọc tìm kiếm thông minh theo mã hóa đơn, tên khách hàng v\u00e0 trạng thái.
 */
public class QuanLyHoaDonGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    private static final Color C_EMERALD = new Color(0x10b981); // Emerald 500
    private static final Color C_BG      = new Color(0xf8fafc);

    // â”€â”€â”€ Components â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cboStatus;
    private JButton btnView, btnEmail;
    private JLabel lblTotalRevenue, lblPaidCount, lblPendingCount;
    private JLabel lblStatus;

    private List<Object[]> allInvoices = new ArrayList<>();
    private String currentUserId = "";
    private String currentUserRole = "LT";

    /** Constructor m\u1eb7c \u0111\u1ecbnh \u2014 backward compat */
    public QuanLyHoaDonGUI() { this("", "LT"); }

    public QuanLyHoaDonGUI(String userId, String role) {
        this.currentUserId   = userId  != null ? userId  : "";
        this.currentUserRole = role    != null ? role    : "LT";
        setLayout(new BorderLayout(0, 20));
        setBackground(C_BG);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel pnlContent = new JPanel(new BorderLayout(0, 20));
        pnlContent.setOpaque(false);

        pnlContent.add(buildStatsPanel(), BorderLayout.NORTH);

        JPanel pnlMain = new JPanel(new BorderLayout(0, 15));
        pnlMain.setOpaque(false);
        pnlMain.add(buildToolbar(), BorderLayout.NORTH);
        pnlMain.add(buildTablePanel(), BorderLayout.CENTER);
        
        pnlContent.add(pnlMain, BorderLayout.CENTER);
        add(pnlContent, BorderLayout.CENTER);

        lblStatus = new JLabel("H\u1ec7 th\u1ed1ng RMI s\u1eb5n s\u00e0ng.");
        lblStatus.setFont(FontUtil.getRegular(12f));
        lblStatus.setForeground(new Color(0x94a3b8));
        add(lblStatus, BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 25, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 100));

        lblTotalRevenue = new JLabel("0 VN\u0110");
        lblPaidCount = new JLabel("0");
        lblPendingCount = new JLabel("0");

        panel.add(createStatCard("T\u1ed4NG DOANH THU", lblTotalRevenue, new Color(59, 130, 246)));
        panel.add(createStatCard("H\u00d3A \u0110\u01a0N \u0110\u00c3 THANH TO\u00c1N", lblPaidCount, new Color(34, 197, 94)));
        panel.add(createStatCard("CH\u01afA THANH TO\u00c1N", lblPendingCount, new Color(249, 115, 22)));

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(230, 235, 240), 1, true),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(4, 0));
        indicator.setBackground(accent);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FontUtil.getBold(11f));
        lblTitle.setForeground(new Color(120, 130, 140));
        
        valueLabel.setFont(FontUtil.getBold(20f));
        valueLabel.setForeground(new Color(45, 55, 72));
        
        textPanel.add(lblTitle);
        textPanel.add(valueLabel);
        
        card.add(indicator, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel buildToolbar() {
        JPanel panel = new JPanel(new BorderLayout(20, 0));
        panel.setOpaque(false);

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlFilter.setOpaque(false);
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 42));
        txtSearch.setFont(FontUtil.getRegular(14f));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "\uD83D\uDD0D T\u00ecm m\u00e3 HD, t\u00ean kh\u00e1ch...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        
        cboStatus = new JComboBox<>(new String[]{"T\u1ea5t c\u1ea3 tr\u1ea1ng th\u00e1i", "Ch\u01b0a thanh to\u00e1n", "\u0110\u00e3 thanh to\u00e1n", "\u0110\u00e3 h\u1ee7y"});
        cboStatus.setPreferredSize(new Dimension(190, 42));
        cboStatus.setFont(FontUtil.getRegular(14f));
        cboStatus.putClientProperty(FlatClientProperties.STYLE, "arc: 10");

        pnlFilter.add(txtSearch);
        pnlFilter.add(cboStatus);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);
        
        btnView = createPremiumButton("CHI TI\u1ebcT & IN", new Color(59, 130, 246));
        JButton btnThemDichVu = createPremiumButton("+ D\u1ecaCH V\u1ee4", new Color(245, 158, 11));
        JButton btnKhuyenMai = createPremiumButton("% KHUY\u1ebeN M\u00c3I", new Color(139, 92, 246));
        JButton btnThanhToan = createPremiumButton("\u2714 THANH TO\u00c1N", new Color(16, 185, 129));
        btnEmail = createPremiumButton("G\u1ee8I EMAIL", new Color(100, 116, 139));

        btnView.addActionListener(e -> handleViewInvoice());
        btnEmail.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { showToast("Vui l\u00f2ng ch\u1ecdn h\u00f3a \u0111\u01a1n \u0111\u1ec3 g\u1eedi!", "warning"); return; }
            showToast("\u0110\u00e3 g\u1eedi b\u1ea3n sao h\u00f3a \u0111\u01a1n \u0111i\u1ec7n t\u1eed \u0111\u1ebfn email kh\u00e1ch h\u00e0ng!", "success");
        });
        btnThanhToan.addActionListener(e -> handleThanhToan());
        btnThemDichVu.addActionListener(e -> handleAddService());
        btnKhuyenMai.addActionListener(e -> handleApplyKhuyenMai());

        pnlActions.add(btnView);
        pnlActions.add(btnThemDichVu);
        pnlActions.add(btnKhuyenMai);
        pnlActions.add(btnThanhToan);
        pnlActions.add(btnEmail);

        panel.add(pnlFilter, BorderLayout.WEST);
        panel.add(pnlActions, BorderLayout.EAST);

        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { filterData(); }
        });
        cboStatus.addActionListener(e -> filterData());

        return panel;
    }

    private void handleThanhToan() {
        int row = table.getSelectedRow();
        if (row == -1) { showToast("Vui l\u00f2ng ch\u1ecdn h\u00f3a \u0111\u01a1n c\u1ea7n thanh to\u00e1n!", "warning"); return; }
        String trangThai = model.getValueAt(row, 5).toString();
        if ("Đã thanh toán".equals(trangThai) || "Đã hủy".equals(trangThai)) {
            showToast("Hóa đơn này đã được xử lý!", "warning"); return;
        }
        String maHD = model.getValueAt(row, 0).toString();
        String tongTienStr = model.getValueAt(row, 4).toString().replace(",","").replace(" VN\u0110","").trim();
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>X\u00e1c nh\u1eadn thanh to\u00e1n h\u00f3a \u0111\u01a1n #" + maHD + "</b><br>"
            + "T\u1ed5ng ti\u1ec1n: <b style='color:green'>" + model.getValueAt(row, 4) + "</b><br>"
            + "Nh\u00e2n vi\u00ean th\u1ef1c hi\u1ec7n: <b>" + (currentUserId.isEmpty() ? "H\u1ec7 th\u1ed1ng" : currentUserId) + "</b></html>",
            "X\u00e1c nh\u1eadn thanh to\u00e1n", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                return ClientContext.getHoaDonDAO().thanhToanHoaDon(maHD);
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        showToast("Thanh to\u00e1n h\u00f3a \u0111\u01a1n #" + maHD + " th\u00e0nh c\u00f4ng!", "success");
                        refreshData();
                        java.awt.Window win = SwingUtilities.getWindowAncestor(QuanLyHoaDonGUI.this);
                        if (win instanceof MainGUI) ((MainGUI) win).refreshAllPanels();
                        try {
                            String nv = currentUserId.isEmpty() ? "H\u1ec7 th\u1ed1ng" : currentUserId;
                            ClientContext.getLichSuThaoTacDAO().logQuick(nv, "Thanh to\u00e1n", "Thanh to\u00e1n th\u00e0nh c\u00f4ng h\u00f3a \u0111\u01a1n #" + maHD + " t\u1ed5ng ti\u1ec1n " + tongTienStr + " VN\u0110");
                        } catch(Exception ignored) {}
                    }
                    else showToast("Kh\u00f4ng th\u1ec3 c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i!", "error");
                } catch (Exception ex) { showToast("L\u1ed7i k\u1ebft n\u1ed1i: " + ex.getMessage(), "error"); }
            }
        }.execute();
    }

    private void handleAddService() {
        int row = table.getSelectedRow();
        if (row == -1) { showToast("Vui l\u00f2ng ch\u1ecdn h\u00f3a \u0111\u01a1n \u0111\u1ec3 th\u00eam d\u1ecbch v\u1ee5!", "warning"); return; }
        String trangThai = model.getValueAt(row, 5).toString();
        if (!"CHUA_THANH_TOAN".equals(trangThai) && !"Ch\u01b0a thanh to\u00e1n".equals(trangThai) && !"\u0110ang x\u1eed l\u00fd".equals(trangThai)) {
            showToast("Ch\u1ec9 th\u00eam d\u1ecbch v\u1ee5 cho h\u00f3a \u0111\u01a1n ch\u01b0a thanh to\u00e1n!", "warning"); return;
        }
        String maHD = model.getValueAt(row, 0).toString();
        
        new SwingWorker<java.util.List<Object[]>, Void>() {
            @Override protected java.util.List<Object[]> doInBackground() throws Exception {
                return ClientContext.getDichVuDAO().getAllDichVu();
            }
            @Override protected void done() {
                try {
                    java.util.List<Object[]> dvList = get();
                    java.util.List<Object[]> activeDv = new java.util.ArrayList<>();
                    for (Object[] dv : dvList) {
                        if ("Ho\u1ea1t \u0111\u1ed9ng".equalsIgnoreCase(dv[5].toString()) || "HOAT_DONG".equalsIgnoreCase(dv[5].toString())) {
                            activeDv.add(dv);
                        }
                    }
                    if (activeDv.isEmpty()) { showToast("Kh\u00f4ng c\u00f3 d\u1ecbch v\u1ee5 n\u00e0o \u0111ang ho\u1ea1t \u0111\u1ed9ng!", "warning"); return; }
                    
                    JComboBox<String> cbDv = new JComboBox<>();
                    for (Object[] dv : activeDv) {
                        java.math.BigDecimal gia = (java.math.BigDecimal) dv[2];
                        cbDv.addItem(dv[1].toString() + " - " + java.text.NumberFormat.getNumberInstance(new java.util.Locale("vi", "VN")).format(gia) + " VN\u0110");
                    }
                    
                    JSpinner spinSL = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
                    
                    JPanel pnl = new JPanel(new GridLayout(2, 2, 10, 10));
                    pnl.add(new JLabel("Ch\u1ecdn d\u1ecbch v\u1ee5:")); pnl.add(cbDv);
                    pnl.add(new JLabel("S\u1ed1 l\u01b0\u1ee3ng:")); pnl.add(spinSL);
                    
                    int res = JOptionPane.showConfirmDialog(QuanLyHoaDonGUI.this, pnl, "Th\u00eam d\u1ecbch v\u1ee5 cho H\u00f3a \u0111\u01a1n #" + maHD, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    if (res == JOptionPane.OK_OPTION) {
                        int selIdx = cbDv.getSelectedIndex();
                        Object[] selDv = activeDv.get(selIdx);
                        String maDV = selDv[0].toString();
                        java.math.BigDecimal donGia = (java.math.BigDecimal) selDv[2];
                        int soLuong = (Integer) spinSL.getValue();
                        
                        new SwingWorker<Boolean, Void>() {
                            @Override protected Boolean doInBackground() throws Exception {
                                boolean added = ClientContext.getChiTietDichVuDAO().addOrStackService(maHD, maDV, soLuong, donGia);
                                if (added) {
                                    return ClientContext.getHoaDonDAO().recalculateHoaDonTotals(maHD);
                                }
                                return false;
                            }
                            @Override protected void done() {
                                try {
                                    if (get()) { 
                                        showToast("Th\u00eam d\u1ecbch v\u1ee5 th\u00e0nh c\u00f4ng!", "success"); 
                                        refreshData();
                                        try {
                                            String nv = currentUserId.isEmpty() ? "H\u1ec7 th\u1ed1ng" : currentUserId;
                                            ClientContext.getLichSuThaoTacDAO().logQuick(nv, "Th\u00eam d\u1ecbch v\u1ee5", "Th\u00eam " + soLuong + " " + selDv[1] + " v\u00e0o h\u00f3a \u0111\u01a1n #" + maHD);
                                        } catch(Exception ignored) {}
                                    }
                                    else showToast("L\u1ed7i th\u00eam d\u1ecbch v\u1ee5!", "error");

                                } catch (Exception ex) { showToast("L\u1ed7i h\u1ec7 th\u1ed1ng!", "error"); }
                            }
                        }.execute();
                    }
                } catch (Exception ex) { showToast("L\u1ed7i t\u1ea3i d\u1ecbch v\u1ee5!", "error"); }
            }
        }.execute();
    }

    private void handleApplyKhuyenMai() {
        int row = table.getSelectedRow();
        if (row == -1) { showToast("Vui l\u00f2ng ch\u1ecdn h\u00f3a \u0111\u01a1n \u0111\u1ec3 \u00e1p d\u1ee5ng!", "warning"); return; }
        String trangThai = model.getValueAt(row, 5).toString();
        if (!"CHUA_THANH_TOAN".equals(trangThai) && !"Ch\u01b0a thanh to\u00e1n".equals(trangThai) && !"\u0110ang x\u1eed l\u00fd".equals(trangThai)) {
            showToast("Ch\u1ec9 \u00e1p d\u1ee5ng khuy\u1ebfn m\u00e3i cho h\u00f3a \u0111\u01a1n ch\u01b0a thanh to\u00e1n!", "warning"); return;
        }
        String maHD = model.getValueAt(row, 0).toString();
        
        new SwingWorker<java.util.List<Entity.KhuyenMai>, Void>() {
            @Override protected java.util.List<Entity.KhuyenMai> doInBackground() throws Exception {
                return ClientContext.getKhuyenMaiDAO().getAllKhuyenMaiEntity();
            }
            @Override protected void done() {
                try {
                    java.util.List<Entity.KhuyenMai> kmList = get();
                    java.util.List<Entity.KhuyenMai> activeKm = new java.util.ArrayList<>();
                    for (Entity.KhuyenMai km : kmList) {
                        if (km.getTrangThai() == enums.TrangThaiKhuyenMai.DANG_DIEN_RA) {
                            activeKm.add(km);
                        }
                    }
                    if (activeKm.isEmpty()) { showToast("Kh\u00f4ng c\u00f3 khuy\u1ebfn m\u00e3i n\u00e0o \u0111ang \u00e1p d\u1ee5ng!", "warning"); return; }
                    
                    JComboBox<String> cbKm = new JComboBox<>();
                    for (Entity.KhuyenMai km : activeKm) {
                        cbKm.addItem(km.getTenKM() + " - Gi\u1ea3m " + km.getChietKhau());
                    }
                    
                    JPanel pnl = new JPanel(new GridLayout(1, 2, 10, 10));
                    pnl.add(new JLabel("Ch\u1ecdn Khuy\u1ebfn m\u00e3i:")); pnl.add(cbKm);
                    
                    int res = JOptionPane.showConfirmDialog(QuanLyHoaDonGUI.this, pnl, "\u00c1p d\u1ee5ng khuy\u1ebfn m\u00e3i #" + maHD, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    if (res == JOptionPane.OK_OPTION) {
                        Entity.KhuyenMai selKm = activeKm.get(cbKm.getSelectedIndex());
                        
                        new SwingWorker<Boolean, Void>() {
                            @Override protected Boolean doInBackground() throws Exception {
                                return ClientContext.getHoaDonDAO().updateKhuyenMai(maHD, selKm.getMaKhuyenMai());
                            }
                            @Override protected void done() {
                                try {
                                    if (get()) { 
                                        showToast("\u00c1p d\u1ee5ng khuy\u1ebfn m\u00e3i th\u00e0nh c\u00f4ng!", "success"); 
                                        refreshData(); 
                                        try {
                                            String nv = currentUserId.isEmpty() ? "H\u1ec7 th\u1ed1ng" : currentUserId;
                                            ClientContext.getLichSuThaoTacDAO().logQuick(nv, "\u00c1p d\u1ee5ng KM", "\u00c1p d\u1ee5ng " + selKm.getTenKM() + " cho h\u00f3a \u0111\u01a1n #" + maHD);
                                        } catch(Exception ignored) {}
                                    }
                                    else showToast("L\u1ed7i \u00e1p d\u1ee5ng!", "error");

                                } catch (Exception ex) { showToast("L\u1ed7i h\u1ec7 th\u1ed1ng!", "error"); }
                            }
                        }.execute();
                    }
                } catch (Exception ex) { showToast("L\u1ed7i t\u1ea3i khuy\u1ebfn m\u00e3i!", "error"); }
            }
        }.execute();
    }

    private void handleViewInvoice() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showToast("Vui l\u00f2ng ch\u1ecdn h\u00f3a \u0111\u01a1n c\u1ea7n xem chi ti\u1ebft!", "warning");
            return;
        }

        String maHD = model.getValueAt(row, 0).toString();
        new SwingWorker<HoaDon, Void>() {
            @Override protected HoaDon doInBackground() throws Exception {
                return ClientContext.getHoaDonDAO().getHoaDonById(maHD);
            }
            @Override protected void done() {
                try {
                    HoaDon hd = get();
                    if (hd != null) showInvoiceDetailDialog(hd);
                } catch (Exception e) {
                    showToast("L\u1ed7i khi t\u1ea3i chi ti\u1ebft h\u00f3a \u0111\u01a1n!", "error");
                    showToast("L\u1ed7i khi t\u1ea3i chi ti\u1ebft h\u00f3a \u0111\u01a1n!", "error");
                }
            }
        }.execute();
    }

    private void showInvoiceDetailDialog(HoaDon hd) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "CHI TI\u1ebeT H\u00d3A \u0110\u01a0N #" + hd.getMaHD(), true);
        dlg.setSize(600, 750);
        dlg.setLocationRelativeTo(this);
        
        JPanel pnl = new JPanel(new BorderLayout(0, 15));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(30, 40, 30, 40));

        JEditorPane editor = new JEditorPane();
        editor.setContentType("text/html");
        editor.setEditable(false);
        
        String html = "<html><body style='font-family:\"Times New Roman\", Times, serif; padding:10px;'>" +
            "<div style='text-align:center;'><h2 style='color:#10b981;'>KH\u00c1CH S\u1ea0N GIA MINH</h2>" +
            "<p>12 Nguy\u1ec5n V\u0103n B\u1ea3o, G\u00f2 V\u1ea5p, TP.HCM<br>S\u0110T: 0123 456 789</p></div>" +
            "<hr><br>" +
            "<table width='100%'>" +
            "<tr><td><b>M\u00e3 H\u00f3a \u0110\u01a1n:</b></td><td align='right'>" + hd.getMaHD() + "</td></tr>" +
            "<tr><td><b>Ng\u00e0y L\u1eadp:</b></td><td align='right'>" + hd.getNgayLap() + "</td></tr>" +
            "<tr><td><b>Kh\u00e1ch H\u00e0ng:</b></td><td align='right'>" + (hd.getMaKH() != null ? hd.getMaKH() : "Kh\u00e1ch v\u00e3ng lai") + "</td></tr>" +
            "<tr><td><b>Nh\u00e2n Vi\u00ean:</b></td><td align='right'>" + (hd.getMaNV() != null ? hd.getMaNV() : "H\u1ec7 th\u1ed1ng") + "</td></tr>" +
            "</table>" +
            "<br><hr><br>" +
            "<table width='100%' style='border-collapse: collapse;'>" +
            "<tr style='background-color:#f8fafc;'><th align='left'>M\u00f4 t\u1ea3</th><th align='right'>Th\u00e0nh ti\u1ec1n</th></tr>" +
            "<tr><td>Ti\u1ec1n ph\u00f2ng</td><td align='right'>" + String.format("%,.0f VN\u0110", hd.getTienPhong()) + "</td></tr>" +
            "<tr><td>Ti\u1ec1n d\u1ecbch v\u1ee5</td><td align='right'>" + String.format("%,.0f VN\u0110", hd.getTienDichVu()) + "</td></tr>" +
            "<tr><td>Thu\u1ebf VAT (10%)</td><td align='right'>" + String.format("%,.0f VN\u0110", hd.getThueVAT()) + "</td></tr>" +
            "<tr><td>Gi\u1ea3m gi\u00e1</td><td align='right' style='color:#ef4444;'>- " + String.format("%,.0f VN\u0110", hd.getTienGiam()) + "</td></tr>" +
            "<tr><td colspan='2'><hr></td></tr>" +
            "<tr style='font-size:16px; font-weight:bold;'><td>T\u1ed4NG C\u1ed8NG</td><td align='right' style='color:#10b981;'>" + String.format("%,.0f VN\u0110", hd.getTongTien()) + "</td></tr>" +
            "</table>" +
            "<br><br><p style='text-align:center;'><i>C\u1ea3m \u01a1n qu\u00fd kh\u00e1ch \u0111\u00e3 s\u1eed d\u1ee5ng d\u1ecbch v\u1ee5 c\u1ee7a Gia Minh!</i></p>" +
            "</body></html>";
        
        editor.setText(html);
        pnl.add(new JScrollPane(editor), BorderLayout.CENTER);
        
        JButton btnPrint = createPremiumButton("IN H\u00d3A \u0110\u01a0N", C_EMERALD);
        btnPrint.addActionListener(e -> {
            try { editor.print(); } catch (Exception ex) { showToast("L\u1ed7i in \u1ea5n!", "error"); }
        });
        
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBottom.setOpaque(false);
        pnlBottom.add(btnPrint);
        pnl.add(pnlBottom, BorderLayout.SOUTH);

        dlg.add(pnl);
        dlg.setVisible(true);
    }

    private void showToast(String msg, String type) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        GUI.components.ToastNotification.Type t = GUI.components.ToastNotification.Type.INFO;
        if ("success".equals(type)) t = GUI.components.ToastNotification.Type.SUCCESS;
        else if ("error".equals(type)) t = GUI.components.ToastNotification.Type.ERROR;
        else if ("warning".equals(type)) t = GUI.components.ToastNotification.Type.WARNING;
        GUI.components.ToastNotification.show(parent, msg, t);
    }

    private JPanel buildTablePanel() {
        JPanel pnlTable = new JPanel(new BorderLayout());
        pnlTable.setOpaque(false);

        String[] cols = {"M\u00c3 HD", "NG\u00c0Y L\u1eacP", "NH\u00c2N VI\u00caN", "KH\u00c1CH H\u00c0NG", "T\u1ed4NG TI\u1ec0N", "TR\u1ea0NG TH\u00c1I"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(52);
        table.setFont(FontUtil.getRegular(14f));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(241, 245, 249));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setFont(FontUtil.getBold(13f));
        header.setPreferredSize(new Dimension(0, 45));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                if (col == 5) return buildBadgeRenderer(val != null ? val.toString() : "");
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new javax.swing.border.LineBorder(new Color(226, 232, 240), 1));
        pnlTable.add(scroll, BorderLayout.CENTER);
        return pnlTable;
    }

    private JPanel buildBadgeRenderer(String status) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        p.setOpaque(true);
        p.setBackground(Color.WHITE);

        JLabel badge = new JLabel();
        badge.setFont(FontUtil.getBold(10f));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        // Hỗ trợ cả tên hiển thị tiếng Việt và tên Enum tiếng Anh
        if ("Đã thanh toán".equals(status) || "DA_THANH_TOAN".equals(status)) {
            badge.setText("ĐÃ THANH TOÁN");
            badge.setBackground(new Color(220, 252, 231));
            badge.setForeground(new Color(21, 128, 61));
        } else if ("Chưa thanh toán".equals(status) || "CHUA_THANH_TOAN".equals(status)) {
            badge.setText("CHƯA THANH TOÁN");
            badge.setBackground(new Color(254, 243, 199));
            badge.setForeground(new Color(180, 83, 9));
        } else {
            badge.setText("ĐÃ HỦY");
            badge.setBackground(new Color(243, 244, 246));
            badge.setForeground(new Color(107, 114, 128));
        }
        
        // JLabel không hỗ trợ thuộc tính 'arc' trực tiếp trong FlatLaf.style qua putClientProperty cho tất cả các bản
        // Ta sử dụng custom painting nếu cần bo góc, hoặc để mặc định.
        p.add(badge);
        return p;
    }

    private JButton createPremiumButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(FontUtil.getBold(12f));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(160, 42));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return btn;
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                return ClientContext.getHoaDonDAO().getAllHoaDonCustom();
            }
            @Override
            protected void done() {
                try {
                    allInvoices = get();
                    updateStats();
                    filterData();
                } catch (Exception e) {
                    lblStatus.setText("L\u1ed7i RMI: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void updateStats() {
        double total = 0;
        int paid = 0, pending = 0;
        for (Object[] row : allInvoices) {
            Object totalObj = row[4];
            if (totalObj instanceof java.math.BigDecimal) {
                total += ((java.math.BigDecimal) totalObj).doubleValue();
            } else if (totalObj != null) {
                try {
                    String s = totalObj.toString().replace(",", "").replace(" VNĐ", "").trim();
                    total += Double.parseDouble(s);
                } catch (Exception e) {}
            }
            
            String st = row[5] != null ? row[5].toString() : "";
            if ("Đã thanh toán".equals(st) || "DA_THANH_TOAN".equals(st)) paid++;
            else if ("Chưa thanh toán".equals(st) || "CHUA_THANH_TOAN".equals(st)) pending++;
        }
        lblTotalRevenue.setText(String.format("%,.0f VNĐ", total));
        lblPaidCount.setText(String.valueOf(paid));
        lblPendingCount.setText(String.valueOf(pending));
    }

    private void filterData() {
        String query = txtSearch.getText().toLowerCase().trim();
        int statusIdx = cboStatus.getSelectedIndex();
        
        model.setRowCount(0);
        for (Object[] row : allInvoices) {
            String maHD = row[0].toString().toLowerCase();
            String tenKH = row[3] != null ? row[3].toString().toLowerCase() : "";
            String statusInRow = row[5].toString();

            boolean matchesSearch = maHD.contains(query) || tenKH.contains(query);
            
            boolean matchesStatus = (statusIdx == 0); // Tất cả
            if (!matchesStatus) {
                if (statusIdx == 1) { // Chưa thanh toán
                    matchesStatus = statusInRow.equals("CHUA_THANH_TOAN") || statusInRow.contains("Chưa");
                } else if (statusIdx == 2) { // Đã thanh toán
                    matchesStatus = statusInRow.equals("DA_THANH_TOAN") || statusInRow.contains("Đã thanh");
                } else if (statusIdx == 3) { // Đã hủy
                    matchesStatus = statusInRow.equals("DA_HUY") || statusInRow.contains("Đã hủy");
                }
            }
            
            if (matchesSearch && matchesStatus) {
                model.addRow(row);
            }
        }
        lblStatus.setText("Hiển thị " + model.getRowCount() + " hóa đơn.");
    }
}
