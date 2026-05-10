package GUI;

import DAO.KhuyenMaiDAO;
import Util.ClientContext;
import javax.swing.*;
import javax.swing.table.*;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Random;
import java.rmi.RemoteException;
import GUI.main.MainGUI;

/**
 * Màn hình Quản Lý Khuyến Mãi (Phiên bản Cao Cấp - Tích hợp Auto-Generate)
 */
public class QuanLyKhuyenMaiGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    private static final Color CLR_PRIMARY   = new Color(0, 179, 101);
    private static final Color CLR_DANGER    = new Color(220, 53, 69);
    private static final Color CLR_SECONDARY = new Color(108, 117, 125);
    private static final Color CLR_BG        = new Color(245, 248, 250);
    private static final Color CLR_ROW_ALT   = new Color(240, 249, 244);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // â”€â”€â”€ Components â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> ttFilter;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;
    private JLabel lblTotalCount, lblActiveCount, lblEndedCount;
    private Timer searchTimer;

    private static final String[] TRANG_THAI_LIST = { "S\u1eafp di\u1ec5n ra", "\u0110ang di\u1ec5n ra", "\u0110\u00e3 k\u1ebft th\u00fac", "\u0110\u00e3 h\u1ee7y" };
    private static final String[] LOAI_KM_LIST = { "Gi\u1ea3m gi\u00e1 tr\u1ef1c ti\u1ebfp", "Voucher", "Theo m\u00f9a", "Th\u00e0nh vi\u00ean", "Theo ph\u00f2ng", "Theo h\u00f3a \u0111\u01a1n", "Theo d\u1ecbch v\u1ee5" };

    private final KhuyenMaiDAO dao = ClientContext.getKhuyenMaiDAO();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public QuanLyKhuyenMaiGUI(Object placeholder) {
        setLayout(new BorderLayout(0, 20));
        setBackground(CLR_BG);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel pnlContent = new JPanel(new BorderLayout(0, 20));
        pnlContent.setOpaque(false);
        
        pnlContent.add(buildTopStatsPanel(), BorderLayout.NORTH);
        
        JPanel pnlTableContainer = new JPanel(new BorderLayout(0, 15));
        pnlTableContainer.setOpaque(false);
        pnlTableContainer.add(buildTopBar(), BorderLayout.NORTH);
        pnlTableContainer.add(buildTablePanel(), BorderLayout.CENTER);
        pnlTableContainer.add(buildActionBar(), BorderLayout.SOUTH);
        
        pnlContent.add(pnlTableContainer, BorderLayout.CENTER);
        add(pnlContent, BorderLayout.CENTER);

        refreshData();
        initSearchTimer();
    }

    private JPanel buildTopStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 25, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 100));

        lblTotalCount = new JLabel("0");
        lblActiveCount = new JLabel("0");
        lblEndedCount = new JLabel("0");

        panel.add(createStatCard("T\u1ed4NG CH\u01af\u01a0NG TR\u00ccNH", lblTotalCount, new Color(59, 130, 246)));
        panel.add(createStatCard("\u0110ANG DI\u1ec4N RA", lblActiveCount, new Color(34, 197, 94)));
        panel.add(createStatCard("\u0110\u00c3 K\u1ebeT TH\u00daC", lblEndedCount, new Color(107, 114, 128)));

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
        lblTitle.setFont(Util.FontUtil.getBold(11f));
        lblTitle.setForeground(new Color(120, 130, 140));
        
        valueLabel.setFont(Util.FontUtil.getBold(22f));
        valueLabel.setForeground(new Color(45, 55, 72));
        
        textPanel.add(lblTitle);
        textPanel.add(valueLabel);
        
        card.add(indicator, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        
        return card;
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setOpaque(false);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(320, 40));
        searchField.putClientProperty("JTextField.placeholderText", "\u00f0\u0178\u201d\u008d Nh\u1eadp m\u00e3 ho\u1eb7c t\u00ean ch\u01b0\u01a1ng tr\u00ecnh khuy\u1ebfn m\u00e3i...");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.setFont(Util.FontUtil.getRegular(14f));

        ttFilter = new JComboBox<>(new String[]{"T\u1ea5t c\u1ea3 tr\u1ea1ng th\u00e1i", "S\u1eafp di\u1ec5n ra", "\u0110ang di\u1ec5n ra", "\u0110\u00e3 k\u1ebft th\u00fac"});
        ttFilter.setPreferredSize(new Dimension(180, 40));
        ttFilter.addActionListener(e -> onSearch());

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlSearch.setOpaque(false);
        pnlSearch.add(searchField);
        pnlSearch.add(ttFilter);

        panel.add(pnlSearch, BorderLayout.WEST);
        return panel;
    }

    private JScrollPane buildTablePanel() {
        String[] cols = {"M\u00e3 KM", "T\u00ean Ch\u01b0\u01a1ng Tr\u00ecnh", "Chi\u1ebft Kh\u1ea5u", "Lo\u1ea1i KM", "B\u1eaft \u0110\u1ea7u", "K\u1ebft Th\u00fac", "Tr\u1ea1ng Th\u00e1i"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(Util.FontUtil.getRegular(14f));
        table.setRowHeight(52);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(241, 245, 249));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setFont(Util.FontUtil.getBold(13f));
        header.setPreferredSize(new Dimension(0, 45));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                if (col == 6) return buildBadgeRenderer(val != null ? val.toString() : "");
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new javax.swing.border.LineBorder(new Color(226, 232, 240), 1));
        return scroll;
    }

    private JPanel buildBadgeRenderer(String status) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        p.setOpaque(true);
        p.setBackground(Color.WHITE);

        JLabel badge = new JLabel();
        badge.setFont(Util.FontUtil.getBold(10f));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        if ("\u0110ang di\u1ec5n ra".equalsIgnoreCase(status) || "DANG_DIEN_RA".equals(status)) {
            badge.setText("\u0110ANG DI\u1ec4N RA");
            badge.setBackground(new Color(220, 252, 231));
            badge.setForeground(new Color(21, 128, 61));
        } else if ("S\u1eafp di\u1ec5n ra".equalsIgnoreCase(status) || "SAP_DIEN_RA".equals(status)) {
            badge.setText("S\u1eaeP DI\u1ec4N RA");
            badge.setBackground(new Color(254, 243, 199));
            badge.setForeground(new Color(180, 83, 9));
        } else {
            badge.setText("\u0110\u00c3 K\u1ebeT TH\u00daC");
            badge.setBackground(new Color(243, 244, 246));
            badge.setForeground(new Color(107, 114, 128));
        }
        
        badge.putClientProperty("FlatLaf.style", "arc: 15");
        p.add(badge);
        return p;
    }

    private JPanel buildActionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panel.setOpaque(false);

        btnAdd = styledButton("\uFF0B T\u1ea1o M\u1edbi", CLR_PRIMARY, Color.WHITE);
        btnEdit = styledButton("\u270E Hi\u1ec7u Ch\u1ec9nh", new Color(124, 58, 237), Color.WHITE);
        btnDelete = styledButton("\u2716 T\u1ea1m \u1ea8n", CLR_DANGER, Color.WHITE);
        btnRefresh = styledButton("\u21BB L\u00e0m M\u1edbi", CLR_SECONDARY, Color.WHITE);

        btnAdd.addActionListener(e -> showDialog(false, -1));
        btnEdit.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) { showToast("Vui l\u00f2ng ch\u1ecdn ch\u01b0\u01a1ng tr\u00ecnh c\u1ea7n s\u1eeda!", "warning"); return; }
            showDialog(true, r);
        });
        btnDelete.addActionListener(e -> onDelete());
        btnRefresh.addActionListener(e -> refreshData());

        panel.add(btnRefresh);
        panel.add(btnDelete);
        panel.add(btnEdit);
        panel.add(btnAdd);
        return panel;
    }

    private void initSearchTimer() {
        searchTimer = new Timer(300, e -> onSearch());
        searchTimer.setRepeats(false);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { restart(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { restart(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { restart(); }
            private void restart() { searchTimer.restart(); }
        });
    }

    @Override
    public void refreshData() {
        String kw = (searchField != null) ? searchField.getText().trim() : "";
        int idx = (ttFilter != null) ? ttFilter.getSelectedIndex() : 0;
        String tt = idx == 0 ? "ALL" : ttFilter.getSelectedItem().toString();
        loadData(kw.isEmpty() ? null : kw, tt);
    }

    public void loadData(String keyword, String trangThai) {
        new SwingWorker<List<Object[]>, Void>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                // Chuyển đổi trạng thái hiển thị sang enum name nếu cần
                String mappedTT = trangThai;
                if ("S\u1eafp di\u1ec5n ra".equals(trangThai)) mappedTT = "SAP_DIEN_RA";
                else if ("\u0110ang di\u1ec5n ra".equals(trangThai)) mappedTT = "DANG_DIEN_RA";
                else if ("\u0110\u00e3 k\u1ebft th\u00fac".equals(trangThai)) mappedTT = "DA_KET_THUC";
                
                return dao.searchKhuyenMai(keyword, mappedTT);
            }
            @Override protected void done() {
                try {
                    List<Object[]> rows = get();
                    tableModel.setRowCount(0);
                    int active = 0, ended = 0;
                    for (Object[] r : rows) {
                        String stt = r[6].toString();
                        if ("DANG_DIEN_RA".equals(stt) || "\u0110ang di\u1ec5n ra".equals(stt)) active++;
                        if ("DA_KET_THUC".equals(stt) || "\u0110\u00e3 k\u1ebft th\u00fac".equals(stt)) ended++;
                        
                        tableModel.addRow(new Object[]{ 
                            r[0], r[1], r[2], r[3], 
                            r[4] != null ? r[4].toString() : "", 
                            r[5] != null ? r[5].toString() : "", 
                            r[6] 
                        });
                    }
                    lblTotalCount.setText(String.valueOf(rows.size()));
                    lblActiveCount.setText(String.valueOf(active));
                    lblEndedCount.setText(String.valueOf(ended));
                } catch (Exception e) {
                    showToast("L\u1ed7i t\u1ea3i d\u1eef li\u1ec7u: " + e.getMessage(), "error");
                }
            }
        }.execute();
    }

    private void onSearch() {
        refreshData();
    }

    private void showToast(String msg, String type) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        GUI.components.ToastNotification.Type t = GUI.components.ToastNotification.Type.INFO;
        if ("success".equals(type)) t = GUI.components.ToastNotification.Type.SUCCESS;
        else if ("error".equals(type)) t = GUI.components.ToastNotification.Type.ERROR;
        else if ("warning".equals(type)) t = GUI.components.ToastNotification.Type.WARNING;
        GUI.components.ToastNotification.show(parent, msg, t);
    }

    private void showDialog(boolean isEdit, int selectedRow) {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), isEdit ? "C\u1eacP NH\u1eacT KHUY\u1ebeN M\u00c3I" : "T\u1ea0O CH\u01af\u01a0NG TR\u00ccNH M\u1edaI", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(550, 580); 
        dlg.setLocationRelativeTo(this); 
        
        JPanel form = new JPanel(new GridBagLayout()); 
        form.setBackground(Color.WHITE); 
        form.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));
        GridBagConstraints gc = new GridBagConstraints(); 
        
        JTextField fMaKM = dialogField(15); fMaKM.setEnabled(false);
        JTextField fTenKM = dialogField(25); 
        JTextField fChiet = dialogField(15);
        JTextField fNgayBD = dialogField(15); fNgayBD.putClientProperty("JTextField.placeholderText","dd/MM/yyyy");
        JTextField fNgayKT = dialogField(15); fNgayKT.putClientProperty("JTextField.placeholderText","dd/MM/yyyy");
        JTextArea fMoTa = new JTextArea(4, 25); 
        fMoTa.setLineWrap(true); fMoTa.setWrapStyleWord(true); 
        fMoTa.setFont(Util.FontUtil.getRegular(14f)); 
        fMoTa.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        
        JComboBox<String> cbLoaiKM = new JComboBox<>(LOAI_KM_LIST); 
        JComboBox<String> cbTrangThai = new JComboBox<>(new String[]{"SAP_DIEN_RA", "DANG_DIEN_RA", "DA_KET_THUC"});
        
        if (isEdit) {
            fMaKM.setText(tableModel.getValueAt(selectedRow, 0).toString()); 
            fTenKM.setText(tableModel.getValueAt(selectedRow, 1).toString()); 
            fChiet.setText(tableModel.getValueAt(selectedRow, 2).toString());
            cbLoaiKM.setSelectedItem(tableModel.getValueAt(selectedRow, 3).toString());
            fNgayBD.setText(tableModel.getValueAt(selectedRow, 4).toString()); 
            fNgayKT.setText(tableModel.getValueAt(selectedRow, 5).toString());
            cbTrangThai.setSelectedItem(tableModel.getValueAt(selectedRow, 6).toString());
            // Mô tả cần query thêm hoặc lấy từ model nếu có... Giả sử model có lưu hoặc set mặc đãịnh
        } else {
            fMaKM.setText("H\u1ec7 th\u1ed1ng t\u1ef1 t\u1ea1o...");
            fNgayBD.setText(LocalDate.now().format(FMT)); 
            fNgayKT.setText(LocalDate.now().plusMonths(1).format(FMT));
            new SwingWorker<String, Void>() {
                @Override protected String doInBackground() throws Exception { return dao.generateSmartMaKM(); }
                @Override protected void done() { try { fMaKM.setText(get()); } catch(Exception e) {} }
            }.execute();
        }
        
        addFormRow(form, gc, 0, "M\u00e3 KM", fMaKM); 
        addFormRow(form, gc, 1, "T\u00ean ch\u01b0\u01a1ng tr\u00ecnh", fTenKM); 
        addFormRow(form, gc, 2, "M\u1ee9c \u01b0u \u0111\u00e3i (%)", fChiet); 
        addFormRow(form, gc, 3, "Lo\u1ea1i \u00e1p d\u1ee5ng", cbLoaiKM); 
        addFormRow(form, gc, 4, "Ng\u00e0y b\u1eaft \u0111\u1ea7u", fNgayBD); 
        addFormRow(form, gc, 5, "Ng\u00e0y k\u1ebft th\u00fac", fNgayKT); 
        addFormRow(form, gc, 6, "Tr\u1ea1ng th\u00e1i", cbTrangThai);
        gc.gridx=0; gc.gridy=7; gc.anchor=GridBagConstraints.NORTHWEST; form.add(new JLabel("M\u00f4 t\u1ea3 chi ti\u1ebft"), gc); 
        gc.gridx=1; gc.fill=GridBagConstraints.BOTH; form.add(new JScrollPane(fMoTa), gc);
        
        JButton btnSave = styledButton(isEdit ? "L\u01b0u thay \u0111\u1ed5i" : "K\u00edch ho\u1ea1t KM", CLR_PRIMARY, Color.WHITE);
        btnSave.addActionListener(e -> {
            try {
                String mkm = fMaKM.getText(); 
                String tkm = fTenKM.getText().trim(); 
                String ch = fChiet.getText().trim(); 
                String bd = fNgayBD.getText().trim(); 
                String kt = fNgayKT.getText().trim();
                
                if (tkm.isEmpty() || ch.isEmpty()) { showToast("Vui l\u00f2ng nh\u1eadp t\u00ean v\u00e0 m\u1ee9c \u01b0u \u0111\u00e3i!", "warning"); return; }
                
                boolean ok = dao.updateKhuyenMai(mkm, tkm, ch, cbLoaiKM.getSelectedItem().toString(), bd, kt, cbTrangThai.getSelectedItem().toString(), fMoTa.getText().trim());
                if (ok) { 
                    showToast("C\u1eadp nh\u1eadt th\u00e0nh c\u00f4ng!", "success");
                    dlg.dispose(); refreshData(); 
                }
            } catch (Exception ex) { showToast("L\u1ed7i d\u1eef li\u1ec7u: " + ex.getMessage(), "error"); }
        });
        
        dlg.add(form, BorderLayout.CENTER); 
        JPanel bp = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20)); 
        bp.setBackground(Color.WHITE);
        bp.add(btnSave);
        dlg.add(bp, BorderLayout.SOUTH); 
        dlg.setVisible(true);
    }

    private void onDelete() {
        int r = table.getSelectedRow(); 
        if (r < 0) { showToast("H\u00e3y ch\u1ecdn ch\u01b0\u01a1ng tr\u00ecnh c\u1ea7n x\u00f3a!", "warning"); return; }
        String mkm = tableModel.getValueAt(r, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "B\u1ea1n c\u00f3 ch\u1eafc ch\u1eafn mu\u1ed1n x\u00f3a khuy\u1ebfn m\u00e3i n\u00e0y?", "X\u00e1c nh\u1eadn", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception { return dao.deleteKhuyenMai(mkm); }
                @Override protected void done() { try { if (get()) { showToast("\u0110\u00e3 x\u00f3a th\u00e0nh c\u00f4ng!", "success"); refreshData(); } } catch(Exception e) {} }
            }.execute();
        }
    }

    private JTextField dialogField(int c) { 
        JTextField f = new JTextField(c); 
        f.setFont(Util.FontUtil.getRegular(14f)); 
        f.putClientProperty("FlatLaf.style", "arc: 8");
        return f; 
    }
    
    private void addFormRow(JPanel p, GridBagConstraints gc, int r, String l, Component c) { 
        gc.gridx=0; gc.gridy=r; gc.weightx=0; gc.insets = new Insets(10, 0, 10, 15);
        JLabel lbl = new JLabel(l);
        lbl.setFont(Util.FontUtil.getBold(13f));
        p.add(lbl, gc); 
        gc.gridx=1; gc.weightx=1; gc.fill=GridBagConstraints.HORIZONTAL; 
        p.add(c, gc); 
        gc.fill=GridBagConstraints.NONE; 
    }
    
    private JButton styledButton(String t, Color b, Color f) { 
        JButton btn = new JButton(t); 
        btn.setFont(Util.FontUtil.getBold(13f)); 
        btn.setBackground(b); btn.setForeground(f); 
        btn.setFocusPainted(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        btn.putClientProperty("FlatLaf.style", "arc: 10");
        return btn; 
    }
}
