package GUI.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import DAO.PhongDAO;

/**
 * Thành phần hiển thị thông tin Phong (Card View).
 * Hỗ trợ các thao tác nhanh qua chuột phải.
 */
public class RoomCard extends JPanel {
    private static final long serialVersionUID = 1L;
    
    private final Object[] roomData;
    private final PhongDAO phongDAO;
    private final Runnable refreshCallback;

    private Color baseColor;

    public RoomCard(Object[] roomData, PhongDAO phongDAO, Runnable refreshCallback) {
        this.roomData = roomData;
        this.phongDAO = phongDAO;
        this.refreshCallback = refreshCallback;
        
        String tenTrangThai = (String) roomData[2];
        this.baseColor = getColorForStatus(tenTrangThai);
        
        initComponents();
    }

    private void initComponents() {
        String maPhong = (String) roomData[0];
        String tenLoai = (String) roomData[1];
        String tenTrangThai = (String) roomData[2];

        this.setLayout(new BorderLayout(10, 10));
        this.setPreferredSize(new Dimension(190, 145));
        this.setBackground(baseColor);
        
        // Premium FlatLaf styling
        this.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, 
            "arc: 25; " + 
            "background: " + toHex(baseColor) + "; " +
            "hoverBackground: " + toHex(baseColor.brighter())
        );
        
        this.setBorder(new EmptyBorder(15, 15, 15, 15));
        this.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Phần đãầu: Mã phòng v\u00e0 biểu tượng trạng thái
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        
        JLabel lblId = new JLabel(maPhong);
        lblId.setFont(Util.FontUtil.getBold(24f));
        lblId.setForeground(Color.WHITE);
        pnlHeader.add(lblId, BorderLayout.WEST);
        
        JLabel lblIcon = new JLabel(getIconForStatus(tenTrangThai));
        lblIcon.setFont(Util.FontUtil.getRegular(20f));
        lblIcon.setForeground(new Color(255, 255, 255, 200));
        pnlHeader.add(lblIcon, BorderLayout.EAST);

        // Phần thân: Loại phòng
        JLabel lblType = new JLabel(tenLoai != null ? tenLoai.toUpperCase() : "PH\u00d2NG");
        lblType.setFont(Util.FontUtil.getBold(12f));
        lblType.setForeground(new Color(255, 255, 255, 220));

        // Phần chân: Thao tác nhanh
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlFooter.setOpaque(false);
        
        JButton btnAction = createQuickActionButton(tenTrangThai);
        if (btnAction != null) {
            pnlFooter.add(btnAction);
        } else {
            JLabel lblStatus = new JLabel(tenTrangThai);
            lblStatus.setFont(Util.FontUtil.getBold(13f));
            lblStatus.setForeground(Color.WHITE);
            pnlFooter.add(lblStatus);
        }

        this.add(pnlHeader, BorderLayout.NORTH);
        this.add(lblType, BorderLayout.CENTER);
        this.add(pnlFooter, BorderLayout.SOUTH);

        setupPopupMenu();
        setupHoverEffect();
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private String getIconForStatus(String status) {
        if (status == null) return "\u00f0\u0178\u008f\u00a8";
        String s = status.toLowerCase();
        if (s.contains("tr\u1ed1ng")) return "\u2728";
        if (s.contains("s\u1eed d\u1ee5ng")) return "\uD83D\uDD11";
        if (s.contains("d\u1ecdn")) return "\uD83E\uDDF9";
        if (s.contains("\u0111\u1eb7t")) return "\uD83D\uDCC5";
        if (s.contains("b\u1ea3o tr\u00ec")) return "\u00f0\u0178\u203a\u00a0\u00ef\u00b8\u008f";
        return "\u00f0\u0178\u008f\u00a8";
    }

