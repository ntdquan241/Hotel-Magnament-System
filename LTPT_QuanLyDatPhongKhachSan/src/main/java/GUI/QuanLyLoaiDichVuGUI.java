package GUI;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Entity.LoaiDichVu;

public class QuanLyLoaiDichVuGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;
    private JLabel lblStatus;

    public QuanLyLoaiDichVuGUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(248, 250, 252));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
        refreshData();
    }

    private void initUI() {
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        pnlToolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("QU\u1ea2N L\u00dd DANH M\u1ee4C LO\u1ea0I D\u1ecaCH V\u1ee4");
        lblTitle.setFont(Util.FontUtil.getBold(20f));
        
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

        String[] columns = {"M\u00e3 Lo\u1ea1i DV", "T\u00ean Lo\u1ea1i D\u1ecbch V\u1ee4"};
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
            String name = (String) model.getValueAt(row, 1);
            LoaiDichVu ldv = new LoaiDichVu();
            ldv.setMaLoaiDV(id); ldv.setTenLoaiDV(name);
            showEditDialog(ldv);
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            String id = (String) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "X\u00e1c nh\u1eadn x\u00f3a lo\u1ea1i d\u1ecbch v\u1ee5: " + id + "?", "X\u00e1c nh\u1eadn", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception { return ClientContext.getLoaiDichVuDAO().deleteLoaiDichVu(id); }
                    @Override protected void done() { refreshData(); }
                }.execute();
            }
        });
    }

    public void refreshData() {
        new SwingWorker<List<LoaiDichVu>, Void>() {
            @Override protected List<LoaiDichVu> doInBackground() throws Exception {
                return ClientContext.getLoaiDichVuDAO().getAllLoaiDichVu();
            }
            @Override protected void done() {
                try {
                    List<LoaiDichVu> list = get();
                    model.setRowCount(0);
                    for (LoaiDichVu ldv : list) {
                        model.addRow(new Object[]{ldv.getMaLoaiDV(), ldv.getTenLoaiDV()});
                    }
                    lblStatus.setText("T\u1ed5ng c\u1ed9ng: " + list.size() + " lo\u1ea1i d\u1ecbch v\u1ee5.");
                } catch (Exception e) {}
            }
        }.execute();
    }

    private void showEditDialog(LoaiDichVu ldv) {
        boolean isNew = ldv == null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isNew ? "TH\u00caM LO\u1ea0I D\u1ecaCH V\u1ee4" : "C\u1eacP NH\u1eacT", true);
        dlg.setSize(400, 350);
        dlg.setLocationRelativeTo(this);
        
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.gridx = 0; g.weightx = 1;

        JTextField txtMa = new JTextField(isNew ? "" : ldv.getMaLoaiDV());
        if (!isNew) txtMa.setEditable(false);
        JTextField txtTen = new JTextField(isNew ? "" : ldv.getTenLoaiDV());

        addFormField(pnl, g, 0, "M\u00e3 lo\u1ea1i d\u1ecbch v\u1ee5:", txtMa);
        addFormField(pnl, g, 2, "T\u00ean lo\u1ea1i d\u1ecbch v\u1ee5:", txtTen);

        JButton btnSave = styledButton(isNew ? "Th\u00eam M\u1edbi" : "C\u1eadp Nh\u1eadt", new Color(34, 197, 94));
        btnSave.addActionListener(e -> {
            try {
                LoaiDichVu target = isNew ? new LoaiDichVu() : ldv;
                target.setMaLoaiDV(txtMa.getText().trim());
                target.setTenLoaiDV(txtTen.getText().trim());

                new SwingWorker<Boolean, Void>() {
                    @Override protected Boolean doInBackground() throws Exception {
                        return isNew ? ClientContext.getLoaiDichVuDAO().addLoaiDichVu(target) : ClientContext.getLoaiDichVuDAO().updateLoaiDichVu(target);
                    }
                    @Override protected void done() {
                        try { if(get()){ dlg.dispose(); refreshData(); } } catch(Exception ex){}
                    }
                }.execute();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "L\u1ed7i d\u1eef li\u1ec7u!"); }
        });

        g.gridy = 4; g.insets = new Insets(20, 0, 0, 0);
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
