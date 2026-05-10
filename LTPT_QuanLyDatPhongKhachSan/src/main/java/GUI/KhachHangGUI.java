package GUI;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Entity.KhachHang;
import Entity.PhieuDatPhong;
import java.time.format.DateTimeFormatter;
import GUI.main.MainGUI;

/**
 * KhachHangGUI — Hệ thống quản lý thông tin khách hàng chuyên sâu.
 * - Tích hợp tra cứu nhanh v\u00e0 bộ lọc thông minh.
 * - Quản lý hồ sơ, lịch sử đặt phòng v\u00e0 thông tin liên hệ.
 * - Thiết kế theo phong cách hiện đãại (Premium Glassmorphism).
 */
public class KhachHangGUI extends JPanel implements MainGUI.RefreshablePanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;
    private JLabel lblStatus;
    private JLabel lblTotalCount;

    private List<KhachHang> allCustomers = new ArrayList<>();

    public KhachHangGUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(245, 248, 250));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        setupEvents();
        refreshData();
    }

    private void initUI() {
        // --- Toolbar ---
        JPanel pnlToolbar = new JPanel(new BorderLayout(20, 0));
        pnlToolbar.setOpaque(false);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlSearch.setOpaque(false);
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(400, 42));
        txtSearch.setFont(Util.FontUtil.getRegular(14f));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "\uD83D\uDD0D T\u00ecm t\u00ean, S\u0110T ho\u1eb7c CMND kh\u00e1ch h\u00e0ng...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        pnlSearch.add(txtSearch);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlActions.setOpaque(false);
        
        btnAdd = styledButton("\uFF0B Th\u00eam Kh\u00e1ch", new Color(34, 197, 94), Color.WHITE);
        btnEdit = styledButton("\u270E S\u1eeda", new Color(59, 130, 246), Color.WHITE);
        btnDelete = styledButton("\u2716 X\u00f3a", new Color(239, 68, 68), Color.WHITE);
        btnRefresh = styledButton("\u21BB L\u00e0m M\u1edbi", new Color(71, 85, 105), Color.WHITE);
        
        pnlActions.add(btnRefresh);
        pnlActions.add(btnDelete);
        pnlActions.add(btnEdit);
        pnlActions.add(btnAdd);

        pnlToolbar.add(pnlSearch, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        // --- Table Area ---
        String[] columns = {"M\u00e3 KH", "H\u1ecd T\u00ean", "S\u1ed1 CMND", "S\u1ed1 \u0110i\u1ec7n Tho\u1ea1i", "\u0110\u1ecba Ch\u1ec9", "Email"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(50);
        table.setFont(Util.FontUtil.getRegular(14f));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        
        table.getTableHeader().setFont(Util.FontUtil.getBold(13f));
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));
        
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(226, 232, 240), 1));
        scroll.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        add(pnlToolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel("\u0110ang t\u1ea3i d\u1eef li\u1ec7u kh\u00e1ch h\u00e0ng...");
        lblStatus.setFont(Util.FontUtil.getRegular(13f));
        lblStatus.setForeground(new Color(100, 116, 139));
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Util.FontUtil.getBold(13f));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return b;
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<KhachHang>, Void>() {
            @Override
            protected List<KhachHang> doInBackground() throws Exception {
                return ClientContext.getKhachHangDAO().getAllKhachHang();
            }

            @Override
            protected void done() {
                try {
                    allCustomers = get();
                    renderTable(allCustomers);
                    lblStatus.setText("T\u1ed5ng s\u1ed1: " + allCustomers.size() + " kh\u00e1ch h\u00e0ng.");
                } catch (Exception e) {
                    lblStatus.setText("L\u1ed7i khi t\u1ea3i d\u1eef li\u1ec7u t\u1eeb m\u00e1y ch\u1ee7 RMI!");
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void renderTable(List<KhachHang> list) {
        model.setRowCount(0);
        for (KhachHang kh : list) {
            model.addRow(new Object[]{
                kh.getMaKH(),
                kh.getHoTen(),
                kh.getSoCCCD(),
                kh.getSoDienThoai(),
                kh.getMaDiaChi() != null ? kh.getMaDiaChi() : "Ch\u01b0a c\u1eadp nh\u1eadt",
                kh.getEmail()
            });
        }
    }

    private void applyFilter() {
        String key = txtSearch.getText().toLowerCase().trim();
        List<KhachHang> filtered = allCustomers.stream().filter(kh -> 
            kh.getHoTen().toLowerCase().contains(key) ||
            kh.getSoCCCD().contains(key) ||
            kh.getSoDienThoai().contains(key)
        ).collect(Collectors.toList());
        renderTable(filtered);
    }

    private void setupEvents() {
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { applyFilter(); }
        });

        btnAdd.addActionListener(e -> showCustomerDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String maKH = (String) model.getValueAt(row, 0);
                KhachHang selected = allCustomers.stream().filter(kh -> kh.getMaKH().equals(maKH)).findFirst().orElse(null);
                showCustomerDialog(selected);
            } else {
                GUI.components.ToastNotification.show((JFrame)SwingUtilities.getWindowAncestor(this), "Vui l\u00f2ng ch\u1ecdn kh\u00e1ch h\u00e0ng c\u1ea7n s\u1eeda!", GUI.components.ToastNotification.Type.WARNING);
            }
        });
        btnDelete.addActionListener(e -> handleDelete());
        btnRefresh.addActionListener(e -> refreshData());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String maKH = (String) model.getValueAt(row, 0);
                        String tenKH = (String) model.getValueAt(row, 1);
                        showBookingHistoryDialog(maKH, tenKH);
                    }
                }
            }
        });
    }

    private void showCustomerDialog(KhachHang kh) {
        boolean isNew = (kh == null);
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isNew ? "TH\u00caM KH\u00c1CH H\u00c0NG" : "S\u1eecA TH\u00d4NG TIN", true);
        dlg.setSize(450, 500);
        dlg.setLocationRelativeTo(this);
        
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.weightx = 1;

        JTextField txtId = new JTextField(kh != null ? kh.getMaKH() : "H\u1ec7 th\u1ed1ng t\u1ef1 t\u1ea1o...");
        txtId.setEditable(false);
        JTextField txtName = new JTextField(kh != null ? kh.getHoTen() : "");
        JTextField txtCCCD = new JTextField(kh != null ? kh.getSoCCCD() : "");
        JTextField txtPhone = new JTextField(kh != null ? kh.getSoDienThoai() : "");
        JTextField txtEmail = new JTextField(kh != null ? kh.getEmail() : "");

        addField(pnl, g, 0, "M\u00e3 kh\u00e1ch h\u00e0ng:", txtId);
        addField(pnl, g, 2, "H\u1ecd v\u00e0 t\u00ean:", txtName);
        addField(pnl, g, 4, "S\u1ed1 CCCD/CMND:", txtCCCD);
        addField(pnl, g, 6, "S\u1ed1 \u0111i\u1ec7n tho\u1ea1i:", txtPhone);
        addField(pnl, g, 8, "Email li\u00ean h\u1ec7:", txtEmail);

        JButton btnSave = styledButton(isNew ? "\u0110\u0103ng k\u00fd kh\u00e1ch h\u00e0ng" : "C\u1eadp nh\u1eadt ngay", new Color(34, 197, 94), Color.WHITE);
        btnSave.setPreferredSize(new Dimension(0, 45));
        btnSave.addActionListener(e -> {
            if (txtName.getText().isBlank()) {
                JOptionPane.showMessageDialog(dlg, "T\u00ean kh\u00f4ng \u0111\u01b0\u1ee3c \u0111\u1ec3 tr\u1ed1ng!");
                return;
            }
            KhachHang target = isNew ? new KhachHang() : kh;
            target.setHoTen(txtName.getText().trim());
            target.setSoCCCD(txtCCCD.getText().trim());
            target.setSoDienThoai(txtPhone.getText().trim());
            target.setEmail(txtEmail.getText().trim());

            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    if (isNew) {
                        target.setMaKH(ClientContext.getKhachHangDAO().generateSmartMaKH());
                        return ClientContext.getKhachHangDAO().addKhachHang(target);
                    } else {
                        return ClientContext.getKhachHangDAO().updateKhachHang(target);
                    }
                }
                @Override protected void done() {
                    try {
                        if (get()) {
                            dlg.dispose();
                            refreshData();
                        } else {
                            JOptionPane.showMessageDialog(dlg, "Thao t\u00e1c th\u1ea5t b\u1ea1i!");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });

        g.gridy = 10; g.insets = new Insets(20, 0, 0, 0);
        pnl.add(btnSave, g);

        dlg.add(pnl);
        dlg.setVisible(true);
    }

    private void addField(JPanel p, GridBagConstraints g, int row, String label, JTextField field) {
        g.gridy = row; g.insets = new Insets(0, 0, 5, 0);
        JLabel l = new JLabel(label);
        l.setFont(Util.FontUtil.getBold(13f));
        p.add(l, g);
        g.gridy = row + 1; g.insets = new Insets(0, 0, 15, 0);
        field.setPreferredSize(new Dimension(0, 38));
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        p.add(field, g);
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        String maKH = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "X\u00e1c nh\u1eadn x\u00f3a kh\u00e1ch h\u00e0ng " + maKH + "?", "C\u1ea3nh b\u00e1o x\u00f3a", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() throws Exception {
                    return ClientContext.getKhachHangDAO().deleteKhachHang(maKH);
                }
                @Override protected void done() {
                    try {
                        if (get()) refreshData();
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        }
    }

    private void showBookingHistoryDialog(String maKH, String tenKH) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "L\u1ecbch s\u1eed thu\u00ea ph\u00f2ng: " + tenKH, true);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 15));
        ((JPanel)dialog.getContentPane()).setBorder(new EmptyBorder(20, 20, 20, 20));
        dialog.getContentPane().setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("L\u1ecaCH S\u1eec GIAO D\u1ecaCH - KH\u00c1CH H\u00c0NG " + maKH);
        lblTitle.setFont(Util.FontUtil.getBold(18f));
        dialog.add(lblTitle, BorderLayout.NORTH);

        String[] cols = {"M\u00e3 Phi\u1ebfu", "Phong", "Ng\u00e0y \u0110\u1eb7t", "Ng\u00e0y Nh\u1eadn", "Ng\u00e0y Tr\u1ea3", "Tr\u1ea1ng Th\u00e1i"};
        DefaultTableModel histModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable histTable = new JTable(histModel);
        histTable.setRowHeight(40);
        histTable.setFont(Util.FontUtil.getRegular(14f));
        
        JScrollPane scrollPane = new JScrollPane(histTable);
        scrollPane.setBorder(new LineBorder(new Color(230, 235, 240)));
        dialog.add(scrollPane, BorderLayout.CENTER);

        JLabel lblLoading = new JLabel("\u0110ang truy v\u1ea5n l\u1ecbch s\u1eed \u0111\u1eb7t ph\u00f2ng...", SwingConstants.RIGHT);
        lblLoading.setFont(Util.FontUtil.getRegular(12f));
        dialog.add(lblLoading, BorderLayout.SOUTH);

        new SwingWorker<List<PhieuDatPhong>, Void>() {
            @Override
            protected List<PhieuDatPhong> doInBackground() throws Exception {
                return ClientContext.getPhieuDatPhongDAO().getHistoryByCustomer(maKH);
            }

            @Override
            protected void done() {
                try {
                    List<PhieuDatPhong> list = get();
                    histModel.setRowCount(0);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    for (PhieuDatPhong p : list) {
                        histModel.addRow(new Object[]{
                            p.getMaPhieu(),
                            p.getMaPhong(),
                            p.getNgayDangKi() != null ? p.getNgayDangKi().format(formatter) : "",
                            p.getNgayNhan() != null ? p.getNgayNhan().format(formatter) : "",
                            p.getNgayTraDuKien() != null ? p.getNgayTraDuKien().format(formatter) : "",
                            p.getTinhTrang() != null ? p.getTinhTrang().toString() : ""
                        });
                    }
                    lblLoading.setText("T\u00ecm th\u1ea5y " + list.size() + " l\u01b0\u1ee3t giao d\u1ecbch.");
                } catch (Exception e) {
                    lblLoading.setText("L\u1ed7i khi t\u1ea3i d\u1eef li\u1ec7u t\u1eeb Server!");
                    e.printStackTrace();
                }
            }
        }.execute();

        dialog.setVisible(true);
    }

    public void filterByCustomerList(List<String> customerList) {
        if (customerList == null || customerList.isEmpty()) {
            refreshData();
            return;
        }
        List<KhachHang> filtered = allCustomers.stream()
            .filter(kh -> customerList.contains(kh.getMaKH()))
            .collect(Collectors.toList());
        renderTable(filtered);
        lblStatus.setText("\u0110ang hi\u1ec3n th\u1ecb " + model.getRowCount() + " kh\u00e1ch h\u00e0ng \u0111\u01b0\u1ee3c ch\u1ecdn.");
    }
}
