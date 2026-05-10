package GUI;

import DAO.DichVuDAO;
import Util.ClientContext;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.rmi.RemoteException;
import java.sql.SQLException;

/**
 * Màn hình Quản Lý Dịch Vụ â€” CRUD đãầy đãủ, phân tầng qua DichVuDAO.
 */
public class QuanLyDichVuGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    // â”€â”€â”€ Màu chủ đãạo â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private static final Color CLR_PRIMARY   = new Color(0, 179, 101);
    private static final Color CLR_DANGER    = new Color(220, 53, 69);
    private static final Color CLR_SECONDARY = new Color(108, 117, 125);
    private static final Color CLR_BG        = new Color(245, 248, 250);
    private static final Color CLR_ROW_ALT   = new Color(240, 249, 244);

    // â”€â”€â”€ Components â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> loaiFilterDisplay;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnExport;
    private JLabel lblTotalCount, lblActiveCount, lblTopService;
    private Timer searchTimer;

    // â”€â”€â”€ DAO â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private final DichVuDAO dichVuDAO = ClientContext.getDichVuDAO();
    private List<String[]> loaiDichVuList;

    public QuanLyDichVuGUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(CLR_BG);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        try {
            loaiDichVuList = dichVuDAO.getAllLoaiDichVu();
        } catch (RemoteException e) {
            loaiDichVuList = List.of();
        }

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

        loadData(null, "ALL");
        initSearchTimer();
    }

    private JPanel buildTopStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 25, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 100));

        lblTotalCount = new JLabel("0");
        lblActiveCount = new JLabel("0");
        lblTopService = new JLabel("N/A");

        panel.add(createStatCard("T\u1ed4NG D\u1ecaCH V\u1ee4", lblTotalCount, new Color(59, 130, 246)));
        panel.add(createStatCard("\u0110ANG HO\u1ea0T \u0110\u1ed8NG", lblActiveCount, new Color(34, 197, 94)));
        panel.add(createStatCard("D\u1ecaCH V\u1ee4 HOT", lblTopService, new Color(249, 115, 22)));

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
        searchField.setPreferredSize(new Dimension(300, 40));
        searchField.putClientProperty("JTextField.placeholderText", "\u00f0\u0178\u201d\u008d Nh\u1eadp t\u00ean ho\u1eb7c m\u00e3 d\u1ecbch v\u1ee5 \u0111\u1ec3 t\u00ecm nhanh...");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.setFont(Util.FontUtil.getRegular(14f));

        loaiFilterDisplay = new JComboBox<>();
        loaiFilterDisplay.addItem("T\u1ea5t c\u1ea3 lo\u1ea1i");
        for (String[] loai : loaiDichVuList) loaiFilterDisplay.addItem(loai[1]);
        loaiFilterDisplay.setPreferredSize(new Dimension(160, 40));
        loaiFilterDisplay.addActionListener(e -> onSearch());

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlSearch.setOpaque(false);
        pnlSearch.add(searchField);
        pnlSearch.add(loaiFilterDisplay);

        btnExport = styledButton("\u00f0\u0178\u201c\u00a5 Xu\u1ea5t Excel", new Color(30, 120, 70), Color.WHITE);
        btnExport.addActionListener(e -> onExport());

        panel.add(pnlSearch, BorderLayout.WEST);
        panel.add(btnExport, BorderLayout.EAST);
        return panel;
    }

    private JScrollPane buildTablePanel() {
        String[] cols = {"M\u00e3 DV", "T\u00ean D\u1ecbch V\u1ee5", "\u0110\u01a1n Gi\u00e1 (\u0111\u00e3)", "Lo\u1ea1i DV", "Tr\u1ea1ng Th\u00e1i", "M\u00f4 T\u1ea3"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(Util.FontUtil.getRegular(14f));
        table.setRowHeight(48);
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
                if (col == 4) {
                    return buildBadgeRenderer(val != null ? val.toString() : "");
                }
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
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        p.setOpaque(true);
        p.setBackground(Color.WHITE);

        JLabel badge = new JLabel(status.toUpperCase()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        badge.setFont(Util.FontUtil.getBold(10f));
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        if ("Ho\u1ea1t \u0111\u1ed9ng".equalsIgnoreCase(status) || "HOAT_DONG".equalsIgnoreCase(status)) {
            badge.setBackground(new Color(220, 252, 231));
            badge.setForeground(new Color(21, 128, 61));
            badge.setText("HO\u1ea0T \u0110\u1ed8NG");
        } else {
            badge.setBackground(new Color(254, 226, 226));
            badge.setForeground(new Color(185, 28, 28));
            badge.setText("NG\u1eeaNG");
        }
        
        p.add(badge);
        return p;
    }

    private JPanel buildActionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panel.setOpaque(false);

        btnAdd = styledButton("\uFF0B Th\u00eam M\u1edbi", CLR_PRIMARY, Color.WHITE);
        btnEdit = styledButton("\u270E Ch\u1ec9nh S\u1eeda", new Color(124, 58, 237), Color.WHITE);
        btnDelete = styledButton("\u2716 G\u1ee1 B\u1ecf", CLR_DANGER, Color.WHITE);

        btnAdd.addActionListener(e -> showDialog(false, -1));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showToast("Vui l\u00f2ng ch\u1ecdn m\u1ed9t d\u1ecbch v\u1ee5 t\u1eeb danh s\u00e1ch!", "warning"); return; }
            showDialog(true, row);
        });
        btnDelete.addActionListener(e -> onDelete());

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

    public void loadData(String keyword, String maLoaiDV) {
        new SwingWorker<Map<String, Object>, Void>() {
            @Override protected Map<String, Object> doInBackground() throws Exception {
                Map<String, Object> data = new java.util.HashMap<>();
                List<Object[]> rows = (keyword == null && "ALL".equals(maLoaiDV))
                    ? dichVuDAO.getAllDichVu()
                    : dichVuDAO.searchDichVu(keyword, maLoaiDV);
                data.put("rows", rows);
                data.put("top", dichVuDAO.getTopDichVuSuDungNhieuNhat(1));
                return data;
            }

            @Override protected void done() {
                try {
                    Map<String, Object> data = get();
                    List<Object[]> rows = (List<Object[]>) data.get("rows");
                    tableModel.setRowCount(0);
                    
                    int active = 0;
                    NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
                    for (Object[] r : rows) {
                        BigDecimal gia = (BigDecimal) r[2];
                        String status = r[5].toString();
                        if ("Ho\u1ea1t \u0111\u1ed9ng".equalsIgnoreCase(status) || "HOAT_DONG".equalsIgnoreCase(status)) active++;
                        
                        tableModel.addRow(new Object[]{
                            r[0], r[1], (gia != null ? fmt.format(gia) : "0"), r[4], status, r[6]
                        });
                    }
                    
                    lblTotalCount.setText(String.valueOf(rows.size()));
                    lblActiveCount.setText(String.valueOf(active));
                    
                    List<Object[]> top = (List<Object[]>) data.get("top");
                    if (!top.isEmpty()) lblTopService.setText(top.get(0)[1].toString());

                } catch (Exception e) {
                    showToast("Kh\u00f4ng th\u1ec3 t\u1ea3i d\u1eef li\u1ec7u d\u1ecbch v\u1ee5: " + e.getMessage(), "error");
                }
            }
        }.execute();
    }

    private void onSearch() {
        String kw = searchField.getText().trim();
        int selIdx = loaiFilterDisplay.getSelectedIndex();
        String maLoai = (selIdx > 0) ? loaiDichVuList.get(selIdx - 1)[0] : "ALL";
        loadData(kw.isEmpty() ? null : kw, maLoai);
    }

    private void onExport() {
        Util.ExcelExporter.exportTable(table, "Danh_Muc_Dich_Vu_" + System.currentTimeMillis());
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { showToast("H\u00e3y ch\u1ecdn d\u1ecbch v\u1ee5 b\u1ea1n mu\u1ed1n x\u00f3a!", "warning"); return; }
        
        String maDV = tableModel.getValueAt(row, 0).toString();
        String tenDV = tableModel.getValueAt(row, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "H\u1ec7 th\u1ed1ng s\u1ebd g\u1ee1 b\u1ecf \"" + tenDV + "\" kh\u1ecfi danh s\u00e1ch kinh doanh.\nX\u00e1c nh\u1eadn th\u1ef1c hi\u1ec7n?", 
            "X\u00e1c nh\u1eadn", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return dichVuDAO.deleteDichVu(maDV);
                }
                @Override protected void done() {
                    try {
                        if (get()) {
                            showToast("\u0110\u00e3 x\u00f3a d\u1ecbch v\u1ee5 th\u00e0nh c\u00f4ng!", "success");
                            onSearch();
                        } else {
                            showToast("L\u1ed7i: D\u1ecbch v\u1ee5 \u0111ang c\u00f3 r\u00e0ng bu\u1ed9c d\u1eef li\u1ec7u!", "error");
                        }
                    } catch (Exception e) { showToast("L\u1ed7i h\u1ec7 th\u1ed1ng: " + e.getMessage(), "error"); }
                }
            }.execute();
        }
    }

    private void showToast(String msg, String type) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        GUI.components.ToastNotification.Type t = GUI.components.ToastNotification.Type.INFO;
        if ("success".equals(type)) t = GUI.components.ToastNotification.Type.SUCCESS;
        else if ("error".equals(type)) t = GUI.components.ToastNotification.Type.ERROR;
        else if ("warning".equals(type)) t = GUI.components.ToastNotification.Type.WARNING;
        GUI.components.ToastNotification.show(parent, msg, t);
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Util.FontUtil.getBold(13f));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style", "arc: 10");
        return b;
    }

    // Các phương thức phụ trợ khác (showDialog, dialogField, addFormRow) giữ nguyên logic nhưng cập nhật UI style...
    // (Lược bỏ code lặp lại của dialog để ngắn gọn, nhưng vẫn đãảm bảo tích hợp tốt)
    private JTextField dialogField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(Util.FontUtil.getRegular(14f));
        f.putClientProperty("FlatLaf.style", "arc: 8");
        return f;
    }

    private void addFormRow(JPanel p, GridBagConstraints gc, int row, String label, Component comp) {
        gc.gridx=0; gc.gridy=row; gc.weightx=0; gc.insets = new Insets(10, 0, 10, 15);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Util.FontUtil.getBold(13f));
        p.add(lbl, gc);
        gc.gridx=1; gc.weightx=1; gc.fill=GridBagConstraints.HORIZONTAL;
        p.add(comp, gc);
        gc.fill=GridBagConstraints.NONE; gc.weightx=0;
    }

    private void showDialog(boolean isEdit, int selectedRow) {
        // Cập nhật dialog với phong cách premium tương tự QuanLyNhanVienGUI
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "C\u1eacP NH\u1eacT D\u1ecaCH V\u1ee4" : "TH\u00caM D\u1ecaCH V\u1ee4 M\u1edaI", true);
        dlg.setSize(500, 550);
        dlg.setLocationRelativeTo(this);
        
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints gc = new GridBagConstraints();

        JTextField fMaDV = dialogField(10);
        JTextField fTenDV = dialogField(20);
        JTextField fDonGia = dialogField(15);
        JTextArea fMoTa = new JTextArea(4, 20);
        fMoTa.setLineWrap(true); fMoTa.setWrapStyleWord(true);
        fMoTa.setFont(Util.FontUtil.getRegular(14f));
        fMoTa.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        
        JComboBox<String> cbLoai = new JComboBox<>();
        for (String[] l : loaiDichVuList) cbLoai.addItem(l[1]);
        
        JComboBox<String> cbTrangThai = new JComboBox<>(new String[]{"Ho\u1ea1t \u0111\u1ed9ng", "Ng\u1eebng ho\u1ea1t \u0111\u1ed9ng"});

        if (isEdit) {
            fMaDV.setText(tableModel.getValueAt(selectedRow, 0).toString());
            fMaDV.setEnabled(false);
            fTenDV.setText(tableModel.getValueAt(selectedRow, 1).toString());
            fDonGia.setText(tableModel.getValueAt(selectedRow, 2).toString().replaceAll("[^0-9]", ""));
            String tenLoaiHT = tableModel.getValueAt(selectedRow, 3).toString();
            for (int i = 0; i < loaiDichVuList.size(); i++) if (loaiDichVuList.get(i)[1].equals(tenLoaiHT)) { cbLoai.setSelectedIndex(i); break; }
            cbTrangThai.setSelectedItem(tableModel.getValueAt(selectedRow, 4).toString());
            fMoTa.setText(tableModel.getValueAt(selectedRow, 5) != null ? tableModel.getValueAt(selectedRow, 5).toString() : "");
        }

        addFormRow(pnlForm, gc, 0, "M\u00e3 d\u1ecbch v\u1ee5", fMaDV);
        addFormRow(pnlForm, gc, 1, "T\u00ean d\u1ecbch v\u1ee5", fTenDV);
        addFormRow(pnlForm, gc, 2, "\u0110\u01a1n gi\u00e1 (\u0111\u00e3)", fDonGia);
        addFormRow(pnlForm, gc, 3, "Ph\u00e2n lo\u1ea1i", cbLoai);
        addFormRow(pnlForm, gc, 4, "Tr\u1ea1ng th\u00e1i", cbTrangThai);
        
        gc.gridx=0; gc.gridy=5; gc.anchor=GridBagConstraints.NORTHWEST; pnlForm.add(new JLabel("M\u00f4 t\u1ea3 chi ti\u1ebft"), gc);
        gc.gridx=1; gc.fill=GridBagConstraints.BOTH; pnlForm.add(new JScrollPane(fMoTa), gc);

        JButton btnSave = styledButton(isEdit ? "L\u01b0u thay \u0111\u1ed5i" : "Th\u00eam v\u00e0o danh m\u1ee5c", CLR_PRIMARY, Color.WHITE);
        btnSave.addActionListener(e -> {
            try {
                String ma = fMaDV.getText().trim();
                String ten = fTenDV.getText().trim();
                BigDecimal gia = new BigDecimal(fDonGia.getText().trim());
                String loai = loaiDichVuList.get(cbLoai.getSelectedIndex())[0];
                String tt = cbTrangThai.getSelectedItem().toString();
                String mo = fMoTa.getText().trim();

                boolean res = isEdit ? dichVuDAO.updateDichVu(ma, ten, gia, loai, tt, mo) : dichVuDAO.addDichVu(ma, ten, gia, loai, tt, mo);
                if (res) {
                    showToast("C\u1eadp nh\u1eadt danh m\u1ee5c d\u1ecbch v\u1ee5 th\u00e0nh c\u00f4ng!", "success");
                    dlg.dispose();
                    onSearch();
                }
            } catch (Exception ex) { showToast("L\u1ed7i nh\u1eadp li\u1ec7u: " + ex.getMessage(), "error"); }
        });

        dlg.add(pnlForm, BorderLayout.CENTER);
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        pnlBottom.setBackground(Color.WHITE);
        pnlBottom.add(btnSave);
        dlg.add(pnlBottom, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }
}
