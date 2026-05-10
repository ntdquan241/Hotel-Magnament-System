package GUI;

import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import javax.swing.text.html.HTMLEditorKit;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;

import DAO.NhanVienDAO;
import Entity.NhanVien;
import enums.TrangThaiNhanVien;
import Util.ClientContext;
import GUI.main.MainGUI;

/**
 * QuanLyNhanVienGUI â€” Hệ thống quản lý nhân sữ tập trung (Jade Edition).
 * - Quản lý hồ sơ nhân viên, chức vụ, giới tính v\u00e0 thông tin liên lạc.
 * - Giám sát ca trực thời gian thực qua hệ thống Badge Badge thông minh.
 * - Tích hợp quản lý hợp đồng lao động đãiện tứ v\u00e0 in ấn trực tiếp.
 * - Phân quyền truy cập dữa trên vai trò (QTV, Quản lý, Lễ tân).
 */
public class QuanLyNhanVienGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    // --- Bảng màu Jade Edition ---
    private static final Color PRIMARY = new Color(0x059669); // Emerald 600
    private static final Color SUCCESS = new Color(0x10b981); // Emerald 500
    private static final Color WARNING = new Color(0xf59e0b); // Amber 500
    private static final Color DANGER  = new Color(0xef4444); // Red 500

    private static final Font FONT_HEADER = Util.FontUtil.getBold(14f);
    private static final Font FONT_BODY   = Util.FontUtil.getRegular(14f);
    private static final Font FONT_VALUE  = Util.FontUtil.getBold(28f);
    private static final Font FONT_LABEL  = Util.FontUtil.getRegular(13f);
    private static final Font FONT_ERROR  = Util.FontUtil.getRegular(11f);

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cboFilter;
    
    private JButton btnContract;
    private JButton btnPromote;
    private JButton btnStatus;
    private JButton btnEdit;
    private JButton btnAdd;
    
    private int currentPage = 1;
    private int rowsPerPage = 20;
    private int totalPages = 1;
    private JTextField txtPage;
    private JLabel lblTotalPages;
    private JButton btnFirst, btnPrev, btnNext, btnLast;
    private JLabel lblStatus;

    private List<Object[]> allDataCache = new ArrayList<>();
    private List<Object[]> filteredDataCache = new ArrayList<>();
    
    private JLabel lblTotalValue, lblActiveValue, lblLeaveValue;
    
    private String currentUserRole = "QTV";

    public void setCurrentUserRole(String role) { 
        this.currentUserRole = (role != null) ? role : "QTV";
        // Cập nhật lại visibility của các nút sau khi set role
        SwingUtilities.invokeLater(() -> {
            boolean canEdit = !"LT".equals(this.currentUserRole);
            if (btnContract != null) btnContract.setVisible(canEdit);
            if (btnPromote != null) btnPromote.setVisible(canEdit);
            if (btnStatus != null) btnStatus.setVisible(canEdit);
            if (btnEdit != null) btnEdit.setVisible(canEdit);
            if (btnAdd != null) btnAdd.setVisible(canEdit);
        });
    }

    public QuanLyNhanVienGUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        try {
            initUI();
            loadData();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    private void initUI() {
        JPanel pnlHeader = new JPanel(new GridLayout(1, 3, 30, 0)); 
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new Dimension(0, 90)); 
        
        lblTotalValue = new JLabel("0");
        lblActiveValue = new JLabel("0");
        lblLeaveValue = new JLabel("0");
        
        pnlHeader.add(createStatPanel("T\u1ed4NG NH\u00c2N VI\u00caN", lblTotalValue, new Color(59, 130, 246)));
        pnlHeader.add(createStatPanel("\u0110ANG L\u00c0M VI\u1ec6C", lblActiveValue, new Color(34, 197, 94)));
        pnlHeader.add(createStatPanel("\u0110\u00c3 NGH\u1ec8 VI\u1ec6C", lblLeaveValue, UIManager.getColor("Label.disabledForeground")));
        
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlMain = new JPanel(new BorderLayout(0, 15));
        pnlMain.setOpaque(false);

        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlSearch.setOpaque(false);
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(280, 40));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "\u00f0\u0178\u201d\u008d  Nh\u1eadp t\u00ean, m\u00e3 ho\u1eb7c S\u0110T \u0111\u1ec3 t\u00ecm...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        
        cboFilter = new JComboBox<>(new String[]{"T\u1ea5t c\u1ea3 tr\u1ea1ng th\u00e1i", "\u0110ang l\u00e0m vi\u1ec7c", "\u0110\u00e3 ngh\u1ec9"});
        cboFilter.setPreferredSize(new Dimension(160, 40));
        
        pnlSearch.add(txtSearch);
        pnlSearch.add(cboFilter);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlActions.setOpaque(false);

        btnContract = createStyledButton("H\u1ee3p \u0110\u1ed3ng", PRIMARY);
        btnPromote = createStyledButton("\u0110\u1ed5i Ch\u1ee9c V\u1ee5", new Color(124, 58, 237));
        btnStatus = createStyledButton("\u0110\u1ed5i Tr\u1ea1ng Th\u00e1i", WARNING);
        btnStatus.setPreferredSize(new Dimension(150, 38)); 
        btnEdit = createStyledButton("S\u1eeda", UIManager.getColor("Component.borderColor"));
        btnEdit.setForeground(UIManager.getColor("Button.foreground"));
        btnAdd = createStyledButton("Th\u00eam M\u1edbi", SUCCESS);

        if ("LT".equals(currentUserRole)) {
            btnContract.setVisible(false); btnPromote.setVisible(false);
            btnStatus.setVisible(false); btnEdit.setVisible(false); btnAdd.setVisible(false);
        }

        pnlActions.add(btnContract);
        pnlActions.add(btnPromote);
        pnlActions.add(btnStatus);
        pnlActions.add(btnEdit);
        pnlActions.add(btnAdd);

        pnlToolbar.add(pnlSearch, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        String[] headers = {"M\u00e3 NV", "H\u1ecd T\u00ean", "Ch\u1ee9c V\u1ee5", "Gi\u1edbi T\u00ednh", "S\u0110T", "Email", "Tr\u1ea1ng Th\u00e1i", "Ca Tr\u1eefc"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 7 ? Integer.class : String.class; }
        };
        
        table = new JTable(model);
        styleTable(table);
        
        table.getColumnModel().getColumn(7).setCellRenderer(new ShiftBadgeRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusTextRenderer());
        
        int[] widths = {90, 180, 100, 70, 100, 180, 120, 110};
        for(int i=0; i<widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(UIManager.getColor("Component.borderColor"), 1, true));
        
        JPanel pnlPagination = new JPanel(new BorderLayout());
        pnlPagination.setOpaque(false);
        
        JPanel centerPage = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        centerPage.setOpaque(false);
        
        btnFirst = createNavButton("<<");
        btnPrev = createNavButton("<");
        btnNext = createNavButton(">");
        btnLast = createNavButton(">>");
        
        txtPage = new JTextField("1");
        txtPage.setPreferredSize(new Dimension(40, 30));
        txtPage.setHorizontalAlignment(JTextField.CENTER);
        
        lblTotalPages = new JLabel("/ 1");
        lblTotalPages.setFont(Util.FontUtil.getBold(14f));
        
        lblStatus = new JLabel("\u0110ang t\u1ea3i...");
        lblStatus.setFont(Util.FontUtil.getRegular(12f));
        
        centerPage.add(btnFirst);
        centerPage.add(btnPrev);
        centerPage.add(Box.createHorizontalStrut(5));
        centerPage.add(new JLabel("Trang:"));
        centerPage.add(txtPage);
        centerPage.add(lblTotalPages);
        centerPage.add(Box.createHorizontalStrut(5));
        centerPage.add(btnNext);
        centerPage.add(btnLast);
        
        pnlPagination.add(lblStatus, BorderLayout.WEST);
        pnlPagination.add(centerPage, BorderLayout.CENTER);

        pnlMain.add(pnlToolbar, BorderLayout.NORTH);
        pnlMain.add(scroll, BorderLayout.CENTER);
        pnlMain.add(pnlPagination, BorderLayout.SOUTH);
        
        add(pnlMain, BorderLayout.CENTER);

        setupEvents();
    }

    private void setupEvents() {
        btnFirst.addActionListener(e -> changePage(1));
        btnLast.addActionListener(e -> changePage(totalPages));
        btnPrev.addActionListener(e -> changePage(currentPage - 1));
        btnNext.addActionListener(e -> changePage(currentPage + 1));
        
        txtPage.addActionListener(e -> {
            try {
                int page = Integer.parseInt(txtPage.getText().trim());
                changePage(page);
            } catch (NumberFormatException ex) {
                txtPage.setText(String.valueOf(currentPage));
            }
        });

        KeyAdapter searchKey = new KeyAdapter() { 
            public void keyReleased(KeyEvent e) { applyFilter(); } 
        };
        txtSearch.addKeyListener(searchKey);
        cboFilter.addActionListener(e -> applyFilter());

        btnContract.addActionListener(e -> handleViewContract());
        btnPromote.addActionListener(e -> handlePromote());
        btnStatus.addActionListener(e -> handleStatusChange());
        
        btnEdit.addActionListener(e -> handleEdit());
        btnAdd.addActionListener(e -> showEditDialog(null));
    }

    private void loadData() {
        lblStatus.setText("\u0110ang t\u1ea3i d\u1eef li\u1ec7u...");
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> list = new ArrayList<>();
                List<Object[]> results = ClientContext.getNhanVienDAO().getAllNhanVienWithShift();
                
                for(Object[] row : results) {
                    try {
                        String maNV = row[0] != null ? row[0].toString() : "";
                        String hoTen = row[1] != null ? row[1].toString() : "";
                        String maLoai = row[2] != null ? row[2].toString() : "";
                        String gioiTinhRaw = row[3] != null ? row[3].toString() : "";
                        String sdt = row[4] != null ? row[4].toString() : "";
                        String email = row[5] != null ? row[5].toString() : "";
                        String sttCode = row[6] != null ? row[6].toString() : "";
                        int caLam = row[7] != null ? ((Number) row[7]).intValue() : 0;

                        boolean isAct = "DANG_LAM_VIEC".equalsIgnoreCase(sttCode);
                        String role = "LT".equals(maLoai) ? "L\u1ec5 t\u00e2n" : ("QL".equals(maLoai) ? "Qu\u1ea3n l\u00fd" : "Qu\u1ea3n tr\u1ecb vi\u00ean");
                        String sex = ("F".equalsIgnoreCase(gioiTinhRaw) || "N\u1eed".equalsIgnoreCase(gioiTinhRaw)) ? "N\u1eed" : "Nam";
                        
                        list.add(new Object[]{ maNV, hoTen, role, sex, sdt, email, isAct ? "\u0110ang l\u00e0m vi\u1ec7c" : "\u0110\u00e3 ngh\u1ec9", caLam });
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
                return list;
            }
            @Override protected void done() {
                try {
                    allDataCache = get();
                    filteredDataCache = new ArrayList<>(allDataCache);
                    updateStats();
                    calculatePagination();
                    changePage(1);
                } catch(Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().toLowerCase().trim();
        String statusFilter = (String) cboFilter.getSelectedItem();
        
        filteredDataCache = allDataCache.stream().filter(row -> {
            boolean matchKey = true;
            boolean matchStatus = true;
            
            if (!keyword.isEmpty()) {
                String ma = row[0].toString().toLowerCase();
                String ten = row[1].toString().toLowerCase();
                String sdt = row[4].toString().toLowerCase();
                matchKey = ma.contains(keyword) || ten.contains(keyword) || sdt.contains(keyword);
            }
            
            if (!"T\u1ea5t c\u1ea3 tr\u1ea1ng th\u00e1i".equals(statusFilter)) {
                String stt = row[6].toString();
                matchStatus = stt.equalsIgnoreCase(statusFilter);
            }
            
            return matchKey && matchStatus;
        }).collect(Collectors.toList());
        
        calculatePagination();
        changePage(1);
    }

    private void calculatePagination() {
        totalPages = (int) Math.ceil((double) filteredDataCache.size() / rowsPerPage);
        if (totalPages == 0) totalPages = 1;
        lblTotalPages.setText("/ " + totalPages);
        lblStatus.setText("T\u00ecm th\u1ea5y " + filteredDataCache.size() + " nh\u00e2n vi\u00ean.");
    }

    private void changePage(int page) {
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        
        currentPage = page;
        txtPage.setText(String.valueOf(currentPage));
        
        btnFirst.setEnabled(currentPage > 1);
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);
        btnLast.setEnabled(currentPage < totalPages);
        
        renderTable();
    }

    private void renderTable() {
        model.setRowCount(0);
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, filteredDataCache.size());
        
        for (int i = start; i < end; i++) {
            model.addRow(filteredDataCache.get(i));
        }
    }

    private void updateStats() {
        int total = allDataCache.size();
        long active = allDataCache.stream().filter(r -> "\u0110ang l\u00e0m vi\u1ec7c".equals(r[6])).count();
        long leave = total - active;
        
        lblTotalValue.setText(String.valueOf(total));
        lblActiveValue.setText(String.valueOf(active));
        lblLeaveValue.setText(String.valueOf(leave));
    }

    private JPanel createStatPanel(String title, JLabel valueLabel, Color color) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(UIManager.getColor("Table.background"));
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIManager.getColor("Component.borderColor"), 1, true),
            new EmptyBorder(15, 25, 15, 25) 
        ));

        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(5, 0));
        indicator.setBackground(color);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_LABEL);
        lblTitle.setForeground(UIManager.getColor("Label.disabledForeground"));
        
        valueLabel.setFont(FONT_VALUE);
        valueLabel.setForeground(UIManager.getColor("Label.foreground"));
        
        textPanel.add(lblTitle);
        textPanel.add(valueLabel);
        
        panel.add(indicator, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private void handleViewContract() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "B\u1ea1n ch\u01b0a ch\u1ecdn nh\u00e2n vi\u00ean n\u00e0o.\nVui l\u00f2ng ch\u1ecdn m\u1ed9t d\u00f2ng trong danh s\u00e1ch \u0111\u1ec3 xem h\u1ee3p \u0111\u1ed3ng.", "Ch\u01b0a ch\u1ecdn nh\u00e2n vi\u00ean", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maNV = (String) table.getValueAt(row, 0);

        new SwingWorker<String[], Void>() {
            @Override protected String[] doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().getContractData(maNV);
            }

            @Override protected void done() {
                try {
                    String[] data = get();
                    if (data != null) showContractDialog(data);
                    else JOptionPane.showMessageDialog(null, "Kh\u00f4ng t\u00ecm th\u1ea5y th\u00f4ng tin h\u1ee3p \u0111\u1ed3ng cho nh\u00e2n vi\u00ean n\u00e0y.\nVui l\u00f2ng ki\u1ec3m tra l\u1ea1i h\u1ed3 s\u01a1.", "Kh\u00f4ng c\u00f3 d\u1eef li\u1ec7u", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void showContractDialog(String[] data) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "H\u1ee3p \u0110\u1ed3ng Lao \u0110\u1ed9ng", true);
        dialog.setSize(800, 700);
        dialog.setLocationRelativeTo(null);

        JEditorPane editor = new JEditorPane();
        editor.setContentType("text/html");
        editor.setEditable(false);
        editor.setEditorKit(new HTMLEditorKit());
        
        String html = "<html><body style='font-family:\"Times New Roman\", Times, serif; padding:30px; line-height:1.6;'>" +
            "<div style='text-align:center;'><b>C\u1ed8NG H\u00d2A X\u00c3 H\u1ed8I CH\u1ee6 NGH\u0128A VI\u1ec6T NAM</b><br>\u0110\u1ed9c l\u1eadp - T\u1eef do - H\u1ea1nh ph\u00fac<br>---------o0o---------</div>" +
            "<h2 style='text-align:center; color:#b91c1c;'>H\u1ee2P \u0110\u1ed2NG LAO \u0110\u1ed8NG</h2>" +
            "<p style='text-align:center;'>S\u1ed1: " + data[11] + "/H\u0110L\u0110-GiaMinh</p>" +
            
            "<b>B\u00caN A: KH\u00c1CH S\u1ea0N GIA MINH (Ng\u01b0\u1eddi s\u1eed d\u1ee5ng lao \u0111\u1ed9ng)</b><br>" +
            "\u0110\u1ea1i di\u1ec7n: \u00d4ng Nguy\u1ec5n Quang Admin - Ch\u1ee9c v\u1ee5: Gi\u00e1m \u0111\u1ed1c<br>" +
            "\u0110\u1ecba ch\u1ec9: 12 Nguy\u1ec5n V\u0103n B\u1ea3o, G\u00f2 V\u1ea5p, TP. H\u1ed3 Ch\u00ed Minh<br><br>" +
            
            "<b>B\u00caN B: NG\u01af\ufffd\u0153I LAO \u0110\u1ed8NG</b><br>" +
            "\u00d4ng/B\u00e0: <b>" + data[0].toUpperCase() + "</b><br>" +
            "Ng\u00e0y sinh: " + data[1] + " - Gi\u1edbi t\u00ednh: " + data[2] + "<br>" +
            "S\u1ed1 CMND/CCCD: " + data[3] + "<br>" +
            "\u0110\u1ecba ch\u1ec9 th\u01b0\u1eddng tr\u00fa: " + data[5] + "<br>" +
            "\u0110i\u1ec7n tho\u1ea1i: " + data[4] + "<br><br>" +
 
            "<div style='background-color:#f1f5f9; padding:10px;'><b>\u0110I\u1ec0U KHO\u1ea2N TH\u1eceA THU\u1eacN:</b></div>" +
            "1. Lo\u1ea1i h\u1ee3p \u0111\u1ed3ng: " + (data[6] != null ? data[6] : "C\u00f3 th\u1eddi h\u1ea1n") + "<br>" +
            "2. Th\u1eddi h\u1ea1n: T\u1eeb ng\u00e0y " + data[7] + " \u0111\u1ebfn " + (data[8] != null ? data[8] : "kh\u00f4ng x\u00e1c \u0111\u1ecbnh") + "<br>" +
            "3. Ch\u1ee9c v\u1ee5 chuy\u00ean m\u00f4n: <b>" + data[10] + "</b><br>" +
            "4. M\u1ee9c l\u01b0\u01a1ng ch\u00ednh: <b>" + data[9] + " VN\u0110/th\u00e1ng</b><br>" +
            "5. H\u00ecnh th\u1ee9c tr\u1ea3 l\u01b0\u01a1ng: Chuy\u1ec3n kho\u1ea3n qua ng\u00e2n h\u00e0ng v\u00e0o ng\u00e0y 05 h\u00e0ng th\u00e1ng.<br><br>" +
 
            "<table width='100%'><tr>" +
            "<td align='center'><b>\u0110\u1ea0I DI\u1ec6N B\u00caN A</b><br><br><br>(\u0110\u00e3 k\u00fd)</td>" +
            "<td align='center'><b>NG\u01af\ufffd\u0153I LAO \u0110\u1ed8NG</b><br><br><br><i>" + data[0] + "</i></td>" +
            "</tr></table>" +
            "</body></html>";

        editor.setText(html);
        
        JPanel pnlTools = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnPrint = new JButton("In H\u1ee3p \u0110\u1ed3ng");
        btnPrint.addActionListener(e -> {
            try { editor.print(); } catch (PrinterException ex) { ex.printStackTrace(); }
        });
        pnlTools.add(btnPrint);

        dialog.add(pnlTools, BorderLayout.NORTH);
        dialog.add(new JScrollPane(editor), BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void handlePromote() {
        int row = table.getSelectedRow();
        if(row == -1) { showToast("Vui l\u00f2ng ch\u1ecdn nh\u00e2n vi\u00ean c\u1ea7n thay \u0111\u1ed5i ch\u1ee9c v\u1ee5!", "warning"); return; }
        String currentMaNV = (String)table.getValueAt(row, 0);
        String name = (String)table.getValueAt(row, 1);
        String chucVu = (String)table.getValueAt(row, 2);
        String gioiTinh = (String)table.getValueAt(row, 3);
        
        if("Qu\u1ea3n tr\u1ecb vi\u00ean".equals(chucVu)) { showToast("T\u00e0i kho\u1ea3n Qu\u1ea3n tr\u1ecb vi\u00ean c\u00f3 quy\u1ec1n h\u1ea1n cao nh\u1ea5t, kh\u00f4ng th\u1ec3 thay \u0111\u1ed5i ch\u1ee9c v\u1ee5.", "error"); return; }
        
        String newRoleCode = "Qu\u1ea3n l\u00fd".equals(chucVu) ? "LT" : "QL";
        String newRoleName = "Qu\u1ea3n l\u00fd".equals(chucVu) ? "L\u1ec5 t\u00e2n" : "Qu\u1ea3n l\u00fd";
        
        String msg = "B\u1ea1n c\u00f3 ch\u1eafc ch\u1eafn mu\u1ed1n thay \u0111\u1ed5i ch\u1ee9c v\u1ee5 c\u1ee7a nh\u00e2n vi\u00ean " + name + " th\u00e0nh " + newRoleName + "?\n\n" +
                     "L\u01b0u \u00fd: H\u1ec7 th\u1ed1ng s\u1ebd t\u1ef1 \u0111\u1ed9ng c\u1eadp nh\u1eadt l\u1ea1i M\u00e3 nh\u00e2n vi\u00ean m\u1edbi \u0111\u1ec3 ph\u00f9 h\u1ee3p v\u1edbi ch\u1ee9c v\u1ee5 n\u00e0y.";
                     
        if(JOptionPane.showConfirmDialog(this, msg, "X\u00e1c nh\u1eadn th\u0103ng/gi\u00e1ng ch\u1ee9c", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return ClientContext.getNhanVienDAO().promoteAndChangeID(currentMaNV, newRoleCode, "N\u1eed".equals(gioiTinh) ? "N\u1eed" : "Nam");
                }
                @Override protected void done() { 
                    try {
                        if(get()) {
                            loadData(); 
                            showToast("C\u1eadp nh\u1eadt ch\u1ee9c v\u1ee5 v\u00e0 c\u1ea5p m\u00e3 nh\u00e2n vi\u00ean m\u1edbi th\u00e0nh c\u00f4ng!", "success");
                        } else {
                            showToast("G\u1eb7p s\u1eef c\u1ed1 khi c\u1eadp nh\u1eadt. Vui l\u00f2ng th\u1ee9 l\u1ea1i sau.", "error");
                        }
                    } catch(Exception e) { e.printStackTrace(); }
                }
            }.execute();
        }
    }
    
    private void handleStatusChange() {
        int row = table.getSelectedRow();
        if(row == -1) { showToast("Vui l\u00f2ng ch\u1ecdn nh\u00e2n vi\u00ean c\u1ea7n c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i!", "warning"); return; }
        String maNV = (String)table.getValueAt(row, 0);
        String stt = (String)table.getValueAt(row, 6);
        String newStt = "\u0110ang l\u00e0m vi\u1ec7c".equals(stt) ? "DA_NGHI" : "DANG_LAM_VIEC";
        String alertMsg = "\u0110ang l\u00e0m vi\u1ec7c".equals(stt) 
            ? "B\u1ea1n c\u00f3 ch\u1eafc ch\u1eafn mu\u1ed1n c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i nh\u00e2n vi\u00ean n\u00e0y th\u00e0nh \u0110\u00c3 NGH\u1ec8 VI\u1ec6C?" 
            : "B\u1ea1n c\u00f3 mu\u1ed1n k\u00edch ho\u1ea1t l\u1ea1i tr\u1ea1ng th\u00e1i \u0110ANG L\u00c0M VI\u1ec6C cho nh\u00e2n vi\u00ean n\u00e0y?";

        if(JOptionPane.showConfirmDialog(this, alertMsg, "X\u00e1c nh\u1eadn \u0111\u1ed5i tr\u1ea1ng th\u00e1i", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    ClientContext.getNhanVienDAO().updateStatusInDAO(maNV, newStt);
                    return null;
                }
                @Override protected void done() { loadData(); showToast("C\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i th\u00e0nh c\u00f4ng!", "success"); }
            }.execute();
        }
    }

    private void handleEdit() {
        int row = table.getSelectedRow();
        if(row == -1) {
            showToast("Vui l\u00f2ng ch\u1ecdn nh\u00e2n vi\u00ean c\u1ea7n s\u1eeda th\u00f4ng tin!", "warning");
            return;
        }
        
        String maNV = (String)table.getValueAt(row, 0);
        new SwingWorker<NhanVien, Void>() {
            @Override protected NhanVien doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().getByMaNV(maNV);
            }
            @Override protected void done() {
                try {
                    NhanVien nv = get();
                    if(nv != null) showEditDialog(nv);
                } catch(Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }
    
    private void showEditDialog(NhanVien nv) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), nv == null ? "Th\u00eam Nh\u00e2n Vi\u00ean M\u1edbi" : "C\u1eadp Nh\u1eadt Th\u00f4ng Tin", true);
        dialog.setSize(560, nv == null ? 820 : 700); 
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(new EmptyBorder(15, 30, 15, 30));
        pnlForm.setBackground(UIManager.getColor("Panel.background"));
        
        JTextField txtHoTen = new JTextField(nv == null ? "" : nv.getHoTen());
        JTextField txtCCCD = new JTextField(nv == null ? "" : nv.getSoCCCD());
        JTextField txtSDT = new JTextField(nv == null ? "" : nv.getSoDienThoai());
        JTextField txtEmail = new JTextField(nv == null ? "" : nv.getEmail());
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dobStr = (nv != null && nv.getNgaySinh() != null) ? nv.getNgaySinh().format(dtf) : "";
        JTextField txtNgaySinh = new JTextField(dobStr);
        txtNgaySinh.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "dd/MM/yyyy");
        
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "N\u1eed"});
        if(nv != null) cboGioiTinh.setSelectedItem(nv.getGioiTinh());
        
        JComboBox<String> cboChucVu = new JComboBox<>(new String[]{"L\u1ec5 t\u00e2n", "Qu\u1ea3n l\u00fd"});
        if(nv != null) {
            if("QL".equals(nv.getMaLoaiNhanVien())) cboChucVu.setSelectedItem("Qu\u1ea3n l\u00fd");
            else cboChucVu.setSelectedItem("L\u1ec5 t\u00e2n");
        }
        
        JPasswordField txtMatKhau = new JPasswordField();
        if(nv != null) {
            txtMatKhau.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "\u0110\u1ec3 tr\u1ed1ng n\u1ebfu kh\u00f4ng \u0111\u1ed5i pass");
        } else {
            txtMatKhau.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "M\u1eb7c \u0111\u1ecbnh: 123456");
        }

        // --- \u0110\u1ecba ch\u1ec9 (ch\u1ec9 hi\u1ec7n khi th\u00eam m\u1edbi) ---
        JTextField txtSoNha = new JTextField(); txtSoNha.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "S\u1ed1 nh\u00e0");
        JTextField txtDuong  = new JTextField(); txtDuong.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "\u0110\u01b0\u1eddng");
        JTextField txtQuan   = new JTextField(); txtQuan.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Qu\u1eadn/Huy\u1ec7n");
        JTextField txtTinh   = new JTextField("TP. H\u1ed3 Ch\u00ed Minh");

        JLabel lblErrHoTen = new JLabel(" "); 
        JLabel lblErrCCCD = new JLabel(" ");
        JLabel lblErrSDT = new JLabel(" ");
        JLabel lblErrEmail = new JLabel(" ");
        JLabel lblErrNgaySinh = new JLabel(" ");
        
        int row = 0;
        addFormRow(pnlForm, row++, "H\u1ecd v\u00e0 t\u00ean:", txtHoTen, lblErrHoTen);
        addFormRow(pnlForm, row++, "CCCD/CMND:", txtCCCD, lblErrCCCD);
        addFormRow(pnlForm, row++, "S\u1ed1 \u0111i\u1ec7n tho\u1ea1i:", txtSDT, lblErrSDT);
        addFormRow(pnlForm, row++, "Email:", txtEmail, lblErrEmail);
        addFormRow(pnlForm, row++, "Ng\u00e0y sinh:", txtNgaySinh, lblErrNgaySinh);
        
        addFormRow(pnlForm, row++, "Gi\u1edbi t\u00ednh:", cboGioiTinh, null);
        addFormRow(pnlForm, row++, "Ch\u1ee9c v\u1ee5:", cboChucVu, null);
        addFormRow(pnlForm, row++, "M\u1eadt kh\u1ea9u:", txtMatKhau, null);
        if (nv == null) {
            addFormRow(pnlForm, row++, "\u0110\u1ecba ch\u1ec9 \u2014 S\u1ed1 nh\u00e0:", txtSoNha, null);
            addFormRow(pnlForm, row++, "\u0110\u01b0\u1eddng:", txtDuong, null);
            addFormRow(pnlForm, row++, "Qu\u1eadn/Huy\u1ec7n:", txtQuan, null);
            addFormRow(pnlForm, row++, "T\u1ec9nh/Th\u00e0nh:", txtTinh, null);
        }
        
        GridBagConstraints gbcFiller = new GridBagConstraints();
        gbcFiller.gridx = 0; gbcFiller.gridy = row;
        gbcFiller.weighty = 1.0;
        gbcFiller.fill = GridBagConstraints.VERTICAL;
        pnlForm.add(Box.createVerticalGlue(), gbcFiller);

        JButton btnSave = new JButton("L\u01b0u Th\u00f4ng Tin");
        btnSave.setBackground(SUCCESS);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(Util.FontUtil.getBold(14f));
        btnSave.setPreferredSize(new Dimension(200, 45)); 
        btnSave.putClientProperty(FlatClientProperties.STYLE, "arc: 10"); 
        
        btnSave.addActionListener(e -> {
            try {
                lblErrHoTen.setText(" "); lblErrCCCD.setText(" "); lblErrSDT.setText(" ");
                lblErrEmail.setText(" "); lblErrNgaySinh.setText(" ");
                boolean isValid = true;

                if (txtHoTen.getText().trim().isEmpty()) { lblErrHoTen.setText("H\u1ecd t\u00ean kh\u00f4ng \u0111\u01b0\u1ee3c \u0111\u1ec3 tr\u1ed1ng!"); isValid = false; }
                if (txtCCCD.getText().trim().isEmpty()) { lblErrCCCD.setText("CCCD kh\u00f4ng \u0111\u01b0\u1ee3c \u0111\u1ec3 tr\u1ed1ng!"); isValid = false; } 
                else if (!txtCCCD.getText().trim().matches("\\d{9}|\\d{12}")) { lblErrCCCD.setText("CCCD ph\u1ea3i l\u00e0 9 ho\u1eb7c 12 ch\u1eed s\u1ed1!"); isValid = false; }
                if (txtSDT.getText().trim().isEmpty()) { lblErrSDT.setText("S\u1ed1 \u0111i\u1ec7n tho\u1ea1i kh\u00f4ng \u0111\u01b0\u1ee3c \u0111\u1ec3 tr\u1ed1ng!"); isValid = false; } 
                else if (!txtSDT.getText().trim().matches("0\\d{9}")) { lblErrSDT.setText("S\u0110T ph\u1ea3i b\u1eaft \u0111\u1ea7u b\u1eb1ng 0 v\u00e0 c\u00f3 10 s\u1ed1!"); isValid = false; }
                String emailInput = txtEmail.getText().trim();
                if (emailInput.isEmpty()) { lblErrEmail.setText("Email kh\u00f4ng \u0111\u01b0\u1ee3c \u0111\u1ec3 tr\u1ed1ng!"); isValid = false; } 
                else if (!emailInput.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) { lblErrEmail.setText("Email sai \u0111\u1ecbnh d\u1ea1ng!"); isValid = false; }

                LocalDate ngaySinhDate = null;
                try {
                    ngaySinhDate = LocalDate.parse(txtNgaySinh.getText().trim(), dtf);
                    if (ngaySinhDate.isAfter(LocalDate.now().minusYears(18))) { lblErrNgaySinh.setText("Ph\u1ea3i \u0111\u00e3\u1ee7 18 tu\u1ed5i!"); isValid = false; }
                } catch (DateTimeParseException ex) { lblErrNgaySinh.setText("Sai \u0111\u1ecbnh d\u1ea1ng dd/MM/yyyy!"); isValid = false; }

                if (!isValid) return;

                NhanVien temp = (nv == null) ? new NhanVien() : nv;
                temp.setHoTen(txtHoTen.getText().trim());
                temp.setSoCCCD(txtCCCD.getText().trim());
                temp.setSoDienThoai(txtSDT.getText().trim());
                temp.setEmail(txtEmail.getText().trim());
                temp.setGioiTinh((String)cboGioiTinh.getSelectedItem());
                temp.setNgaySinh(ngaySinhDate);
                
                String roleName = (String)cboChucVu.getSelectedItem();
                temp.setMaLoaiNhanVien("Qu\u1ea3n l\u00fd".equals(roleName) ? "QL" : "LT");
                
                String rawPass = new String(txtMatKhau.getPassword());
                if(nv == null) {
                    temp.setMatKhau(rawPass.isEmpty() ? "123456" : rawPass);
                    temp.setTrangThai(TrangThaiNhanVien.DANG_LAM_VIEC);
                    // --- T\u1ea1o \u0111\u1ecba ch\u1ec9 m\u1edbi thay v\u00ec hardcode "DC001" ---
                    String soNhaVal = txtSoNha.getText().trim().isEmpty() ? "1" : txtSoNha.getText().trim();
                    String duongVal = txtDuong.getText().trim().isEmpty() ? "Ch\u01b0a x\u00e1c \u0111\u1ecbnh" : txtDuong.getText().trim();
                    String quanVal  = txtQuan.getText().trim().isEmpty()  ? "Qu\u1eadn 1" : txtQuan.getText().trim();
                    String tinhVal  = txtTinh.getText().trim().isEmpty()  ? "TP. H\u1ed3 Ch\u00ed Minh" : txtTinh.getText().trim();
                    try {
                        String newMaDiaChi = ClientContext.getDiaChiDAO().createAndGetId(soNhaVal, duongVal, quanVal, tinhVal);
                        temp.setMaDiaChi(newMaDiaChi != null ? newMaDiaChi : "DC0001");
                    } catch (Exception diaChiEx) {
                        temp.setMaDiaChi("DC0001");
                    }
                } else {
                    if(!rawPass.isEmpty()) { temp.setMatKhau(rawPass); }
                }
                
                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception {
                        NhanVienDAO dao = ClientContext.getNhanVienDAO();
                        if(nv == null) return dao.add(temp); else return dao.update(temp);
                    }
                    @Override protected void done() {
                        try {
                            if(get()) {
                                showToast(nv == null ? "Th\u00eam m\u1edbi th\u00e0nh c\u00f4ng!" : "C\u1eadp nh\u1eadt th\u00e0nh c\u00f4ng!", "success");
                                dialog.dispose();
                                loadData();
                            } else {
                                showToast("Thao t\u00e1c th\u1ea5t b\u1ea1i.", "error");
                            }
                        } catch(Exception ex) { ex.printStackTrace(); }
                    }
                }.execute();
                
            } catch(Exception ex) { ex.printStackTrace(); }
        });
        
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBottom.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(UIManager.getColor("Component.borderColor"), 1, false), 
            new EmptyBorder(10, 0, 10, 0)
        ));
        pnlBottom.setBackground(UIManager.getColor("Panel.background"));
        pnlBottom.add(btnSave);
        
        JScrollPane scrollPane = new JScrollPane(pnlForm);
        scrollPane.setBorder(null);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(pnlBottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void addFormRow(JPanel panel, int row, String labelText, JComponent component, JLabel errorLabel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; 
        gbc.gridy = row * 3;
        gbc.weightx = 1.0;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Util.FontUtil.getBold(13f));
        panel.add(lbl, gbc);
        
        gbc.gridy = row * 3 + 1;
        component.setPreferredSize(new Dimension(0, 35));
        component.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        panel.add(component, gbc);
        
        if (errorLabel != null) {
            gbc.gridy = row * 3 + 2;
            gbc.insets = new Insets(0, 5, 10, 5);
            errorLabel.setForeground(Color.RED);
            errorLabel.setFont(FONT_ERROR);
            panel.add(errorLabel, gbc);
        } else {
            gbc.gridy = row * 3 + 2;
            gbc.insets = new Insets(0, 5, 10, 5);
            panel.add(Box.createVerticalStrut(5), gbc);
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(Util.FontUtil.getBold(13f));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 38));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return b;
    }
    
    private JButton createNavButton(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(45, 30));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showToast(String msg, String type) {
        GUI.components.ToastNotification.Type t = GUI.components.ToastNotification.Type.INFO;
        if ("success".equals(type)) t = GUI.components.ToastNotification.Type.SUCCESS;
        else if ("error".equals(type)) t = GUI.components.ToastNotification.Type.ERROR;
        else if ("warning".equals(type)) t = GUI.components.ToastNotification.Type.WARNING;
        
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        GUI.components.ToastNotification.show(parent, msg, t);
    }

    private void styleTable(JTable t) {
        t.setRowHeight(45);
        t.setFont(FONT_BODY);
        t.setShowVerticalLines(false);
        t.getTableHeader().setFont(FONT_HEADER);
        t.getTableHeader().setPreferredSize(new Dimension(0, 40));
    }

    private static class ShiftBadgeRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean s, boolean f, int r, int c) {
            int shift = (value instanceof Integer) ? (Integer)value : 0;
            String text = shift == 0 ? "Kh\u00f4ng tr\u1ef1c" : "Ca " + shift;
            
            Color bg, fg;
            boolean isDark = FlatLaf.isLafDark();

            if (shift == 0) {
                 bg = isDark ? new Color(60, 60, 60) : new Color(241, 245, 249);
                 fg = isDark ? new Color(170, 170, 170) : new Color(100, 116, 139);
            } else if (shift == 1) {
                 bg = isDark ? new Color(20, 83, 45) : new Color(220, 252, 231);
                 fg = isDark ? new Color(134, 239, 172) : new Color(21, 128, 61);
            } else if (shift == 2) {
                 bg = isDark ? new Color(120, 53, 15) : new Color(254, 243, 199);
                 fg = isDark ? new Color(253, 230, 138) : new Color(180, 83, 9);
            } else {
                 bg = isDark ? new Color(88, 28, 135) : new Color(237, 233, 254);
                 fg = isDark ? new Color(216, 180, 254) : new Color(109, 40, 217);
            }
            
            if("\u0110\u00e3 ngh\u1ec9".equals(t.getValueAt(r, 6))) { 
                text="-"; 
                bg = isDark ? new Color(40, 40, 40) : new Color(241, 245, 249);
                fg = isDark ? Color.GRAY : new Color(148, 163, 184);
            }

            JLabel l = new JLabel(text, SwingConstants.CENTER);
            l.setOpaque(true);
            l.setBackground(bg);
            l.setForeground(fg);
            l.setFont(Util.FontUtil.getBold(12f));
            l.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(10, 10, 10, 10), new LineBorder(bg, 0))); 
            
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            p.setOpaque(false);
            p.add(l);
            return p;
        }
    }

    private static class StatusTextRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t,v,s,f,r,c);
            setForeground("\u0110ang l\u00e0m vi\u1ec7c".equals(v) ? SUCCESS : DANGER);
            if(s) setForeground(t.getSelectionForeground());
            return this;
        }
    }

    @Override public void refreshData() { loadData(); }
}
