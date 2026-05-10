package GUI;

import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Entity.Phong;
import Entity.LoaiPhong;

public class QuanLyPhongGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;
    private JComboBox<String> cbFilterLoai;

    public QuanLyPhongGUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(248, 250, 252));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("QU\u1ea2N L\u00dd DANH M\u1ee4C PH\u00d2NG (ASSETS)");
        lblTitle.setFont(Util.FontUtil.getBold(20f));
        
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlActions.setOpaque(false);
        
        cbFilterLoai = new JComboBox<>();
        cbFilterLoai.addItem("T\u1ea5t c\u1ea3 lo\u1ea1i");
        cbFilterLoai.setPreferredSize(new Dimension(150, 38));
        cbFilterLoai.addActionListener(e -> refreshData());

        btnAdd = styledButton("Th\u00eam Ph\u00f2ng", new Color(34, 197, 94));
        btnEdit = styledButton("S\u1eeda", new Color(59, 130, 246));
        btnDelete = styledButton("X\u00f3a", new Color(239, 68, 68));
        btnRefresh = styledButton("L\u00e0m M\u1edbi", new Color(71, 85, 105));
        
        pnlActions.add(new JLabel("L\u1ecdc:"));
        pnlActions.add(cbFilterLoai);
        pnlActions.add(btnRefresh);
        pnlActions.add(btnDelete);
        pnlActions.add(btnEdit);
        pnlActions.add(btnAdd);

        pnlToolbar.add(lblTitle, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        String[] columns = {"M\u00e3 Ph\u00f2ng", "Lo\u1ea1i Ph\u00f2ng", "T\u1ea7ng", "S\u1ee9c Ch\u1ee9a", "\u0110\u01a1n Gi\u00e1 (\u0111\u00e3)", "Tr\u1ea1ng Th\u00e1i", "M\u00f4 T\u1ea3"};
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

        setupEvents();
        loadLoaiPhongToCombo();
    }

    private void loadLoaiPhongToCombo() {
        new SwingWorker<List<LoaiPhong>, Void>() {
            @Override protected List<LoaiPhong> doInBackground() throws Exception { return ClientContext.getLoaiPhongDAO().getAllLoaiPhong(); }
            @Override protected void done() {
                try {
                    List<LoaiPhong> list = get();
                    for (LoaiPhong lp : list) cbFilterLoai.addItem(lp.getTenLoai());
                } catch (Exception e) {}
            }
        }.execute();
    }

    private void setupEvents() {
        btnRefresh.addActionListener(e -> refreshData());
        btnAdd.addActionListener(e -> showEditDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String id = (String) model.getValueAt(row, 0);
            new SwingWorker<Phong, Void>() {
                @Override protected Phong doInBackground() throws Exception { return ClientContext.getPhongDAO().getPhongById(id); }
                @Override protected void done() { try { showEditDialog(get()); } catch(Exception ex){} }
            }.execute();
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String id = (String) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "X\u00e1c nh\u1eadn x\u00f3a ph\u00f2ng: " + id + "?", "X\u00e1c nh\u1eadn", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception { return ClientContext.getPhongDAO().deletePhong(id); }
                    @Override protected void done() { refreshData(); }
                }.execute();
            }
        });
    }

    public void refreshData() {
        new SwingWorker<List<Phong>, Void>() {
            @Override protected List<Phong> doInBackground() throws Exception { return ClientContext.getPhongDAO().getAllPhong(); }
            @Override protected void done() {
                try {
                    List<Phong> list = get();
                    String filter = cbFilterLoai.getSelectedItem().toString();
                    model.setRowCount(0);
                    java.text.NumberFormat fmt = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
                    for (Phong p : list) {
                        // Client-side filtering for simplicity, or move to DAO if list is huge
                        if (!filter.equals("T\u1ea5t c\u1ea3 lo\u1ea1i")) {
                            // Logic to get LoaiPhong name from ID
                        }
                        model.addRow(new Object[]{p.getMaPhong(), p.getMaLoaiPhong(), p.getTang(), p.getSucChua(), fmt.format(p.getGiaTienMotDem()), p.getMaTrangThai(), p.getMoTa()});
                    }
                } catch (Exception e) {}
            }
        }.execute();
    }

    private void showEditDialog(Phong p) {
        boolean isNew = p == null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isNew ? "TH\u00caM PH\u00d2NG M\u1edaI" : "C\u1eacP NH\u1eacT PH\u00d2NG", true);
        dlg.setSize(500, 600);
        dlg.setLocationRelativeTo(this);
        
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.gridx = 0; g.weightx = 1;

        JTextField txtMa = new JTextField(isNew ? "" : p.getMaPhong());
        if (!isNew) txtMa.setEditable(false);
        
        JComboBox<String> cbLoai = new JComboBox<>();
        JTextField txtTang = new JTextField(isNew ? "1" : String.valueOf(p.getTang()));
        JTextField txtSucChua = new JTextField(isNew ? "2" : String.valueOf(p.getSucChua()));
        JTextField txtGia = new JTextField(isNew ? "0" : p.getGiaTienMotDem().toPlainString());
        JTextArea txtMoTa = new JTextArea(isNew ? "" : p.getMoTa());
        txtMoTa.setRows(3); txtMoTa.setBorder(new LineBorder(new Color(226, 232, 240)));

        new SwingWorker<List<LoaiPhong>, Void>() {
            @Override protected List<LoaiPhong> doInBackground() throws Exception { return ClientContext.getLoaiPhongDAO().getAllLoaiPhong(); }
            @Override protected void done() {
                try {
                    List<LoaiPhong> list = get();
                    for (LoaiPhong lp : list) cbLoai.addItem(lp.getMaLoaiPhong() + " - " + lp.getTenLoai());
                    if (!isNew) {
                        for (int i=0; i<cbLoai.getItemCount(); i++) if (cbLoai.getItemAt(i).startsWith(p.getMaLoaiPhong())) { cbLoai.setSelectedIndex(i); break; }
                    }
                } catch (Exception e) {}
            }
        }.execute();

        addFormField(pnl, g, 0, "M\u00e3 ph\u00f2ng:", txtMa);
        addFormField(pnl, g, 2, "Lo\u1ea1i ph\u00f2ng:", cbLoai);
        addFormField(pnl, g, 4, "T\u1ea7ng:", txtTang);
        addFormField(pnl, g, 6, "S\u1ee9c ch\u1ee9a:", txtSucChua);
        addFormField(pnl, g, 8, "\u0110\u01a1n gi\u00e1 (\u0111\u00e3/\u0111\u00eam):", txtGia);
        addFormField(pnl, g, 10, "M\u00f4 t\u1ea3:", new JScrollPane(txtMoTa));

        JButton btnSave = styledButton(isNew ? "Th\u00eam M\u1edbi" : "L\u01b0u Thay \u0110\u1ed5i", new Color(34, 197, 94));
        btnSave.addActionListener(e -> {
            try {
                Phong target = isNew ? new Phong() : p;
                target.setMaPhong(txtMa.getText().trim());
                target.setMaLoaiPhong(cbLoai.getSelectedItem().toString().split(" - ")[0]);
                target.setTang(Integer.parseInt(txtTang.getText().trim()));
                target.setSucChua(Integer.parseInt(txtSucChua.getText().trim()));
                target.setGiaTienMotDem(new BigDecimal(txtGia.getText().trim()));
                target.setMoTa(txtMoTa.getText().trim());
                if (isNew) target.setMaTrangThai("TRONG");

                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception {
                        return isNew ? ClientContext.getPhongDAO().addPhong(target) : ClientContext.getPhongDAO().updatePhong(target.getMaPhong(), target.getMaLoaiPhong(), target.getGiaTienMotDem(), target.getSucChua(), target.getMoTa(), target.getTang());
                    }
                    @Override protected void done() {
                        try { if(get()){ dlg.dispose(); refreshData(); } } catch(Exception ex){}
                    }
                }.execute();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "L\u1ed7i nh\u1eadp li\u1ec7u!"); }
        });

        g.gridy = 12; g.insets = new Insets(20, 0, 0, 0);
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
