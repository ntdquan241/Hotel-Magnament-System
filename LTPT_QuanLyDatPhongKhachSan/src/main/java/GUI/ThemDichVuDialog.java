package GUI;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import Entity.DichVu;
import Entity.ChiTietDichVu;
import Util.ClientContext;

public class ThemDichVuDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JButton btnAdd, btnClose;
    private String maHD;
    private List<DichVu> allDichVu;

    public ThemDichVuDialog(String maHD, Frame owner) {
        super(owner, "Th\u00eam D\u1ecbch V\u1ee5 v\u00e0o H\u00f3a \u0110\u01a1n: " + maHD, true);
        this.maHD = maHD;

        setSize(750, 550);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlSearch.setBorder(new EmptyBorder(10, 10, 10, 10));
        txtSearch = new JTextField(25);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nh\u1eadp t\u00ean d\u1ecbch v\u1ee5 \u0111\u1ec3 t\u00ecm...");
        pnlSearch.add(new JLabel("T\u00ecm ki\u1ebfm:"));
        pnlSearch.add(txtSearch);
        add(pnlSearch, BorderLayout.NORTH);

        String[] headers = {"M\u00e3 DV", "T\u00ean D\u1ecbch V\u1ee5", "\u0110\u01a1n Gi\u00e1", "\u0110\u01a1n V\u1ecb T\u00ednh", "Lo\u1ea1i"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(Util.FontUtil.getRegular(14f));
        table.getTableHeader().setFont(Util.FontUtil.getBold(14f));
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    thucHienThemDichVu();
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        btnAdd = new JButton("Th\u00eam D\u1ecbch V\u1ee5");
        btnAdd.putClientProperty(FlatClientProperties.STYLE, "background: #16a34a; foreground: #ffffff; font: bold 14");
        
        btnClose = new JButton("\u0110\u00f3ng");
        btnClose.putClientProperty(FlatClientProperties.STYLE, "font: 14");
        
        pnlBottom.add(btnAdd);
        pnlBottom.add(btnClose);
        add(pnlBottom, BorderLayout.SOUTH);

        setupEvents();
        loadDichVu();
    }

    private void setupEvents() {
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                filterTable();
            }
        });

        btnAdd.addActionListener(e -> thucHienThemDichVu());
        btnClose.addActionListener(e -> dispose());
    }

    private void thucHienThemDichVu() {
        int row = table.getSelectedRow();
        if (row != -1) {
            String maDV = (String) table.getValueAt(row, 0);
            String input = JOptionPane.showInputDialog(this, "Nh\u1eadp s\u1ed1 l\u01b0\u1ee3ng:", "1");
            if (input != null && !input.trim().isEmpty()) {
                try {
                    int sl = Integer.parseInt(input.trim());
                    if (sl <= 0) throw new NumberFormatException();
                    addDichVuToInvoice(maDV, sl);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "S\u1ed1 l\u01b0\u1ee3ng ph\u1ea3i l\u00e0 s\u1ed1 nguy\u00ean d\u01b0\u01a1ng!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui l\u00f2ng ch\u1ecdn d\u1ecbch v\u1ee5!", "Th\u00f4ng b\u00e1o", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadDichVu() {
        new SwingWorker<List<DichVu>, Void>() {
            @Override protected List<DichVu> doInBackground() throws Exception {
                return ClientContext.getDichVuDAO().getAllActiveDichVu();
            }
            @Override protected void done() {
                try {
                    allDichVu = get();
                    renderTable(allDichVu);
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    private void renderTable(List<DichVu> list) {
        model.setRowCount(0);
        for (DichVu dv : list) {
            model.addRow(new Object[]{
                dv.getMaDV(),
                dv.getTenDV(),
                dv.getDonGia(),
                "C\u00e1i",
                dv.getMaLoaiDV()
            });
        }
    }

    private void filterTable() {
        String key = txtSearch.getText().toLowerCase().trim();
        List<DichVu> filtered = new ArrayList<>();
        for (DichVu dv : allDichVu) {
            if (dv.getTenDV().toLowerCase().contains(key) || dv.getMaDV().toLowerCase().contains(key)) {
                filtered.add(dv);
            }
        }
        renderTable(filtered);
    }

    private void addDichVuToInvoice(String maDV, int sl) {
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                ChiTietDichVu ctdv = new ChiTietDichVu();
                ctdv.setMaHD(maHD);
                ctdv.setMaDV(maDV);
                ctdv.setSoLuong(sl);
                return ClientContext.getChiTietDichVuDAO().add(ctdv);
            }
            @Override protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ThemDichVuDialog.this, "\u0110\u00e3 th\u00eam d\u1ecbch v\u1ee5 v\u00e0o h\u00f3a \u0111\u01a1n!");
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(ThemDichVuDialog.this, "Th\u00eam th\u1ea5t b\u1ea1i!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }
}
