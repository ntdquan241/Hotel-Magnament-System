package GUI;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Entity.LoaiPhong;

public class QuanLyLoaiPhongGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;
    private JLabel lblStatus;

    public QuanLyLoaiPhongGUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(248, 250, 252));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        // --- Toolbar ---
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("QU\u1ea2N L\u00dd DANH M\u1ee4C LO\u1ea0I PH\u00d2NG");
        lblTitle.setFont(Util.FontUtil.getBold(20f));
        lblTitle.setForeground(new Color(15, 23, 42));
        
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlActions.setOpaque(false);
        
        btnAdd = styledButton("Th\u00eam Lo\u1ea1i", new Color(34, 197, 94));
        btnEdit = styledButton("S\u1eeda", new Color(59, 130, 246));
        btnDelete = styledButton("X\u00f3a", new Color(239, 68, 68));
        btnRefresh = styledButton("L\u00e0m M\u1edbi", new Color(71, 85, 105));
        
        pnlActions.add(btnRefresh);
        pnlActions.add(btnDelete);
        pnlActions.add(btnEdit);
        pnlActions.add(btnAdd);

        pnlToolbar.add(lblTitle, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        // --- Table ---
        String[] columns = {"M\u00e3 Lo\u1ea1i", "T\u00ean Lo\u1ea1i", "\u0110\u01a1n Gi\u00e1 (\u0111\u00e3)", "S\u1ee9c Ch\u1ee9a", "M\u00f4 T\u1ea3"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(50);
        table.setFont(Util.FontUtil.getRegular(14f));
        table.getTableHeader().setFont(Util.FontUtil.getBold(13f));
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));
        
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                if (!s) setBackground(r % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(226, 232, 240), 1));
        scroll.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        add(pnlToolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel("S\u1eb9n s\u00e0ng");
        lblStatus.setFont(Util.FontUtil.getRegular(13f));
        add(lblStatus, BorderLayout.SOUTH);

        setupEvents();
    }

    private void setupEvents() {
        btnRefresh.addActionListener(e -> refreshData());
        btnAdd.addActionListener(e -> showEditDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String id = (String) model.getValueAt(row, 0);
            new SwingWorker<LoaiPhong, Void>() {
                @Override protected LoaiPhong doInBackground() throws Exception {
                    return ClientContext.getLoaiPhongDAO().getAllLoaiPhong().stream().filter(lp -> lp.getMaLoaiPhong().equals(id)).findFirst().orElse(null);
                }
                @Override protected void done() {
                    try { showEditDialog(get()); } catch (Exception ex) {}
                }
            }.execute();
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String id = (String) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "X\u00e1c nh\u1eadn x\u00f3a lo\u1ea1i ph\u00f2ng: " + id + "?", "X\u00e1c nh\u1eadn", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception { return ClientContext.getLoaiPhongDAO().deleteLoaiPhong(id); }
                    @Override protected void done() { refreshData(); }
                }.execute();
            }
        });
    }

    public void refreshData() {
        new SwingWorker<List<LoaiPhong>, Void>() {
            @Override protected List<LoaiPhong> doInBackground() throws Exception {
                return ClientContext.getLoaiPhongDAO().getAllLoaiPhong();
            }
            @Override protected void done() {
                try {
                    List<LoaiPhong> list = get();
                    model.setRowCount(0);
                    java.text.NumberFormat fmt = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
                    for (LoaiPhong lp : list) {
                        model.addRow(new Object[]{lp.getMaLoaiPhong(), lp.getTenLoai(), fmt.format(lp.getDonGia()), lp.getSucChua(), lp.getMoTa()});
                    }
                    lblStatus.setText("T\u1ed5ng c\u1ed9ng: " + list.size() + " lo\u1ea1i ph\u00f2ng.");
                } catch (Exception e) {}
            }
        }.execute();
    }

    private void showEditDialog(LoaiPhong lp) {
        boolean isNew = lp == null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isNew ? "TH\u00caM LO\u1ea0I PH\u00d2NG" : "C\u1eacP NH\u1eacT", true);
        dlg.setSize(400, 500);
        dlg.setLocationRelativeTo(this);
        
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.gridx = 0; g.weightx = 1;

        JTextField txtMa = new JTextField(isNew ? "" : lp.getMaLoaiPhong());
        if (!isNew) txtMa.setEditable(false);
        JTextField txtTen = new JTextField(isNew ? "" : lp.getTenLoai());
        JTextField txtGia = new JTextField(isNew ? "0" : lp.getDonGia().toPlainString());
        JTextField txtSucChua = new JTextField(isNew ? "2" : String.valueOf(lp.getSucChua()));
        JTextArea txtMoTa = new JTextArea(isNew ? "" : lp.getMoTa());
        txtMoTa.setRows(3); txtMoTa.setBorder(new LineBorder(new Color(226, 232, 240)));

        addFormField(pnl, g, 0, "M\u00e3 lo\u1ea1i ph\u00f2ng:", txtMa);
        addFormField(pnl, g, 2, "T\u00ean lo\u1ea1i ph\u00f2ng:", txtTen);
        addFormField(pnl, g, 4, "\u0110\u01a1n gi\u00e1 (\u0111\u00e3/\u0111\u00eam):", txtGia);
        addFormField(pnl, g, 6, "S\u1ee9c ch\u1ee9a (ng\u01b0\u1eddi):", txtSucChua);
        addFormField(pnl, g, 8, "M\u00f4 t\u1ea3:", new JScrollPane(txtMoTa));

        JButton btnSave = styledButton(isNew ? "Th\u00eam M\u1edbi" : "C\u1eadp Nh\u1eadt", new Color(34, 197, 94));
        btnSave.addActionListener(e -> {
            try {
                LoaiPhong target = isNew ? new LoaiPhong() : lp;
                target.setMaLoaiPhong(txtMa.getText().trim());
                target.setTenLoai(txtTen.getText().trim());
                target.setDonGia(new BigDecimal(txtGia.getText().trim()));
                target.setSucChua(Integer.parseInt(txtSucChua.getText().trim()));
                target.setMoTa(txtMoTa.getText().trim());

                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception {
                        return isNew ? ClientContext.getLoaiPhongDAO().addLoaiPhong(target) : ClientContext.getLoaiPhongDAO().updateLoaiPhong(target);
                    }
                    @Override protected void done() {
                        try { if(get()){ dlg.dispose(); refreshData(); } } catch(Exception ex){}
                    }
                }.execute();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "L\u1ed7i d\u1eef li\u1ec7u!"); }
        });

        g.gridy = 10; g.insets = new Insets(20, 0, 0, 0);
        pnl.add(btnSave, g);
        dlg.add(pnl);
        dlg.setVisible(true);
    }

    private void addFormField(JPanel p, GridBagConstraints g, int row, String lbl, JComponent comp) {
        g.gridy = row; g.insets = new Insets(0, 0, 5, 0);
        JLabel l = new JLabel(lbl); l.setFont(Util.FontUtil.getBold(13f));
        p.add(l, g);
        g.gridy = row + 1; g.insets = new Insets(0, 0, 15, 0);
        comp.setPreferredSize(new Dimension(0, 38));
        if (comp instanceof JTextField) ((JTextField)comp).putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        p.add(comp, g);
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(Util.FontUtil.getBold(13f));
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return b;
    }
}
