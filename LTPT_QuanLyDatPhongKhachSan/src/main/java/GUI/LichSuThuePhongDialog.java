package GUI;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import Util.ClientContext;
import Entity.HoaDon;
import GUI.dialogs.ChiTietHoaDonDialog;

public class LichSuThuePhongDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private JTable table;
    private DefaultTableModel model;
    private String maKH;
    private DecimalFormat df = new DecimalFormat("#,### \u20AB"); 
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public LichSuThuePhongDialog(Frame owner, String maKH, String tenKH) {
        super(owner, "L\u1ecbch S\u1eed Thu\u00ea Ph\u00f2ng - " + tenKH, true);
        this.maKH = maKH;

        setSize(950, 650);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        pnlHeader.putClientProperty(FlatClientProperties.STYLE, "background: $Panel.background");

        JLabel lblTitle = new JLabel("L\u1ecaCH S\u1eec GIAO D\u1ecaCH");
        lblTitle.setFont(Util.FontUtil.getBold(22f));
        lblTitle.setForeground(UIManager.getColor("Label.foreground"));
        pnlHeader.add(lblTitle);

        add(pnlHeader, BorderLayout.NORTH);

        String[] headers = {"M\u00e3 H\u0110", "Ng\u00e0y L\u1eadp", "Nh\u00e2n Vi\u00ean", "T\u1ed5ng Ti\u1ec1n", "Tr\u1ea1ng Th\u00e1i"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(45);
        table.setFont(Util.FontUtil.getRegular(15f));
        table.getTableHeader().setFont(Util.FontUtil.getBold(15f));
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    xemChiTietHoaDon(owner);
                }
            }
        });
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); 
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); 
        
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                l.setHorizontalAlignment(CENTER);
                
                String status = (value != null) ? value.toString() : "";
                boolean isDark = FlatLaf.isLafDark();
                
                if ("DA_THANH_TOAN".equals(status) || "\u0110\u00e3 thanh to\u00e1n".equalsIgnoreCase(status)) {
                    l.setForeground(isDark ? new Color(74, 222, 128) : new Color(22, 163, 74)); 
                    l.setText("\u0110\u00e3 thanh to\u00e1n");
                } else {
                    l.setForeground(isDark ? new Color(248, 113, 113) : new Color(220, 38, 38)); 
                    l.setText("Ch\u01b0a thanh to\u00e1n");
                }
                
                if (isSelected) l.setForeground(table.getSelectionForeground());
                return l;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        
        add(scroll, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        
        JButton btnDetail = new JButton("Xem Chi Ti\u1ebft");
        btnDetail.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: $Component.accentColor; foreground: #FFFFFF");
        btnDetail.addActionListener(e -> xemChiTietHoaDon(owner));

        JButton btnClose = new JButton("\u0110\u00f3ng");
        btnClose.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        btnClose.addActionListener(e -> dispose());

        pnlFooter.add(btnClose);
        pnlFooter.add(btnDetail);
        add(pnlFooter, BorderLayout.SOUTH);

        refreshData();
    }

    private void refreshData() {
        new SwingWorker<List<HoaDon>, Void>() {
            @Override
            protected List<HoaDon> doInBackground() throws Exception {
                return ClientContext.getHoaDonDAO().getListHoaDonByMaKH(maKH);
            }

            @Override
            protected void done() {
                try {
                    List<HoaDon> list = get();
                    model.setRowCount(0);
                    for (HoaDon hd : list) {
                        model.addRow(new Object[]{
                            hd.getMaHD(),
                            hd.getNgayLap() != null ? hd.getNgayLap().format(dtf) : "",
                            hd.getMaNV(),
                            df.format(hd.getTongTien()),
                            hd.getTrangThai()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "L\u1ed7i khi t\u1ea3i l\u1ecbch s\u1eed giao d\u1ecbch!");
                }
            }
        }.execute();
    }

    private void xemChiTietHoaDon(Frame owner) {
        int row = table.getSelectedRow();
        if (row != -1) {
            String maHD = (String) model.getValueAt(row, 0);
            new ChiTietHoaDonDialog(maHD, owner).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Vui l\u00f2ng ch\u1ecdn h\u00f3a \u0111\u01a1n \u0111\u1ec3 xem!");
        }
    }
}
