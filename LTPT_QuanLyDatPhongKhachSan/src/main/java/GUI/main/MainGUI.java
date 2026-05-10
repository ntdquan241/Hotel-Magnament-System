package GUI.main;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.MediaTracker;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JLayeredPane;


import Entity.NhanVien;
import Util.HelpContent;
import GUI.*;

public class MainGUI extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(MainGUI.class.getName());


	private static final Color COLOR_PRIMARY_GREEN = new Color(0x0BB783);
	private static final Color COLOR_LOGOUT_BG = new Color(0xDC3545);
	private static final Color COLOR_LOGOUT_HOVER = new Color(0xB02A37);
	private static final Color COLOR_LOGOUT_TEXT = Color.WHITE;

	private static final Font FONT_SIDEBAR_ITEM = Util.FontUtil.getRegular(16f);
	private static final Font FONT_SIDEBAR_ITEM_BOLD = Util.FontUtil.getBold(16f);
	private static final Font FONT_SIDEBAR_SUBITEM = Util.FontUtil.getRegular(15f);
	private static final Font FONT_SIDEBAR_SUBITEM_BOLD = Util.FontUtil.getBold(15f);
	private static final Font FONT_LOGO_TEXT = Util.FontUtil.getBold(20f);
	private static final Font FONT_TOPBAR_TITLE = Util.FontUtil.getBold(20f);
	private static final Font FONT_USER_NAME = Util.FontUtil.getBold(15f);
	private static final Font FONT_USER_ROLE = Util.FontUtil.getRegular(13f);
	private static final Font FONT_CLOCK = Util.FontUtil.getRegular(15f);
	private static final Font FONT_ARROW = Util.FontUtil.getRegular(18f);
	
	private static final int SIDEBAR_EXPANDED_WIDTH = 280;
	private static final int SIDEBAR_COLLAPSED_WIDTH = 80;
	private static final int SIDEBAR_ICON_SIZE = 26;
	private static final int SIDEBAR_PADDING_VERTICAL = 10;
	private static final int SIDEBAR_PADDING_HORIZONTAL = 15;
	private static final int SIDEBAR_ICON_TEXT_GAP = 15;
	private static final int SIDEBAR_ITEM_VERTICAL_GAP = 4;
	private static final int TOPBAR_HEIGHT = 60;

	private JPanel sidebar;
	private CardLayout mainCardLayout;
	private JPanel mainContent;
	private JButton activeButton = null;
	private boolean isSidebarExpanded = true;
	private boolean isNightMode = false;
	private boolean isFullScreen = false;
	private JPanel contentWrapper;
	private JPanel logoPanel;
	private JLabel logoIcon;
	private JLabel logoText;
	private JLabel topBarTitleLabel;
	private JLabel userInfoNameLabel;
	private JLabel userInfoRoleLabel;
	private JLabel userInfoMaNVLabel;
	private JLabel userAvatarLabel;
	private JLabel clockLabel;
	private Timer clockLabelTimer;
	private Timer autoRefreshTimer;

	private JButton toggleButton;
	private JScrollPane sidebarScrollPane;
	private JButton btnDangXuat;
	private final Map<AbstractButton, Icon> buttonIconMap = new HashMap<>();
	private final Map<AbstractButton, Icon> buttonActiveIconMap = new HashMap<>();
	private final Map<String, JButton> cardButtonMap = new HashMap<>();
	private final Map<Component, String> originalTextMap = new HashMap<>();
	private final Map<JButton, JPanel> subMenuPanels = new HashMap<>();
	private final Map<String, JPanel> panelCache = new HashMap<>();
	private DashboardGUI dashboardPanel;
	private NhanVien loggedInUser;
	private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
	private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
	private JPanel menuPanel;
	
    // Menu Items cần thay đổi text
	private JMenuItem nightModeMenuItem;
    private JMenuItem fullscreenMenuItem;
	
    private String currentUserRole;
    private String currentUserId;
    private JPopupMenu aiPopup;


	public MainGUI(NhanVien user) {
		this.loggedInUser = user;
		
        if (user != null) {
            this.currentUserRole = user.getMaLoaiNhanVien();
            this.currentUserId = user.getMaNV();
        } else {
            this.currentUserRole = "LT";
            this.currentUserId = "";
        }
		
		setTitle("Kh\u00e1ch S\u1ea1n Gia Minh - B\u1ea3ng \u0110i\u1ec1u Khi\u1ec3n");
		setMinimumSize(new Dimension(1200, 800)); // Tránh bị tràn trên màn hình nhỏ 
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());
		try { UIManager.setLookAndFeel( new FlatLightLaf() ); } catch( Exception ex ) { }
		
		createSidebar();
		createMainContentArea();
		add(sidebar, BorderLayout.WEST);
		add(contentWrapper, BorderLayout.CENTER);
		
		updateSidebarComponentsUIState();
		startClock();
		startAutoRefresh();
        initKeyboardShortcuts();
        initAIAssistant();
		showCard("Dashboard");
		
		
		
	}

    private void initAIAssistant() {
        JButton btnAI = new JButton("\ud83e\udd16 AI");
        btnAI.setFont(Util.FontUtil.getBold(14f));
        btnAI.setBackground(new Color(59, 130, 246));
        btnAI.setForeground(Color.WHITE);
        btnAI.setFocusPainted(false);
        btnAI.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAI.putClientProperty(FlatClientProperties.STYLE, "arc: 999");
        
        aiPopup = new JPopupMenu();
        aiPopup.setBorder(BorderFactory.createEmptyBorder());
        aiPopup.add(new GUI.components.AIAssistantPanel());

        btnAI.addActionListener(e -> {
            aiPopup.show(btnAI, -300, -550);
        });

        JPanel floatPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        floatPanel.setOpaque(false);
        floatPanel.add(btnAI);
        
        this.getLayeredPane().add(floatPanel, JLayeredPane.PALETTE_LAYER);
        floatPanel.setBounds(getWidth() - 160, getHeight() - 110, 140, 90);
        
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                floatPanel.setBounds(getWidth() - 160, getHeight() - 110, 140, 90);
            }
        });
    }

    public NhanVien getLoggedInUser() {

        return this.loggedInUser;
    }

    private void initKeyboardShortcuts() {
        JRootPane rootPane = this.getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "help");
        actionMap.put("help", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openUserManual();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refresh");
        actionMap.put("refresh", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRefresh();
            }
        });

        // C6: Global Search (Ctrl+K)
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_DOWN_MASK), "globalSearch");
        actionMap.put("globalSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showGlobalSearch();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "logout");
        actionMap.put("logout", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                xuLyDangXuat();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_B, InputEvent.CTRL_DOWN_MASK), "toggleSidebar");
        actionMap.put("toggleSidebar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleSidebar();
            }
        });
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "fullscreen");
        actionMap.put("fullscreen", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleFullScreen();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "quickBooking");
        actionMap.put("quickBooking", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard("DatPhong");
            }
        });

        setupNavShortcut(inputMap, actionMap, KeyEvent.VK_1, "Dashboard");
        setupNavShortcut(inputMap, actionMap, KeyEvent.VK_2, "QL So Do Phong");
        setupNavShortcut(inputMap, actionMap, KeyEvent.VK_3, "DatPhong");
        setupNavShortcut(inputMap, actionMap, KeyEvent.VK_4, "HoaDon");
        setupNavShortcut(inputMap, actionMap, KeyEvent.VK_5, "QL Kh\u00e1ch Hang");

        if (!"LT".equalsIgnoreCase(currentUserRole)) {
            setupNavShortcut(inputMap, actionMap, KeyEvent.VK_6, "QL Nhan Vien");
            setupNavShortcut(inputMap, actionMap, KeyEvent.VK_7, "ThongKe");

            inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "nav_TraCuu");
            actionMap.put("nav_TraCuu", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    showCard("TraCuu");
                }
            });
        }
    }

    private void showGlobalSearch() {
        String query = JOptionPane.showInputDialog(this, "T\u00ecm ki\u1ebfm to\u00e0n c\u1ee5c (Kh\u00e1ch h\u00e0ng, Ph\u00f2ng, H\u00f3a \u0111\u01a1n...):", "Global Search", JOptionPane.QUESTION_MESSAGE);
        if (query != null && !query.trim().isEmpty()) {
            query = query.trim().toLowerCase();
            // Điều hướng dựa trên từ khóa
            if (query.startsWith("p")) {
                showCard("DatPhong");
            } else if (query.startsWith("hd")) {
                showCard("HoaDon");
            } else if (query.startsWith("kh") || query.matches("\\d{9,12}")) {
                showCard("KhachHang");
            } else {
                showCard("Dashboard");
                JOptionPane.showMessageDialog(this, "T\u00ecm ki\u1ebfm: " + query + "\n(T\u00ednh n\u0103ng t\u00ecm ki\u1ebfm chi ti\u1ebft \u0111ang \u0111\u01b0\u1ee3c ho\u00e0n thi\u1ec7n)", "K\u1ebft qu\u1ea3 T\u00ecm ki\u1ebfm", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void setupNavShortcut(InputMap im, ActionMap am, int keyEvent, String cardName) {
        im.put(KeyStroke.getKeyStroke(keyEvent, InputEvent.CTRL_DOWN_MASK), "nav_" + cardName);
        am.put("nav_" + cardName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(cardName);
            }
        });
    }

    private void performRefresh() {
        Component currentCard = getCurrentCardComponent();
        if (currentCard instanceof RefreshablePanel) {
            ((RefreshablePanel) currentCard).refreshData();
        } else {
            if (currentCard instanceof DashboardGUI && dashboardPanel != null) dashboardPanel.refreshData();
            else if (currentCard instanceof QuanLyDichVuGUI) ((QuanLyDichVuGUI) currentCard).loadData(null, "ALL");
            else if (currentCard instanceof QuanLyKhuyenMaiGUI) ((QuanLyKhuyenMaiGUI) currentCard).loadData(null, "ALL");
            else if (currentCard instanceof QuanLyNhanVienGUI) ((QuanLyNhanVienGUI) currentCard).refreshData();
            else if (currentCard instanceof KhachHangGUI) ((KhachHangGUI) currentCard).refreshData();
            else if (currentCard instanceof LichLamViecGUI) ((LichLamViecGUI) currentCard).loadData();
            else if (currentCard instanceof GUILySoDoPhong) ((GUILySoDoPhong) currentCard).refreshData();
            else if (currentCard instanceof QuanLyHoaDonGUI) ((QuanLyHoaDonGUI) currentCard).refreshData();
            else if (currentCard instanceof QuanLyLoaiPhongGUI) ((QuanLyLoaiPhongGUI) currentCard).refreshData();
            else if (currentCard instanceof QuanLyLoaiDichVuGUI) ((QuanLyLoaiDichVuGUI) currentCard).refreshData();
            else if (currentCard instanceof QuanLyPhongGUI) ((QuanLyPhongGUI) currentCard).refreshData();
        }
    }

    public void refreshAllPanels() {
        if (mainContent != null) {
            for (Component c : mainContent.getComponents()) {
                if (c instanceof RefreshablePanel) {
                    ((RefreshablePanel) c).refreshData();
                }
            }
        }
        if (dashboardPanel != null) dashboardPanel.refreshData();
    }

	private void createSidebar() {
		sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(SIDEBAR_EXPANDED_WIDTH, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")));

        logoPanel = createLogoPanel();
        sidebar.add(logoPanel, BorderLayout.NORTH);
		
        menuPanel = new JPanel(new GridBagLayout());
        menuPanel.setOpaque(false);
        GridBagConstraints menuGbc = new GridBagConstraints();
        menuGbc.gridx = 0;
        menuGbc.weightx = 1.0;
        menuGbc.fill = GridBagConstraints.HORIZONTAL;
        menuGbc.anchor = GridBagConstraints.NORTH;
        menuGbc.insets = new Insets(SIDEBAR_ITEM_VERTICAL_GAP, 0, SIDEBAR_ITEM_VERTICAL_GAP, 0);

        String[][] menuItems = {
            {"Trang ch\u1ee7", "Dashboard", "/icons/dashboard/home.png", "/icons/dashboard/home.png"},
            {"S\u01a1 \u0111\u1ed3 ph\u00f2ng", "QL So Do Phong", "/icons/dashboard/roommap.png", "/icons/dashboard/roommap.png"},
            {"\u0110\u1eb7t ph\u00f2ng", "DatPhong", "/icons/dashboard/booking.png", "/icons/dashboard/booking.png"},
            {"Th\u1ed1ng k\u00ea", "ThongKe", "/icons/dashboard/stats.png", "/icons/dashboard/stats.png"},
            {"H\u00f3a \u0111\u01a1n", "HoaDon", "/icons/dashboard/invoice.png", "/icons/dashboard/invoice.png"},
            {"Nh\u00e2n vi\u00ean", "QL Nhan Vien", "/icons/dashboard/employee.png", "/icons/dashboard/employee.png"},
            {"L\u1ecbch l\u00e0m vi\u1ec7c", "LichLamViec", "/icons/dashboard/calendar.png", "/icons/dashboard/calendar.png"},
            {"Kh\u00e1ch h\u00e0ng", "QL Kh\u00e1ch Hang","/icons/dashboard/customer.png", "/icons/dashboard/customer.png"}
        };

        int currentGridY = 0;
        
        for (String[] item : menuItems) {
            String cardName = item[1];
            boolean shouldShow = true;

            if ("LT".equalsIgnoreCase(currentUserRole)) {
                if (!List.of("Dashboard", "DatPhong", "HoaDon", "QL Kh\u00e1ch Hang", "LichLamViec", "QL So Do Phong").contains(cardName)) {
                    shouldShow = false;
                }
            }

            if (shouldShow) {
                menuGbc.gridy = currentGridY++;
                addMenuButton(item[0], item[2], item[3], cardName, menuPanel, menuGbc);
            }
        }

        if (!"LT".equalsIgnoreCase(currentUserRole)) {
            menuGbc.gridy = currentGridY++;
            addMenuButton("QL Khuy\u1ebfn M\u00e3i", "/icons/dashboard/discount.png", "/icons/dashboard/discount.png", "QL Khuyen Mai", menuPanel, menuGbc);
            
            menuGbc.gridy = currentGridY++;
            addMenuButton("QL D\u1ecbch V\u1ee5", "/icons/dashboard/service.png", "/icons/dashboard/service.png", "QL Dich Vu", menuPanel, menuGbc);

            menuGbc.gridy = currentGridY++;
            addMenuButton("QL Lo\u1ea1i DV", "/icons/dashboard/service.png", "/icons/dashboard/service.png", "QL Loai Dich Vu", menuPanel, menuGbc);

            menuGbc.gridy = currentGridY++;
            addMenuButton("QL Ph\u00f2ng", "/icons/dashboard/roommap.png", "/icons/dashboard/roommap.png", "QL Phong", menuPanel, menuGbc);

            menuGbc.gridy = currentGridY++;
            addMenuButton("QL Lo\u1ea1i Ph\u00f2ng", "/icons/dashboard/roommap.png", "/icons/dashboard/roommap.png", "QL Loai Phong", menuPanel, menuGbc);

            menuGbc.gridy = currentGridY++;
            addMenuButton("Tra c\u1ee9u", "/icons/dashboard/search.png", "/icons/dashboard/search.png", "TraCuu", menuPanel, menuGbc);
        }

        menuGbc.gridy = currentGridY++;
        menuGbc.weighty = 1.0;
        menuGbc.fill = GridBagConstraints.VERTICAL;
        menuPanel.add(Box.createVerticalGlue(), menuGbc);

        sidebarScrollPane = new JScrollPane(menuPanel);
        sidebarScrollPane.setBorder(BorderFactory.createEmptyBorder());
        sidebarScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sidebarScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        sidebarScrollPane.setOpaque(false);
        sidebarScrollPane.getViewport().setOpaque(false);

        sidebar.add(sidebarScrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 15, 0));
        GridBagConstraints bottomGbc = new GridBagConstraints();
        bottomGbc.gridx = 0; bottomGbc.gridy = 0; bottomGbc.weightx = 1.0; bottomGbc.fill = GridBagConstraints.HORIZONTAL;

        btnDangXuat = createSidebarButton("\u0110\u0103ng xu\u1ea5t", "/icons/dashboard/logout.png", e -> xuLyDangXuat());
        btnDangXuat.setBackground(COLOR_LOGOUT_BG);
        btnDangXuat.setForeground(COLOR_LOGOUT_TEXT);
        btnDangXuat.setOpaque(true);
        btnDangXuat.setContentAreaFilled(true);
        setButtonInternalForeground(btnDangXuat, COLOR_LOGOUT_TEXT);

        btnDangXuat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnDangXuat.setBackground(COLOR_LOGOUT_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnDangXuat.setBackground(COLOR_LOGOUT_BG);
            }
        });
        
        Icon logoutIcon = createIconFromResource("/icons/dashboard/logout.png", SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
        buttonIconMap.put(btnDangXuat, logoutIcon);
        
        bottomPanel.add(btnDangXuat, bottomGbc);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);
	}

	private Icon createIconFromResource(String path, int width, int height) {
		if (path == null || path.isEmpty()) return createPlaceholderIcon(width, height);
		try {
			URL imgURL = getClass().getResource(path);
			if (imgURL != null) {
				ImageIcon o = new ImageIcon(imgURL);
				if (o.getImageLoadStatus() != MediaTracker.COMPLETE) {
					return createPlaceholderIcon(width, height);
				}
				Image s = o.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
				return new ImageIcon(s);
			} else {
				return createPlaceholderIcon(width, height);
			}
		} catch (Exception e) {
			return createPlaceholderIcon(width, height);
		}
	}

	private JButton createSidebarButton(String text, String iconPath, ActionListener listener) {
		JButton b = new JButton();
		b.setLayout(new BorderLayout());
		b.setFont(FONT_SIDEBAR_ITEM);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		b.setFocusPainted(false);
		b.setBorderPainted(false);
		b.setContentAreaFilled(false);
		b.setOpaque(true); 
		if (listener != null) b.addActionListener(listener);

		JPanel cp = new JPanel(new BorderLayout(SIDEBAR_ICON_TEXT_GAP, 0));

		cp.setOpaque(false);
		JPanel iw = new JPanel(new GridBagLayout());
		iw.setOpaque(false);
		JLabel il = new JLabel();
		Icon icon = createIconFromResource(iconPath, SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
		if (icon != null) {
			il.setIcon(icon);
			buttonIconMap.put(b, icon);
		} else {
			il.setPreferredSize(new Dimension(SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE));
		}
		iw.add(il);
		cp.add(iw, BorderLayout.WEST);
		JLabel tl = new JLabel(text);
		tl.setFont(FONT_SIDEBAR_ITEM);
		cp.add(tl, BorderLayout.CENTER);
		b.add(cp, BorderLayout.CENTER);
		originalTextMap.put(b, text);
		originalTextMap.put(tl, text);
		return b;
	}

	private JPanel createLogoPanel() {
		JPanel p = new JPanel(new GridBagLayout());
		p.setOpaque(false);
        // Padding sẽ được set trong updateState
		GridBagConstraints g = new GridBagConstraints();
		logoIcon = new JLabel();
		Icon li = createIconFromResource("/icons/logo.png", 35, 35);
		if (li != null) logoIcon.setIcon(li);
		originalTextMap.put(logoIcon, null);

		g.gridx = 0;
		g.gridy = 0;
		g.weightx = 0;
		g.anchor = GridBagConstraints.WEST;
		g.insets = new Insets(0, 0, 0, 10);
		p.add(logoIcon, g);

		logoText = new JLabel("<html><center>Kh\u00e1ch s\u1ea1n<br>Gia Minh</center></html>");
		logoText.setFont(FONT_LOGO_TEXT);
		logoText.setVerticalAlignment(SwingConstants.CENTER);
		originalTextMap.put(logoText, "<html><center>Kh\u00e1ch s\u1ea1n<br>Gia Minh</center></html>");

		g.gridx = 1;
		g.weightx = 1.0;
		g.fill = GridBagConstraints.HORIZONTAL;
		g.anchor = GridBagConstraints.CENTER;
		g.insets = new Insets(0, 0, 0, 10);
		p.add(logoText, g);

		toggleButton = new JButton("\u00e2\u2014\u20ac");
		toggleButton.setFont(FONT_ARROW);
		toggleButton.setContentAreaFilled(false);
		toggleButton.setBorderPainted(false);
		toggleButton.setFocusPainted(false);
		toggleButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		toggleButton.addActionListener(e -> toggleSidebar());
		originalTextMap.put(toggleButton, "\u25c0");

		g.gridx = 2;
		g.weightx = 0;
		g.fill = GridBagConstraints.NONE;
		g.anchor = GridBagConstraints.EAST;
		g.insets = new Insets(0,0,0,0);
		p.add(toggleButton, g);

		return p;
	}

	private void addMenuButton(String text, String ip, String aip, String cn, Container p, GridBagConstraints gbc) {
		JButton b = createSidebarButton(text, ip, e -> showCard(cn));
		Icon ai = createIconFromResource(aip, SIDEBAR_ICON_SIZE, SIDEBAR_ICON_SIZE);
		buttonActiveIconMap.put(b, ai != null ? ai : buttonIconMap.get(b));
		if (!"Logout".equals(cn)) cardButtonMap.put(cn, b);
		gbc.insets = new Insets(SIDEBAR_ITEM_VERTICAL_GAP, 0, SIDEBAR_ITEM_VERTICAL_GAP, 0);
		p.add(b, gbc);
	}

	private void createMainContentArea() {
		contentWrapper = new JPanel(new BorderLayout(10, 0));
		contentWrapper.setOpaque(false);
		JPanel topBar = new JPanel(new BorderLayout(10, 0));
		topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Component.borderColor")));
		topBar.setPreferredSize(new Dimension(0, TOPBAR_HEIGHT));
		topBarTitleLabel = new JLabel("Trang ch\u1ee7");
		topBarTitleLabel.setFont(FONT_TOPBAR_TITLE);
		topBarTitleLabel.setBorder(new EmptyBorder(0, 30, 0, 0));
		topBar.add(topBarTitleLabel, BorderLayout.CENTER);
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.X_AXIS));
		rightPanel.setOpaque(false);
		rightPanel.setBorder(new EmptyBorder(0, 0, 0, 20));
        
		clockLabel = new JLabel("HH:mm:ss dd/MM/yyyy");
		clockLabel.setFont(FONT_CLOCK);
		clockLabel.setBorder(new EmptyBorder(0, 0, 0, 15));
		rightPanel.add(clockLabel);

        JButton btnNotifications = new JButton();
        btnNotifications.setIcon(createIconFromResource("/icons/header_notification.png", 22, 22));
        btnNotifications.setFocusPainted(false);
        btnNotifications.setContentAreaFilled(false);
        btnNotifications.setBorderPainted(false);
        btnNotifications.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNotifications.setToolTipText("Th\u00f4ng b\u00e1o h\u1ec7 th\u1ed1ng");
        rightPanel.add(btnNotifications);
        rightPanel.add(Box.createHorizontalStrut(5));

		JButton refreshButton = new JButton();
		refreshButton.setIcon(createIconFromResource("/icons/dashboard/refresh.png", 20, 20));
		refreshButton.setFont(FONT_SIDEBAR_ITEM);
		refreshButton.setFocusPainted(false);
		refreshButton.setContentAreaFilled(false);
		refreshButton.setBorderPainted(false);
		refreshButton.setOpaque(false);
		refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		refreshButton.setToolTipText("L\u00e0m m\u1edbi d\u1eef li\u1ec7u (F5)");
		refreshButton.setMargin(new Insets(0, 5, 0, 5));
        refreshButton.addActionListener(e -> performRefresh());
		rightPanel.add(refreshButton);
		rightPanel.add(Box.createHorizontalStrut(5));

        JButton btnSettings = new JButton();
        btnSettings.setIcon(createIconFromResource("/icons/dashboard/settings.png", 24, 24));
        btnSettings.setFocusPainted(false);
        btnSettings.setContentAreaFilled(false);
        btnSettings.setBorderPainted(false);
        btnSettings.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSettings.setToolTipText("C\u00e0i \u0111\u1eb7t h\u1ec7 th\u1ed1ng");
        
        JPopupMenu settingsMenu = new JPopupMenu();
        
        nightModeMenuItem = new JMenuItem("Ch\u1ebf \u0111\u1ed9: T\u1ed1i \ud83c\udf19");
        nightModeMenuItem.setIcon(createIconFromResource("/icons/dashboard/night.png", 18, 18));
        nightModeMenuItem.addActionListener(e -> toggleNightMode());
        
        fullscreenMenuItem = new JMenuItem("To\u00e0n m\u00e0n h\u00ecnh (F11)");
        fullscreenMenuItem.setIcon(createIconFromResource("/icons/dashboard/fullscreen.png", 18, 18));
        fullscreenMenuItem.addActionListener(e -> toggleFullScreen());

        JMenuItem helpItem = new JMenuItem("H\u01b0\u1edbng d\u1eabn s\u1eed d\u1ee5ng (F1)");
        helpItem.setIcon(createIconFromResource("/icons/dashboard/help.png", 18, 18));
        helpItem.addActionListener(e -> openUserManual());
        
        JMenuItem aboutItem = new JMenuItem("Gi\u1edbi thi\u1ec7u");
        aboutItem.setIcon(createIconFromResource("/icons/dashboard/info.png", 18, 18));
        aboutItem.addActionListener(e -> showAboutDialog());
        
        settingsMenu.add(fullscreenMenuItem);
        settingsMenu.add(nightModeMenuItem);
        settingsMenu.add(new JSeparator());
        settingsMenu.add(helpItem);
        settingsMenu.add(aboutItem);

        btnSettings.addActionListener(e -> settingsMenu.show(btnSettings, 0, btnSettings.getHeight()));
        rightPanel.add(btnSettings);
        rightPanel.add(Box.createHorizontalStrut(15));

        JButton btnDatPhongNhanh = new JButton("\ud83d\udece\ufe0f \u0110\u1eb7t Phong Nhanh");
        btnDatPhongNhanh.setFont(Util.FontUtil.getBold(14f));
        btnDatPhongNhanh.setBackground(COLOR_PRIMARY_GREEN);
        btnDatPhongNhanh.setForeground(Color.WHITE);
        btnDatPhongNhanh.setOpaque(true);
        btnDatPhongNhanh.setBorderPainted(false);
        btnDatPhongNhanh.setFocusPainted(false);
        btnDatPhongNhanh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDatPhongNhanh.setToolTipText("M\u1edf nhanh m\u00e0n h\u00ecnh \u0110\u1eb7t ph\u00f2ng (Ctrl+N)");
        btnDatPhongNhanh.addActionListener(e -> showCard("DatPhong"));
        rightPanel.add(btnDatPhongNhanh);
        rightPanel.add(Box.createHorizontalStrut(15));

		JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
		userInfoPanel.setOpaque(false);
		userAvatarLabel = new JLabel();
		userAvatarLabel.setIcon(createIconFromResource("/icons/dashboard/avatar.png", 40, 40));
		userInfoPanel.add(userAvatarLabel);
		JPanel nameRolePanel = new JPanel();
		nameRolePanel.setOpaque(false);
		nameRolePanel.setLayout(new BoxLayout(nameRolePanel, BoxLayout.Y_AXIS));
		nameRolePanel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		userInfoNameLabel = new JLabel("Ng\u01b0\u1eddi d\u00f9ng");
		userInfoNameLabel.setFont(FONT_USER_NAME);
		userInfoNameLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		userInfoRoleLabel = new JLabel("Vai tr\u00f2");
		userInfoRoleLabel.setFont(FONT_USER_ROLE);
		userInfoRoleLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		userInfoMaNVLabel = new JLabel("M\u00e3 NV");
		userInfoMaNVLabel.setFont(FONT_USER_ROLE);
		userInfoMaNVLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
		if (loggedInUser != null) {
			String userName = (loggedInUser.getHoTen() != null && !loggedInUser.getHoTen().isBlank()) ? loggedInUser.getHoTen() : loggedInUser.getMaNV();
			userInfoNameLabel.setText(userName);
			String role;
            Color roleColor = new Color(0x0BB783); // Default Green
			String maLoaiNV = loggedInUser.getMaLoaiNhanVien();
			if ("QTV".equalsIgnoreCase(maLoaiNV)) {
                role = "\ud83d\udee0\ufe0f Admin";
                roleColor = new Color(239, 68, 68); // Red
            }
			else if ("QL".equalsIgnoreCase(maLoaiNV)) {
                role = "\ud83d\udc51 Qu\u1ea3n l\u00fd";
                roleColor = new Color(124, 58, 237); // Purple
            }
			else if ("LT".equalsIgnoreCase(maLoaiNV)) {
                role = "\ud83d\udc64 L\u1ec5 t\u00e2n";
                roleColor = new Color(59, 130, 246); // Blue
            }
			else role = "Nh\u00e2n vi\u00ean";
			userInfoRoleLabel.setText(role);
            userInfoRoleLabel.setForeground(roleColor);
			userInfoMaNVLabel.setText(loggedInUser.getMaNV() != null ? loggedInUser.getMaNV() : "N/A");
		} else {
			userInfoNameLabel.setText("L\u1ed7i");
			userInfoRoleLabel.setText("L\u1ed7i");
			userInfoMaNVLabel.setText("L\u1ed7i");
		}
		nameRolePanel.add(userInfoNameLabel);
		nameRolePanel.add(userInfoRoleLabel);
		nameRolePanel.add(userInfoMaNVLabel);
		userInfoPanel.add(nameRolePanel);
		rightPanel.add(userInfoPanel);
		topBar.add(rightPanel, BorderLayout.EAST);
		mainCardLayout = new CardLayout();
		mainContent = new JPanel(mainCardLayout);
		mainContent.setOpaque(false);
		mainContent.setBorder(new EmptyBorder(10,10,10,10));
		try {
			dashboardPanel = new DashboardGUI();	
			mainContent.add(dashboardPanel, "Dashboard");
			panelCache.put("Dashboard", dashboardPanel);
		} catch (Exception e) {
			addErrorPanel("Dashboard", e);
		}
		contentWrapper.add(topBar, BorderLayout.NORTH);
		contentWrapper.add(mainContent, BorderLayout.CENTER);
	}

    private void openUserManual() {
        String htmlContent = HelpContent.getManualContent();

        try {
            File manualFile = new File("huong_dan_su_dung.html");
            try (FileWriter writer = new FileWriter(manualFile, StandardCharsets.UTF_8)) {
                writer.write(htmlContent);
            }
            
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(manualFile.toURI());
            } else {
                JOptionPane.showMessageDialog(this, "Kh\u00f4ng th\u1ec3 m\u1edf tr\u00ecnh duy\u1ec7t m\u1eb7c \u0111\u1ecbnh.", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "L\u1ed7i t\u1ea1o file h\u01b0\u1edbng d\u1eabn: " + e.getMessage(), "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleNightMode() {
        try {
            isNightMode = !isNightMode;
            if (isNightMode) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                if(nightModeMenuItem != null) {
                    nightModeMenuItem.setText("Ch\u1ebf \u0111\u1ed9: S\u00e1ng \u2600\ufe0f");
                    nightModeMenuItem.setIcon(createIconFromResource("/icons/dashboard/sun.png", 18, 18));
                }
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
                if(nightModeMenuItem != null) {
                    nightModeMenuItem.setText("Ch\u1ebf \u0111\u1ed9: T\u1ed1i \ud83c\udf19");
                    nightModeMenuItem.setIcon(createIconFromResource("/icons/dashboard/night.png", 18, 18));
                }
            }
            
            FlatLaf.updateUI();
            SwingUtilities.updateComponentTreeUI(this);
            
            // Force update all cached panels
            for (Component comp : panelCache.values()) {
                SwingUtilities.updateComponentTreeUI(comp);
            }
            
            if (sidebar != null) {
                 sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")));
            }
            updateSidebarComponentsUIState();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void toggleFullScreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (device.isFullScreenSupported()) {
            if (!isFullScreen) {
                dispose();
                setUndecorated(true);
                device.setFullScreenWindow(this);
                setVisible(true);
                isFullScreen = true;
                if(fullscreenMenuItem != null) fullscreenMenuItem.setText("Tho\u00e1t to\u00e0n m\u00e0n h\u00ecnh (F11)");
            } else {
                dispose();
                setUndecorated(false);
                device.setFullScreenWindow(null);
                setExtendedState(JFrame.MAXIMIZED_BOTH);
                setVisible(true);
                isFullScreen = false;
                if(fullscreenMenuItem != null) fullscreenMenuItem.setText("To\u00e0n m\u00e0n h\u00ecnh (F11)");
            }
        }
    }
    
    private void showAboutDialog() {
        String message = "<html><h2 style='color:#0BB783'>Ph\u1ea7n m\u1ec1m Qu\u1ea3n l\u00fd Kh\u00e1ch s\u1ea1n Gia Minh</h2>" +
            "Phi\u00ean b\u1ea3n: <b>3.5.0 Pro</b><br>" +
            "Ph\u00e1t tri\u1ec3n b\u1edfi: <b>\u0110\u1ed9i ng\u0169 K\u1ef9 thu\u1eadt Gia Minh</b><br>" +
            "Li\u00ean h\u1ec7 h\u1ed7 tr\u1ee3: <b>contact@giaminhhotel.com</b><br>" +
            "<br><p>C\u1ea3m \u01a1n b\u1ea1n \u0111\u00e3 tin d\u00f9ng s\u1ea3n ph\u1ea9m c\u1ee7a ch\u00fang t\u00f4i!</p></html>";
        JOptionPane.showMessageDialog(this, message, "Gi\u1edbi thi\u1ec7u", JOptionPane.INFORMATION_MESSAGE);
    }

	private void startClock() {
		clockLabelTimer = new Timer(1000, e -> updateClock());
		clockLabelTimer.setInitialDelay(0);
		clockLabelTimer.start();
	}

	/**
	 * 10/10 Standard: Smart Auto-Refresh to keep data synchronized across multiple clients.
	 * Interval: 60 seconds.
	 */
	private void startAutoRefresh() {
		autoRefreshTimer = new Timer(60000, e -> {
			LOGGER.info("Auto-refreshing current panel data...");
			performRefresh();
		});
		autoRefreshTimer.start();
	}

	private void updateClock() {
		if (clockLabel != null) {
			Date now = new Date();
			clockLabel.setText(timeFormat.format(now) + " " + dateFormat.format(now));
		}
	}
	private JPanel createPlaceholderPanel(String name) {
		JPanel p = new JPanel(new GridBagLayout());
		JLabel l = new JLabel("\u0110\u00e2y l\u00e0 trang " + name);
		l.setFont(FONT_TOPBAR_TITLE);
		l.setForeground(Color.GRAY);
		p.add(l);
		p.setOpaque(false);
		return p;
	}
	
	private void addErrorPanel(String cn, Throwable e) {
		JPanel ep = new JPanel(new GridBagLayout());
		ep.setOpaque(false);
		JTextArea et = new JTextArea("L\u1ed7i t\u1ea3i trang '" + cn + "'.\n\nChi ti\u1ebft: " + e.toString());
		et.setForeground(Color.RED);
		et.setEditable(false);
		et.setOpaque(false);
		ep.add(new JScrollPane(et));
		mainContent.add(ep, cn);
		panelCache.put(cn, ep);
		System.err.println("L\u1ed7i kh\u1edfi t\u1ea1o GUI '" + cn + "':");
		e.printStackTrace();
	}


	public void showCard(String cardName) {
		if ("Logout".equals(cardName)) {
			xuLyDangXuat();
			return;
		}
		if (!panelCache.containsKey(cardName)) {
			JPanel newPanel = null;
			
			try {
				switch (cardName) {
					case "QL Dich Vu": newPanel = new QuanLyDichVuGUI(); break;
					case "QL Khuyen Mai": newPanel = new QuanLyKhuyenMaiGUI(null); break;	
					case "QL Loai Dich Vu": newPanel = new QuanLyLoaiDichVuGUI(); break;
					case "QL Loai Phong": newPanel = new QuanLyLoaiPhongGUI(); break;
					case "QL Phong": newPanel = new QuanLyPhongGUI(); break;
					
					case "DatPhong": 
					    GUIPhong guiPhong = new GUIPhong(this.loggedInUser);
					    
					    // Cài đặt callback nhận List<String>
					    guiPhong.setOnCustomerGroupClick(customerList -> {
					        // 1. Chuyển sang tab "QL Kh\u00e1ch Hang"
					        showCard("QL Kh\u00e1ch Hang");
					        
					        // 2. Lấy instance KhachHangGUI v\u00e0 gọi hàm lọc theo list
					        Component panel = panelCache.get("QL Kh\u00e1ch Hang");
					        if (panel instanceof KhachHangGUI) {
					            ((KhachHangGUI) panel).filterByCustomerList(customerList);
					        }
					    });
					    
					    newPanel = guiPhong; 
					    break;

					case "HoaDon": newPanel = new QuanLyHoaDonGUI(this.currentUserId, this.currentUserRole); break;
					case "QL Nhan Vien": 
                        QuanLyNhanVienGUI nvGui = new QuanLyNhanVienGUI();
                        nvGui.setCurrentUserRole(this.currentUserRole);
                        newPanel = nvGui;
                        break;
					case "LichLamViec": 
                        newPanel = new LichLamViecGUI(this.currentUserRole); 
                        break; 
					case "QL So Do Phong": newPanel = new GUILySoDoPhong(); break;
					case "QL Kh\u00e1ch Hang": newPanel = new KhachHangGUI(); break;			
					case "ThongKe": newPanel = new ThongKeGUI(); break;	
					case "TraCuu": newPanel = new TraCuuGUI(this.currentUserRole, this.currentUserId); break;
					default: newPanel = createPlaceholderPanel(cardName); break;
				}
				
				if (newPanel != null) {
					mainContent.add(newPanel, cardName);
					panelCache.put(cardName, newPanel);
				}
				else { throw new Exception("Panel null (L\u1ed7i kh\u1edfi t\u1ea1o)."); }
			} catch (SQLException sqlEx) {
				System.err.println("L\u1ed7i SQL khi t\u1ea3i trang '" + cardName + "': " + sqlEx.getMessage());
				sqlEx.printStackTrace();
				addErrorPanel(cardName, sqlEx);
			}
			catch (Throwable e) {
				System.err.println("L\u1ed7i kh\u00f4ng x\u00e1c \u0111\u1ecbnh khi t\u1ea3i trang '" + cardName + "': " + e.getMessage());
				e.printStackTrace();
				addErrorPanel(cardName, e);
			}
		}
		try {
			mainCardLayout.show(mainContent, cardName);
		}
		catch (IllegalArgumentException e) {
			System.err.println("L\u1ed7i CardLayout: Card '" + cardName + "' kh\u00f4ng t\u1ed3n t\u1ea1i.");	
			mainCardLayout.show(mainContent, "Dashboard");
			cardName = "Dashboard";
		}

		Component currentCard = panelCache.get(cardName);
		
		if (currentCard instanceof RefreshablePanel) {
			((RefreshablePanel) currentCard).refreshData();
		} else {
			if (currentCard instanceof DashboardGUI && dashboardPanel != null) dashboardPanel.refreshData();
			else if (currentCard instanceof QuanLyDichVuGUI) ((QuanLyDichVuGUI) currentCard).loadData(null, "ALL");
			else if (currentCard instanceof QuanLyKhuyenMaiGUI) ((QuanLyKhuyenMaiGUI) currentCard).loadData(null, "ALL");
			else if (currentCard instanceof QuanLyNhanVienGUI) ((QuanLyNhanVienGUI) currentCard).refreshData();
			else if (currentCard instanceof KhachHangGUI) ((KhachHangGUI) currentCard).refreshData();
			else if (currentCard instanceof LichLamViecGUI) ((LichLamViecGUI) currentCard).loadData();
            else if (currentCard instanceof GUILySoDoPhong) ((GUILySoDoPhong) currentCard).refreshData();
            else if (currentCard instanceof QuanLyHoaDonGUI) ((QuanLyHoaDonGUI) currentCard).refreshData();
		}

		JButton targetButton = cardButtonMap.get(cardName);
		setActiveButtonUI(cardName, targetButton);
		
	}

	private void setActiveButtonUI(String cardName, JButton targetButton){
		if (targetButton != null) {
			setActiveButton(targetButton);
			String title = originalTextMap.getOrDefault(targetButton, cardName);
			if (title == null || title.isEmpty() || title.startsWith("<html")) title = cardName;
			topBarTitleLabel.setText(title);
		} else {
			if ("Dashboard".equals(cardName)) {
				topBarTitleLabel.setText("Trang ch\u1ee7");
				setActiveButton(cardButtonMap.get("Dashboard"));
			}
			else {
				topBarTitleLabel.setText(cardName);
				setActiveButton(null);
			}
		}
	}

	public void refreshDashboardData() {
		Component panel = panelCache.get("Dashboard");
		DashboardGUI dashInstance = null;
		if (panel instanceof DashboardGUI) dashInstance = (DashboardGUI) panel;
		else if (dashboardPanel != null) dashInstance = dashboardPanel;

		if(dashInstance != null) {
			dashInstance.refreshData();
		}
	}

	private void setButtonInternalForeground(JButton b, Color c) {
		Component content = b.getComponentCount() > 0 ? b.getComponent(0) : null;
		if(content instanceof JPanel){
			Component tc = ((BorderLayout)((JPanel)content).getLayout()).getLayoutComponent(BorderLayout.CENTER);
			if (tc instanceof JLabel) ((JLabel) tc).setForeground(c);
		}
		else if (content instanceof JLabel) ((JLabel) content).setForeground(c);
	}
	private void setButtonInternalFont(JButton b, Font f) {
		Component content = b.getComponentCount() > 0 ? b.getComponent(0) : null;
		if(content instanceof JPanel){
			Component tc = ((BorderLayout)((JPanel)content).getLayout()).getLayoutComponent(BorderLayout.CENTER);
			if (tc instanceof JLabel) ((JLabel) tc).setFont(f);
		}
		else if (content instanceof JLabel) ((JLabel) content).setFont(f);
	}

	private void setActiveButton(JButton newActiveButton) {
		if (activeButton != null && activeButton != newActiveButton) {
			resetButtonStyle(activeButton);
		}

		activeButton = newActiveButton;

		if (activeButton != null) {
			setButtonStyleActive(activeButton);
		}
		
		SwingUtilities.invokeLater(() -> {
			if (menuPanel != null) {
				menuPanel.revalidate();
				menuPanel.repaint();
			}
			if (sidebarScrollPane != null && sidebarScrollPane.getViewport() != null) {
				sidebarScrollPane.getViewport().revalidate();
				sidebarScrollPane.getViewport().repaint();
			}
		});
	}

	private void toggleSidebar() {
		isSidebarExpanded = !isSidebarExpanded;
		int targetWidth = isSidebarExpanded ? SIDEBAR_EXPANDED_WIDTH : SIDEBAR_COLLAPSED_WIDTH;

		sidebar.setPreferredSize(new Dimension(targetWidth, getHeight()));
		updateSidebarComponentsUIState();	

		SwingUtilities.invokeLater(() -> {
			sidebar.revalidate();
			sidebar.repaint();
			contentWrapper.revalidate();
			contentWrapper.repaint();
			if (sidebarScrollPane != null && sidebarScrollPane.getViewport() != null) {
				sidebarScrollPane.getViewport().revalidate();
				sidebarScrollPane.getViewport().repaint();
			}
		});
	}

	private void updateSidebarComponentsUIState() {
		if (logoPanel == null || logoIcon == null || logoText == null || toggleButton == null) {
			return;
		}
		
		int w = isSidebarExpanded ? SIDEBAR_EXPANDED_WIDTH : SIDEBAR_COLLAPSED_WIDTH;
		sidebar.setPreferredSize(new Dimension(w, 0));
		toggleButton.setText(isSidebarExpanded ? "\u25c0" : "\u25b6");
		logoText.setVisible(isSidebarExpanded);

		GridBagLayout logoLayout = (GridBagLayout) logoPanel.getLayout();
		GridBagConstraints gbcIcon = logoLayout.getConstraints(logoIcon);
		GridBagConstraints gbcText = logoLayout.getConstraints(logoText);
		GridBagConstraints gbcToggle = logoLayout.getConstraints(toggleButton);

		if (isSidebarExpanded) {
            logoPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
            
			gbcIcon.weightx = 0;
            gbcIcon.anchor = GridBagConstraints.WEST;
            gbcIcon.insets = new Insets(0, 0, 0, 10);
            
			gbcText.weightx = 1.0;
            gbcText.insets = new Insets(0, 0, 0, 10);
            
			gbcToggle.weightx = 0;
			gbcToggle.anchor = GridBagConstraints.EAST;
			gbcText.fill = GridBagConstraints.HORIZONTAL;
		} else {
            logoPanel.setBorder(new EmptyBorder(15, 5, 15, 5));
            
			gbcIcon.weightx = 1.0;
            gbcIcon.anchor = GridBagConstraints.CENTER;
            gbcIcon.insets = new Insets(0, 0, 0, 0);
            
			gbcText.weightx = 0;
			gbcToggle.weightx = 0;
			gbcToggle.anchor = GridBagConstraints.EAST;
			gbcText.fill = GridBagConstraints.NONE;
		}
		logoLayout.setConstraints(logoIcon, gbcIcon);
		logoLayout.setConstraints(logoText, gbcText);
		logoLayout.setConstraints(toggleButton, gbcToggle);

		List<JButton> allButtons = new ArrayList<>(cardButtonMap.values());
        if (btnDangXuat != null) allButtons.add(btnDangXuat);
		
		for (JButton button : allButtons) {
			if (button == null) continue;

			String originalText = originalTextMap.get(button);
			JLabel textLabel = null;
			Component contentComp = button.getComponentCount() > 0 ? button.getComponent(0) : null;
			JPanel innerContentPanel = null;	

			if (contentComp instanceof JPanel && ((JPanel) contentComp).getLayout() instanceof BorderLayout) {
				innerContentPanel = (JPanel) contentComp;
				BorderLayout layout = (BorderLayout) innerContentPanel.getLayout();
				Component textComp = layout.getLayoutComponent(BorderLayout.CENTER);
				if (textComp instanceof JLabel) textLabel = (JLabel) textComp;
			} else if (contentComp instanceof JLabel) {
				textLabel = (JLabel) contentComp;
			}

			if (textLabel != null) {
				textLabel.setText(isSidebarExpanded ? originalText : "");
				textLabel.setVisible(isSidebarExpanded);
			}
			
			if (isSidebarExpanded) {
				if(innerContentPanel != null) {
					innerContentPanel.setBorder(new EmptyBorder(SIDEBAR_PADDING_VERTICAL, 0, SIDEBAR_PADDING_VERTICAL, 0));
				}
				button.setBorder(new EmptyBorder(0, SIDEBAR_PADDING_HORIZONTAL, 0, SIDEBAR_PADDING_HORIZONTAL));
			} else {	
				button.setBorder(new EmptyBorder(0, 0, 0, 0));	
				if(innerContentPanel != null) {
					int horizontalPadding = Math.max(0, (SIDEBAR_COLLAPSED_WIDTH - SIDEBAR_ICON_SIZE) / 2);
					innerContentPanel.setBorder(new EmptyBorder(SIDEBAR_PADDING_VERTICAL, horizontalPadding, SIDEBAR_PADDING_VERTICAL, horizontalPadding));
				} else if (contentComp != null) {	
					int horizontalPadding = Math.max(0, (SIDEBAR_COLLAPSED_WIDTH - SIDEBAR_ICON_SIZE) / 2);
					button.setBorder(new EmptyBorder(SIDEBAR_PADDING_VERTICAL, horizontalPadding, SIDEBAR_PADDING_VERTICAL, horizontalPadding));
				}
			}

            if (button == activeButton) {
                setButtonStyleActive(button);
            } else if (button == btnDangXuat) {
                button.setOpaque(true);
                button.setContentAreaFilled(true);
                button.setBackground(COLOR_LOGOUT_BG);
                button.setForeground(COLOR_LOGOUT_TEXT);
                setButtonInternalForeground(button, COLOR_LOGOUT_TEXT);
                
                Icon icon = buttonIconMap.get(button);
                if (icon != null) setButtonIcon(button, icon);
                
                Font f = isSidebarExpanded ? FONT_SIDEBAR_ITEM_BOLD : FONT_SIDEBAR_ITEM;
                button.setFont(f);
                setButtonInternalFont(button, f);
            } else {
                resetButtonStyle(button);
            }
		}
	}

	private Component getCurrentCardComponent() {
		for (Component c : mainContent.getComponents()) {
			if (c.isVisible()) return c;
		}
		return null;
	}
	public DashboardGUI getDashboardPanel() {
		if (dashboardPanel == null) {
			Component p = panelCache.get("Dashboard");
			if (p instanceof DashboardGUI) dashboardPanel = (DashboardGUI) p;
			else {
				for (Component c : mainContent.getComponents()) {
					if (c instanceof DashboardGUI) {
						dashboardPanel = (DashboardGUI) c;
						break;
					}
				}
			}
		}
		return this.dashboardPanel;
	}
	private void xuLyDangXuat() {
		int c = JOptionPane.showConfirmDialog(this, "B\u1ea1n ch\u1eafc ch\u1eafn mu\u1ed1n \u0111\u0103ng xu\u1ea5t?", "X\u00e1c nh\u1eadn", JOptionPane.YES_NO_OPTION);
		if (c == JOptionPane.YES_OPTION) {
			if (clockLabelTimer != null) clockLabelTimer.stop();
			if (autoRefreshTimer != null) autoRefreshTimer.stop();
			this.dispose();

			SwingUtilities.invokeLater(() -> {
				try {
					Class<?> loginClass = Class.forName("GUI.main.LoginGUI");
					loginClass.getMethod("main", String[].class).invoke(null, (Object) new String[]{});
				} catch (Exception e) {
					System.err.println("Kh\u00f4ng th\u1ec3 m\u1edf m\u00e0n h\u00ecnh \u0111\u0103ng nh\u1eadp: " + e.getMessage());
				}
				System.exit(0);
			});
		}
	}
	private static ImageIcon createPlaceholderIcon(int w, int h) {
		BufferedImage i=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
		Graphics2D g=i.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(230,230,230));
		g.fillRect(0,0,w,h);
		g.setColor(Color.LIGHT_GRAY);
		g.setStroke(new BasicStroke(1));
		g.drawRect(0,0,w-1,h-1);
		g.setColor(Color.DARK_GRAY);
		g.setFont(Util.FontUtil.getBold(10f));
		FontMetrics fm = g.getFontMetrics();
		int x=(w-fm.stringWidth("?"))/2;
		int y=((h-fm.getHeight())/2)+fm.getAscent();
		g.drawString("?", x, y);
		g.dispose();
		return new ImageIcon(i);
	}

    private JButton findParentButton(JButton childButton) {
        for (Map.Entry<JButton, JPanel> entry : subMenuPanels.entrySet()) {
            JPanel subPanel = entry.getValue();
            for (Component comp : subPanel.getComponents()) {
                if (comp == childButton) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }

    private boolean isSubMenu(JButton button) {
        return findParentButton(button) != null;
    }

    private void resetButtonStyle(JButton b) {
        b.setOpaque(true);
        b.setForeground(UIManager.getColor("Label.foreground"));
        setButtonInternalForeground(b, UIManager.getColor("Label.foreground"));

        if (isSubMenu(b)) {
            b.setFont(FONT_SIDEBAR_SUBITEM);
            setButtonInternalFont(b, FONT_SIDEBAR_SUBITEM);
        } else {
            b.setFont(FONT_SIDEBAR_ITEM);
            setButtonInternalFont(b, FONT_SIDEBAR_ITEM);
        }

        Icon originalIcon = buttonIconMap.get(b);
        if (originalIcon != null) {
            setButtonIcon(b, originalIcon);
        }
    }

    private void setButtonStyleActive(JButton b) {
        b.setOpaque(true);
        b.setForeground(COLOR_PRIMARY_GREEN);
        setButtonInternalForeground(b, COLOR_PRIMARY_GREEN);

        if (isSubMenu(b)) {
            b.setFont(FONT_SIDEBAR_SUBITEM_BOLD);
            setButtonInternalFont(b, FONT_SIDEBAR_SUBITEM_BOLD);
        } else {
            b.setFont(FONT_SIDEBAR_ITEM_BOLD);
            setButtonInternalFont(b, FONT_SIDEBAR_ITEM_BOLD);
        }

        Icon activeIcon = buttonActiveIconMap.get(b);
        if (activeIcon != null) {
            setButtonIcon(b, activeIcon);
        }
    }


    private void setButtonIcon(JButton b, Icon icon) {
        Component content = b.getComponentCount() > 0 ? b.getComponent(0) : null;
        if (content instanceof JPanel && ((JPanel) content).getLayout() instanceof BorderLayout) {
            BorderLayout layout = (BorderLayout) ((JPanel) content).getLayout();
            Component iconWrapper = layout.getLayoutComponent(BorderLayout.WEST);
            
            if (iconWrapper instanceof JPanel) {
                Component lbl = ((JPanel) iconWrapper).getComponent(0);
                if (lbl instanceof JLabel) {
                    ((JLabel) lbl).setIcon(icon);
                }
            }
        } else {
            b.setIcon(icon);
        }
    }

	public interface RefreshablePanel {
		void refreshData();
	}
	
	// --- THÊM MAIN ĐỂ CHẠY THỨ (TESTING) ---
	public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Cài đặt giao diện
                try {
                    UIManager.setLookAndFeel(new FlatLightLaf());
                } catch (Exception ex) {
                    System.out.println("Kh\u00f4ng t\u00ecm th\u1ea5y FlatLaf, s\u1eed d\u1ee5ng m\u1eb7c \u0111\u1ecbnh.");
                }

                // Dữ liệu giả lập
                NhanVien adminTest = new NhanVien();
                adminTest.setMaNV("NV001");
                adminTest.setHoTen("Admin H\u1ec7 Th\u1ed1ng");
                adminTest.setMaLoaiNhanVien("QL"); 

                // Khởi chạy
                MainGUI frame = new MainGUI(adminTest);
                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
