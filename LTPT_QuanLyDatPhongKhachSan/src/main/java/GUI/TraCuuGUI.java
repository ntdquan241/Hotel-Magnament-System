package GUI;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;

public class TraCuuGUI extends JPanel {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtKeyword;
    private JCheckBox chkRooms, chkCustomers, chkInvoices, chkBookings;
    private JLabel lblResultCount;

    public TraCuuGUI(String role, String userId) {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(245, 248, 250));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initUI();
    }

    private void initUI() {
        // --- Header Section ---
        JPanel pnlHeader = new JPanel(new BorderLayout(25, 0));
        pnlHeader.setOpaque(false);
        
        JLabel lblTitle = new JLabel("TRA C\u1ee8U H\u1ec6 TH\u1ed0NG");
        lblTitle.setFont(Util.FontUtil.getBold(26f));
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        JPanel pnlSearchBox = new JPanel(new BorderLayout(12, 0));
        pnlSearchBox.setOpaque(false);
        
        txtKeyword = new JTextField();
        txtKeyword.setPreferredSize(new Dimension(500, 45));
        txtKeyword.setFont(Util.FontUtil.getRegular(15f));
        txtKeyword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "\uD83D\uDD0D Nh\u1eadp m\u00e3, t\u00ean kh\u00e1ch, s\u1ed1 \u0111i\u1ec7n tho\u1ea1i ho\u1eb7c m\u00e3 h\u00f3a \u0111\u01a1n...");
        txtKeyword.putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 2; outlineColor: #059669");
        
        JButton btnSearch = new JButton("T\u00ccM KI\u1ebeM");
        btnSearch.setBackground(new Color(5, 150, 105));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(Util.FontUtil.getBold(13f));
        btnSearch.setPreferredSize(new Dimension(130, 0));
        btnSearch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        pnlSearchBox.add(txtKeyword, BorderLayout.CENTER);
        pnlSearchBox.add(btnSearch, BorderLayout.EAST);
        pnlHeader.add(pnlSearchBox, BorderLayout.EAST);

        // --- Content Section (Split Sidebar & Table) ---
        JPanel pnlContent = new JPanel(new BorderLayout(25, 0));
        pnlContent.setOpaque(false);

        // Filters Sidebar
        JPanel pnlSidebar = new JPanel();
        pnlSidebar.setLayout(new BoxLayout(pnlSidebar, BoxLayout.Y_AXIS));
        pnlSidebar.setBackground(Color.WHITE);
        pnlSidebar.setPreferredSize(new Dimension(240, 0));
        pnlSidebar.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(230, 235, 240), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblFilter = new JLabel("DANH M\u1ee4C TRA C\u1ee8U");
        lblFilter.setFont(Util.FontUtil.getBold(11f));
        lblFilter.setForeground(new Color(100, 116, 139));
        pnlSidebar.add(lblFilter);
        pnlSidebar.add(Box.createVerticalStrut(20));

        chkRooms = createStyledCheckbox("Phong Kh\u00e1ch S\u1ea1n", true);
        chkCustomers = createStyledCheckbox("H\u1ed3 S\u01a1 Kh\u00e1ch H\u00e0ng", true);
        chkInvoices = createStyledCheckbox("L\u1ecbch S\u1eed H\u00f3a \u0110\u01a1n", true);
        chkBookings = createStyledCheckbox("Phi\u1ebfu \u0110\u1eb7t Phong", true);

        pnlSidebar.add(chkRooms); pnlSidebar.add(Box.createVerticalStrut(12));
        pnlSidebar.add(chkCustomers); pnlSidebar.add(Box.createVerticalStrut(12));
        pnlSidebar.add(chkInvoices); pnlSidebar.add(Box.createVerticalStrut(12));
        pnlSidebar.add(chkBookings);

        pnlContent.add(pnlSidebar, BorderLayout.WEST);

        // Table Area
        JPanel pnlTableContainer = new JPanel(new BorderLayout(0, 15));
        pnlTableContainer.setOpaque(false);

        lblResultCount = new JLabel("Nh\u1eadp t\u1eeb kh\u00f3a \u0111\u1ec3 b\u1eaft \u0111\u1ea7u t\u00ecm ki\u1ebfm d\u1eef li\u1ec7u...");
        lblResultCount.setFont(Util.FontUtil.getRegular(13f));
        lblResultCount.setForeground(new Color(100, 116, 139));
        pnlTableContainer.add(lblResultCount, BorderLayout.NORTH);

        String[] cols = {"LO\u1ea0I", "M\u00c3 \u0110\u1ed0I T\u01af\u1ee2NG", "TH\u00d4NG TIN CH\u00cdNH", "NG\u00c0Y BI\u1ebeN \u0110\u1ed8NG", "TR\u1ea0NG TH\u00c1I"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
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
                if (col == 0 || col == 4) return buildBadgeRenderer(val != null ? val.toString() : "", col == 0);
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBorder(new EmptyBorder(0, 15, 0, 15));
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                return this;
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        handleDoubleClickNavigation(row);
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new javax.swing.border.LineBorder(new Color(226, 232, 240), 1));
        pnlTableContainer.add(scroll, BorderLayout.CENTER);

        pnlContent.add(pnlTableContainer, BorderLayout.CENTER);

        add(pnlHeader, BorderLayout.NORTH);
        add(pnlContent, BorderLayout.CENTER);
        
        btnSearch.addActionListener(e -> performSearch());
        
        // Live search listener
        txtKeyword.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { performSearch(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { performSearch(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { performSearch(); }
        });

        // Initial load
        SwingUtilities.invokeLater(this::performSearch);
    }

    private void handleDoubleClickNavigation(int row) {
        String type = model.getValueAt(row, 0).toString();
        Window window = SwingUtilities.getWindowAncestor(this);
        if (!(window instanceof GUI.main.MainGUI)) return;
        GUI.main.MainGUI main = (GUI.main.MainGUI) window;

        if (type.contains("Phong")) main.showCard("QL So Do Phong");
        else if (type.contains("Kh\u00e1ch")) main.showCard("QL Kh\u00e1ch Hang");
        else if (type.contains("H\u00f3a \u0110\u01a1n")) main.showCard("HoaDon");
        else if (type.contains("Phi\u1ebfu \u0110\u1eb7t")) main.showCard("DatPhong");
    }

    private JPanel buildBadgeRenderer(String text, boolean isType) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        p.setOpaque(true);
        p.setBackground(Color.WHITE);

        JLabel badge = new JLabel(text.toUpperCase());
        badge.setFont(Util.FontUtil.getBold(10f));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        // FlatLaf Label doesn't support 'arc' style directly like this in some versions.
        // Using client property for rounded corners if possible, otherwise skip to avoid error.
        badge.putClientProperty("FlatLaf.style", "background: #00000000"); // Dummy to avoid previous errors if any

        if (isType) {
            badge.setBackground(new Color(241, 245, 249));
            badge.setForeground(new Color(71, 85, 105));
        } else {
            if (text.contains("Tr\u1ed1ng") || text.contains("Th\u00e0nh c\u00f4ng") || text.contains("\u0110\u00e3 thanh to\u00e1n")) {
                badge.setBackground(new Color(220, 252, 231));
                badge.setForeground(new Color(21, 128, 61));
            } else if (text.contains("S\u1eed d\u1ee5ng") || text.contains("Ch\u01b0a thanh to\u00e1n") || text.contains("\u0110ang ch\u1edd")) {
                badge.setBackground(new Color(254, 243, 199));
                badge.setForeground(new Color(180, 83, 9));
            } else {
                badge.setBackground(new Color(243, 244, 246));
                badge.setForeground(new Color(107, 114, 128));
            }
        }

        p.add(badge);
        return p;
    }

    private JCheckBox createStyledCheckbox(String text, boolean selected) {
        JCheckBox chk = new JCheckBox(text, selected);
        chk.setOpaque(false);
        chk.setFont(Util.FontUtil.getRegular(14f));
        chk.setForeground(new Color(51, 65, 85));
        chk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return chk;
    }

    private void performSearch() {
        String keyword = txtKeyword.getText().trim();

        lblResultCount.setText("\u00e2\u0161\u00a1 H\u1ec7 th\u1ed1ng \u0111ang truy v\u1ea5n d\u1eef li\u1ec7u to\u00e0n c\u1ee5c...");
        
        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> raw = ClientContext.getTraCuuDAO().globalSearch(keyword);
                return raw.stream().filter(row -> {
                    String type = (String) row[0];
                    if (type.contains("Phong") && !chkRooms.isSelected()) return false;
                    if (type.contains("Kh\u00e1ch") && !chkCustomers.isSelected()) return false;
                    if (type.contains("H\u00f3a \u0110\u01a1n") && !chkInvoices.isSelected()) return false;
                    if (type.contains("Phi\u1ebfu \u0110\u1eb7t") && !chkBookings.isSelected()) return false;
                    return true;
                }).collect(java.util.stream.Collectors.toList());
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> results = get();
                    model.setRowCount(0);
                    for (Object[] row : results) model.addRow(row);
                    if (keyword.isEmpty()) {
                        lblResultCount.setText("Hi\u1ec3n th\u1ecb t\u1ea5t c\u1ea3: T\u00ecm th\u1ea5y " + results.size() + " \u0111\u1ed1i t\u01b0\u1ee3ng.");
                    } else {
                        lblResultCount.setText("K\u1ebft qu\u1ea3: T\u00ecm th\u1ea5y " + results.size() + " \u0111\u1ed1i t\u01b0\u1ee3ng ph\u00f9 h\u1ee3p v\u1edbi '" + keyword + "'");
                    }
                } catch (Exception e) {
                    lblResultCount.setText("\u00e2\u009d\u0152 L\u1ed7i truy v\u1ea5n: " + e.getMessage());
                }
            }
        }.execute();
    }
}