    private void setupHoverEffect() {
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 3, true),
                    new EmptyBorder(12, 12, 12, 12)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setBorder(new EmptyBorder(15, 15, 15, 15));
            }
        });
    }

    private void setupPopupMenu() {
        JPopupMenu popupMenu = new JPopupMenu();
        popupMenu.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 10");
        
        JMenuItem itemBook = new JMenuItem("\u0110\u0103ng k\u00fd thu\u00ea ph\u00f2ng");
        JMenuItem itemCheckOut = new JMenuItem("Tr\u1ea3 ph\u00f2ng nhanh");
        JMenuItem itemDetail = new JMenuItem("Xem chi ti\u1ebft ph\u00f2ng");
        JMenuItem itemClean = new JMenuItem("\u0110\u00e3 d\u1ecdn d\u1eb9p xong");
        JMenuItem itemMaintenance = new JMenuItem("Chuy\u1ec3n sang B\u1ea3o Tr\u00ec");
        JMenuItem itemReady = new JMenuItem("S\u1eb5n s\u00e0ng \u0111\u00e3n kh\u00e1ch");

        String normStatus = (roomData[2] != null) ? ((String) roomData[2]).toLowerCase().trim() : "";

        if (normStatus.contains("tr\u1ed1ng")) {
            popupMenu.add(itemBook);
            popupMenu.add(itemMaintenance);
        } else if (normStatus.contains("s\u1eed d\u1ee5ng")) {
            popupMenu.add(itemCheckOut);
        } else if (normStatus.contains("d\u1ecdn")) {
            popupMenu.add(itemClean);
            popupMenu.add(itemMaintenance);
        } else if (normStatus.contains("b\u1ea3o tr\u00ec")) {
            popupMenu.add(itemReady);
        }
        
        popupMenu.addSeparator();
        popupMenu.add(itemDetail);

        itemClean.addActionListener(e -> updateRoomStatus("TRONG"));
        itemCheckOut.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof GUI.main.MainGUI) {
                ((GUI.main.MainGUI) window).showCard("HoaDon");
                JOptionPane.showMessageDialog(this, "Vui l\u00f2ng thanh to\u00e1n h\u00f3a \u0111\u01a1n cho ph\u00f2ng " + roomData[0] + " \u0111\u1ec3 ho\u00e0n t\u1ea5t tr\u1ea3 ph\u00f2ng.");
            }
        });
        itemMaintenance.addActionListener(e -> updateRoomStatus("BTRI"));
        itemReady.addActionListener(e -> updateRoomStatus("TRONG"));
        
        itemBook.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof GUI.main.MainGUI) {
                ((GUI.main.MainGUI) window).showCard("DatPhong");
            }
        });
        itemDetail.addActionListener(e -> JOptionPane.showMessageDialog(this, "Chi ti\u1ebft ph\u00f2ng " + roomData[0]));

        this.setComponentPopupMenu(popupMenu);
    }

    private void updateRoomStatus(String newStatusId) {
        String maPhong = (String) roomData[0];
        try {
            if (phongDAO.updatePhongTrangThai(maPhong, newStatusId)) {
                refreshCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Kh\u00f4ng th\u1ec3 c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) { 
            JOptionPane.showMessageDialog(this, "L\u1ed7i k\u1ebft n\u1ed1i Server", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Color getColorForStatus(String status) {
        if (status == null) return new Color(0x64748b);
        String s = status.toLowerCase();
        if (s.contains("tr\u1ed1ng")) return new Color(0x10B981); // Emerald
        if (s.contains("s\u1eed d\u1ee5ng")) return new Color(0xF43F5E); // Rose
        if (s.contains("d\u1ecdn")) return new Color(0xF59E0B); // Amber
        if (s.contains("\u0111\u1eb7t")) return new Color(0x3B82F6); // Blue
        if (s.contains("b\u1ea3o tr\u00ec")) return new Color(0x6B7280); // Gray
        return new Color(0x0EA5E9); // Sky
    }

    private JButton createQuickActionButton(String status) {
        if (status == null) return null;
        String s = status.toLowerCase();
        if (!s.contains("d\u1ecdn") && !s.contains("s\u1eed d\u1ee5ng")) return null;

        JButton btn = new JButton(s.contains("d\u1ecdn") ? "XONG" : "TR\u1ea2 PH\u00d2NG");
        btn.setFont(Util.FontUtil.getBold(11f));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        btn.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 12; hoverBackground: #ffffff33");
        
        if (s.contains("d\u1ecdn")) btn.addActionListener(e -> updateRoomStatus("TRONG"));
        if (s.contains("s\u1eed d\u1ee5ng")) btn.addActionListener(e -> updateRoomStatus("DD"));
        return btn;
    }
}
