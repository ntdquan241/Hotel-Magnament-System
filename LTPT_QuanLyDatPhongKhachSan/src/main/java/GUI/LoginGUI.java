package GUI;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.formdev.flatlaf.FlatClientProperties;
import Entity.NhanVien;
import Util.ClientContext;
import Util.FontUtil;
import GUI.main.MainGUI;

/**
 * LoginGUI — Màn hình đăng nhập hệ thống.
 * REDESIGNED: Luxury hotel aesthetic — particle canvas, frosted glass card,
 *             animated gradient, shimmer logo, responsive to any window size.
 * FIXED: Unicode escapes used for all Vietnamese text to prevent encoding errors (Mojibake).
 * FIXED: Eye button shows bullet chars matching actual password length.
 */
public class LoginGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // ── Brand palette ──────────────────────────────────────────
    private static final Color C_DARK        = new Color(0x04342C);
    private static final Color C_MID         = new Color(0x085041);
    private static final Color C_RICH        = new Color(0x0F6E56);
    private static final Color C_ACCENT      = new Color(0x1D9E75);
    private static final Color C_LIGHT       = new Color(0x5DCAA5);
    private static final Color C_PALE        = new Color(0xA8DBC8);
    private static final Color C_GOLD        = new Color(0xD4AF6A);
    private static final Color C_GOLD_LIGHT  = new Color(0xF0D898);

    // ── State ──────────────────────────────────────────────────
    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JButton        btnLogin;
    private JLabel         lblMessage, lblClock, lblDate;
    private Timer          clockTimer, particleTimer, pulseTimer;
    private float          gradientPhase = 0f;
    private float          pulseAlpha    = 0f;
    private boolean        pulseDir      = true;
    private JLabel         lblStatRooms, lblStatRevenue, lblStatPending, lblStatDV;

    // ── Eye toggle state ────────────────────────────────────────
    private boolean        passwordVisible = false;

    // ── Particle system ─────────────────────────────────────────
    private final List<Particle> particles = new ArrayList<>();
    private final Random rng = new Random();
    private ParticleCanvas particleCanvas;

    // ═══════════════════════════════════════════════════════════
    public LoginGUI() {
        setTitle("\u0110\u0103ng Nh\u1EADp \u2014 Gia Minh Hotel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = Math.min((int)(screen.width  * 0.88), 1700);
        int h = Math.min((int)(screen.height * 0.88), 950);
        setSize(w, h);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        JLayeredPane layered = new JLayeredPane();
        setContentPane(layered);

        particleCanvas = new ParticleCanvas();
        layered.add(particleCanvas, JLayeredPane.DEFAULT_LAYER);

        SplitGlassPanel splitPanel = new SplitGlassPanel();
        layered.add(splitPanel, JLayeredPane.PALETTE_LAYER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                Dimension sz = getContentPane().getSize();
                particleCanvas.setBounds(0, 0, sz.width, sz.height);
                splitPanel   .setBounds(0, 0, sz.width, sz.height);
                particleCanvas.revalidate();
                splitPanel   .revalidate();
            }
        });

        initParticles(w, h);
        particleTimer = new Timer(16, e -> {
            particleCanvas.tick();
        });
        particleTimer.start();

        new Timer(40, e -> {
            gradientPhase += 0.018f;
            particleCanvas.repaint();
        }).start();

        pulseTimer = new Timer(30, e -> {
            pulseAlpha = pulseDir ? pulseAlpha + 0.02f : pulseAlpha - 0.02f;
            if (pulseAlpha >= 1f) { pulseAlpha = 1f; pulseDir = false; }
            if (pulseAlpha <= 0f) { pulseAlpha = 0f; pulseDir = true; }
            splitPanel.repaint();
        });
        pulseTimer.start();

        startClock();
        loadLiveStats();
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private void initParticles(int w, int h) {
        particles.clear();
        for (int i = 0; i < 68; i++) {
            particles.add(new Particle(rng, w, h));
        }
    }

    private class Particle {
        float x, y, vx, vy, size, alpha, alphaDir;
        Particle(Random r, int w, int h) { reset(r, w, h, true); }
        void reset(Random r, int w, int h, boolean scatter) {
            x = r.nextFloat() * w;
            y = scatter ? r.nextFloat() * h : h + 10;
            vx = (r.nextFloat() - 0.5f) * 0.4f;
            vy = -(r.nextFloat() * 0.5f + 0.2f);
            size = r.nextFloat() * 3.5f + 1f;
            alpha = r.nextFloat() * 0.6f + 0.1f;
            alphaDir = r.nextBoolean() ? 0.005f : -0.005f;
        }
        void tick(Random r, int w, int h) {
            x += vx; y += vy;
            alpha += alphaDir;
            if (alpha > 0.7f || alpha < 0.05f) alphaDir = -alphaDir;
            if (y < -10 || x < -10 || x > w + 10) reset(r, w, h, false);
        }
    }

    private class ParticleCanvas extends JPanel {
        ParticleCanvas() { setOpaque(true); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int W = getWidth(), H = getHeight();

            float s = (float) Math.sin(gradientPhase);
            float c2 = (float) Math.cos(gradientPhase * 0.7f);
            int cx = (int)(W * (0.35f + 0.08f * c2));
            int cy = (int)(H * (0.40f + 0.06f * s));

            Color bg1 = C_DARK;
            Color bg2 = blend(C_MID, C_RICH, (s + 1f) / 2f);
            Color bg3 = blend(C_RICH, C_ACCENT, Math.abs(c2));

            g2.setPaint(new GradientPaint(0, 0, bg1, W, H, bg2));
            g2.fillRect(0, 0, W, H);

            float r1 = Math.min(W, H) * 0.65f;
            RadialGradientPaint rgp = new RadialGradientPaint(
                new Point2D.Float(cx, cy), r1,
                new float[]{0f, 0.5f, 1f},
                new Color[]{
                    new Color(bg3.getRed(), bg3.getGreen(), bg3.getBlue(), 80),
                    new Color(C_ACCENT.getRed(), C_ACCENT.getGreen(), C_ACCENT.getBlue(), 30),
                    new Color(0, 0, 0, 0)
                });
            g2.setPaint(rgp);
            g2.fillRect(0, 0, W, H);

            float r2 = Math.min(W, H) * 0.45f;
            RadialGradientPaint rgp2 = new RadialGradientPaint(
                new Point2D.Float(W * 0.85f, H * 0.8f), r2,
                new float[]{0f, 1f},
                new Color[]{
                    new Color(C_GOLD.getRed(), C_GOLD.getGreen(), C_GOLD.getBlue(), 22),
                    new Color(0, 0, 0, 0)
                });
            g2.setPaint(rgp2);
            g2.fillRect(0, 0, W, H);

            drawHexGrid(g2, W, H);

            for (Particle p : particles) {
                g2.setColor(new Color(
                    C_LIGHT.getRed(), C_LIGHT.getGreen(), C_LIGHT.getBlue(),
                    (int)(p.alpha * 255)));
                g2.fillOval((int)p.x, (int)p.y, (int)p.size, (int)p.size);
            }

            g2.setStroke(new BasicStroke(0.5f));
            for (int i = 0; i < particles.size(); i++) {
                Particle a = particles.get(i);
                for (int j = i + 1; j < particles.size(); j++) {
                    Particle b = particles.get(j);
                    float dx = a.x - b.x, dy = a.y - b.y;
                    float dist = (float) Math.sqrt(dx * dx + dy * dy);
                    if (dist < 90f) {
                        int lineAlpha = (int)((1f - dist / 90f) * 40);
                        g2.setColor(new Color(
                            C_PALE.getRed(), C_PALE.getGreen(), C_PALE.getBlue(), lineAlpha));
                        g2.drawLine((int)a.x, (int)a.y, (int)b.x, (int)b.y);
                    }
                }
            }
            g2.dispose();
        }

        void tick() {
            int W = getWidth(), H = getHeight();
            for (Particle p : particles) p.tick(rng, W, H);
            repaint();
        }

        private void drawHexGrid(Graphics2D g2, int W, int H) {
            float hexR = 38f;
            float hexW = hexR * 2;
            float hexH = (float)(Math.sqrt(3) * hexR);
            g2.setColor(new Color(255, 255, 255, 6));
            g2.setStroke(new BasicStroke(0.5f));
            for (float row = -hexH; row < H + hexH; row += hexH) {
                for (float col = -hexW; col < W + hexW; col += hexW * 1.5f) {
                    float offY = ((col / (hexW * 1.5f)) % 2 == 0) ? 0 : hexH / 2;
                    drawHex(g2, col, row + offY, hexR);
                    drawHex(g2, col + hexW * 0.75f, row + offY + hexH / 2, hexR);
                }
            }
        }

        private void drawHex(Graphics2D g2, float cx, float cy, float r) {
            int[] xs = new int[6], ys = new int[6];
            for (int i = 0; i < 6; i++) {
                double a = Math.PI / 3 * i + Math.PI / 6;
                xs[i] = (int)(cx + r * Math.cos(a));
                ys[i] = (int)(cy + r * Math.sin(a));
            }
            g2.drawPolygon(xs, ys, 6);
        }
    }

    private class SplitGlassPanel extends JPanel {
        SplitGlassPanel() {
            setLayout(new GridBagLayout());
            setOpaque(false);

            GridBagConstraints gcL = new GridBagConstraints();
            gcL.gridx = 0; gcL.gridy = 0;
            gcL.weightx = 0.48; gcL.weighty = 1.0;
            gcL.fill = GridBagConstraints.BOTH;

            GridBagConstraints gcR = new GridBagConstraints();
            gcR.gridx = 1; gcR.gridy = 0;
            gcR.weightx = 0.52; gcR.weighty = 1.0;
            gcR.fill = GridBagConstraints.BOTH;

            add(buildLeftPanel(), gcL);
            add(buildRightPanel(), gcR);
        }
    }

    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(52, 52, 44, 48));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int alpha = (int)(60 + pulseAlpha * 120);
                g2.setColor(new Color(C_GOLD.getRed(), C_GOLD.getGreen(), C_GOLD.getBlue(), alpha));
                g2.fillOval(0, 8, 10, 10);
                g2.dispose();
            }
        };
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hotelIcon = new JLabel("   \uD83C\uDFE8");
        hotelIcon.setFont(Util.FontUtil.getRegular(22f));
        JLabel logoText = new JLabel("  GIA MINH HOTEL");
        logoText.setFont(Util.FontUtil.getBold(18f));
        logoText.setForeground(C_GOLD_LIGHT);
        logoRow.add(hotelIcon); logoRow.add(logoText);
        top.add(logoRow);

        top.add(Box.createVerticalStrut(20));
        JSeparator sep = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                    0, 0, new Color(C_GOLD.getRed(), C_GOLD.getGreen(), C_GOLD.getBlue(), 140),
                    200, 0, new Color(255,255,255,0)));
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(sep);
        top.add(Box.createVerticalStrut(28));

        JLabel headline = new JLabel("<html>Ch\u00E0o m\u1EEBng<br/>tr\u1EDF l\u1EA1i.</html>");
        headline.setFont(Util.FontUtil.getBold(58f));
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(headline);
        top.add(Box.createVerticalStrut(16));

        JLabel desc = new JLabel("<html><div style='width:380px;line-height:160%'>"
            + "Qu\u1EA3n l\u00FD l\u01B0u tr\u00FA, d\u1ECBch v\u1EE5 v\u00E0 nh\u00E2n s\u1EF1 t\u1EADp trung.<br/>"
            + "\u0110\u0103ng nh\u1EADp \u0111\u1EC3 b\u1EAFt \u0111\u1EA7u phi\u00EAn l\u00E0m vi\u1EC7c.</div></html>");
        desc.setFont(Util.FontUtil.getRegular(15f));
        desc.setForeground(C_PALE);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(desc);

        p.add(top, BorderLayout.NORTH);
        p.add(buildStatsGrid(), BorderLayout.CENTER);
        p.add(buildClockFooter(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildStatsGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(32, 0, 32, 0));

        lblStatRooms   = makeStatLabel("...", "Ph\u00F2ng tr\u1ED1ng");
        lblStatRevenue = makeStatLabel("...", "Doanh thu h\u00F4m nay");
        lblStatPending = makeStatLabel("...", "Ch\u1EDD check-in");
        lblStatDV      = makeStatLabel("...", "D\u1ECBch v\u1EE5 ho\u1EA1t \u0111\u1ED9ng");

        grid.add(buildStatCard("\uD83C\uDFE8", lblStatRooms,   new Color(0x1D9E75, false)));
        grid.add(buildStatCard("\uD83D\uDCB0", lblStatRevenue, new Color(0xD4AF6A, false)));
        grid.add(buildStatCard("\uD83D\uDCCB", lblStatPending, new Color(0x5DCAA5, false)));
        grid.add(buildStatCard("\u2699\uFE0F", lblStatDV,      new Color(0x0F6E56, false)));
        return grid;
    }

    private JLabel makeStatLabel(String val, String sub) {
        return new JLabel("<html>"
            + "<span style='color:white;font-size:22pt;font-weight:bold'>" + val + "</span><br/>"
            + "<span style='color:#A8DBC8;font-size:11pt'>" + sub + "</span></html>");
    }

    private JPanel buildStatCard(String icon, JLabel lbl, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 160));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 14, 14));
                g2.setPaint(new GradientPaint(
                    0, 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25),
                    0, getHeight() / 2, new Color(0,0,0,0)));
                g2.fill(new RoundRectangle2D.Float(1, 1, getWidth()-2, getHeight()-2, 13, 13));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel ico = new JLabel(icon);
        ico.setFont(Util.FontUtil.getRegular(30f));
        ico.setVerticalAlignment(SwingConstants.CENTER);
        card.add(ico, BorderLayout.WEST);
        card.add(lbl, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildClockFooter() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(4, 0, 0, 0));

        JSeparator divider = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                    0, 0, new Color(255,255,255,50),
                    getWidth(), 0, new Color(255,255,255,0)));
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.add(divider, BorderLayout.NORTH);

        JPanel clockContent = new JPanel(new BorderLayout());
        clockContent.setOpaque(false);
        clockContent.setBorder(new EmptyBorder(14, 0, 0, 0));

        lblClock = new JLabel("00:00:00");
        lblClock.setFont(Util.FontUtil.getBold(30f));
        lblClock.setForeground(Color.WHITE);

        lblDate = new JLabel("\u0110ang l\u1EA5y ng\u00E0y...");
        lblDate.setFont(Util.FontUtil.getRegular(13f));
        lblDate.setForeground(C_PALE);

        JPanel timeStack = new JPanel(new GridLayout(2, 1, 0, 2));
        timeStack.setOpaque(false);
        timeStack.add(lblClock);
        timeStack.add(lblDate);

        JLabel copy = new JLabel("\u00A9 2025 Gia Minh Hotel", SwingConstants.RIGHT);
        copy.setFont(Util.FontUtil.getRegular(12f));
        copy.setForeground(new Color(255, 255, 255, 60));

        clockContent.add(timeStack, BorderLayout.WEST);
        clockContent.add(copy, BorderLayout.EAST);
        p.add(clockContent, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRightPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(250, 252, 251, 242));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setPaint(new GradientPaint(
                    0, 0, new Color(C_LIGHT.getRed(), C_LIGHT.getGreen(), C_LIGHT.getBlue(), 12),
                    0, 200, new Color(0, 0, 0, 0)));
                g2.fillRect(0, 0, getWidth(), 200);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);

        JPanel formCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(
                    0, 0, new Color(C_ACCENT.getRed(), C_ACCENT.getGreen(), C_ACCENT.getBlue(), 8),
                    0, 60, new Color(0,0,0,0)));
                g2.fillRect(0, 0, getWidth(), 60);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        formCard.setBackground(new Color(0, 0, 0, 0));
        formCard.setOpaque(false);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(0, 60, 0, 60));
        formCard.setPreferredSize(new Dimension(520, 600));
        formCard.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));

        buildFormContent(formCard);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.VERTICAL;
        gc.anchor = GridBagConstraints.CENTER;
        gc.weightx = 1; gc.weighty = 1;
        wrapper.add(formCard, gc);
        return wrapper;
    }

    private void buildFormContent(JPanel p) {
        JLabel greeting = new JLabel("Xin ch\u00E0o \uD83D\uDC4B");
        greeting.setFont(Util.FontUtil.getRegular(16f));
        greeting.setForeground(C_ACCENT);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(Box.createVerticalGlue());
        p.add(greeting);
        p.add(Box.createVerticalStrut(6));

        JLabel title = new JLabel("X\u00E1c th\u1EF1c nh\u00E2n vi\u00EAn");
        title.setFont(Util.FontUtil.getBold(34f));
        title.setForeground(new Color(0x0F2B22));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel("<html><div style='width:360px;color:#4A6B5D;font-size:13px'>"
            + "Nh\u1EADp m\u00E3 nh\u00E2n vi\u00EAn v\u00E0 m\u1EADt kh\u1EA9u \u0111\u1EC3 v\u00E0o h\u1EC7 th\u1ED1ng qu\u1EA3n l\u00FD.</div></html>");
        sub.setFont(Util.FontUtil.getRegular(13f));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(sub);
        p.add(Box.createVerticalStrut(36));

        // ── Username ────────────────────────────────────────────
        p.add(makeFieldLabel("M\u00C3 NH\u00C2N VI\u00CAN"));
        p.add(Box.createVerticalStrut(7));
        txtUsername = new JTextField();
        txtUsername.setFont(Util.FontUtil.getRegular(15f));
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "V\u00ED d\u1EE5: NVLT25001");
        txtUsername.putClientProperty(FlatClientProperties.STYLE,
            "arc: 10; focusWidth: 2; focusColor: #1D9E75; borderColor: #C5DDD6");
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(txtUsername);
        p.add(Box.createVerticalStrut(20));

        // ── Password ────────────────────────────────────────────
        p.add(makeFieldLabel("M\u1EACT KH\u1EA8U"));
        p.add(Box.createVerticalStrut(7));
        txtPassword = new JPasswordField();
        txtPassword.setFont(Util.FontUtil.getRegular(15f));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "M\u1EADt kh\u1EA9u h\u1EC7 th\u1ED1ng");

        // ── Eye toggle button ───────────────────────────────────
        // Shows bullet chars (●) matching actual password length when hidden,
        // or an "open eye" icon when visible.
        JButton btnEye = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Transparent background
                g2.setColor(new Color(0, 0, 0, 0));
                g2.fillRect(0, 0, getWidth(), getHeight());

                int pw = getWidth(), ph = getHeight();
                int cx = pw / 2, cy = ph / 2;

                if (passwordVisible) {
                    // Open eye — fill color active
                    g2.setColor(C_ACCENT);
                } else {
                    // Closed eye — muted color
                    g2.setColor(new Color(0x4A6B5D));
                }

                // Draw simple eye outline
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Outer eye arc
                int ew = 16, eh = 10;
                g2.drawArc(cx - ew/2, cy - eh/2, ew, eh, 0, 180);
                g2.drawArc(cx - ew/2, cy - eh/2, ew, eh, 180, 180);
                // Pupil
                g2.drawOval(cx - 3, cy - 3, 6, 6);

                if (!passwordVisible) {
                    // Draw slash through eye
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(new Color(0x4A6B5D));
                    g2.drawLine(cx - 9, cy + 6, cx + 9, cy - 6);
                }
                g2.dispose();
            }
        };
        btnEye.setPreferredSize(new Dimension(34, 34));
        btnEye.setContentAreaFilled(false);
        btnEye.setBorderPainted(false);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEye.setToolTipText("Hi\u1EC3n th\u1ECB / \u1EA8n m\u1EADt kh\u1EA9u");

        btnEye.addActionListener(e -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                // Show plain text
                txtPassword.setEchoChar((char) 0);
            } else {
                // Show bullets — count matches actual char count
                // Use standard bullet character \u2022 (●)
                txtPassword.setEchoChar('\u2022');
            }
            btnEye.repaint();
            txtPassword.requestFocusInWindow();
        });

        // Default: hidden with bullet ●
        txtPassword.setEchoChar('\u2022');

        txtPassword.putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, btnEye);
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
            "arc: 10; focusWidth: 2; focusColor: #1D9E75; borderColor: #C5DDD6");
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(txtPassword);
        p.add(Box.createVerticalStrut(10));

        // ── Forgot password row ─────────────────────────────────
        JPanel forgotRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotRow.setOpaque(false);
        forgotRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        forgotRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel lblForgot = new JLabel("<html><u>Qu\u00EAn m\u1EADt kh\u1EA9u?</u></html>");
        lblForgot.setFont(Util.FontUtil.getRegular(13f));
        lblForgot.setForeground(C_ACCENT);
        lblForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblForgot.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleForgotPassword(); }
            @Override public void mouseEntered(MouseEvent e) { lblForgot.setForeground(C_RICH); }
            @Override public void mouseExited(MouseEvent e)  { lblForgot.setForeground(C_ACCENT); }
        });
        forgotRow.add(lblForgot);
        p.add(forgotRow);
        p.add(Box.createVerticalStrut(28));

        // ── Login button ────────────────────────────────────────
        btnLogin = new JButton("V\u00C0O H\u1EC6 TH\u1ED0NG  \u2192") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isEnabled()
                    ? (getModel().isPressed() ? C_DARK : getModel().isRollover() ? C_RICH : C_ACCENT)
                    : new Color(0xA0C4BC);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                if (isEnabled() && !getModel().isPressed()) {
                    g2.setPaint(new GradientPaint(0, 0, new Color(255,255,255,40),
                        0, getHeight()/2, new Color(0,0,0,0)));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight()/2f, 12, 12));
                }
                FontMetrics fm = g2.getFontMetrics(getFont());
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                String txt = getText();
                int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
        };
        btnLogin.setFont(Util.FontUtil.getBold(15f));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(C_ACCENT);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(btnLogin);
        p.add(Box.createVerticalStrut(12));

        // ── Error message label ─────────────────────────────────
        lblMessage = new JLabel(" ", SwingConstants.CENTER);
        lblMessage.setFont(Util.FontUtil.getRegular(13f));
        lblMessage.setForeground(new Color(0xB91C1C));
        lblMessage.setBackground(new Color(0xFEF2F2));
        lblMessage.setOpaque(true);
        lblMessage.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xFECACA), 1, true),
            new EmptyBorder(9, 14, 9, 14)));
        lblMessage.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        lblMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMessage.setVisible(false);
        p.add(lblMessage);

        p.add(Box.createVerticalStrut(20));
        JLabel powered = new JLabel(
            "H\u1EC7 th\u1ED1ng qu\u1EA3n l\u00FD kh\u00E1ch s\u1EA1n t\u00EDch h\u1EE3p",
            SwingConstants.CENTER);
        powered.setFont(Util.FontUtil.getRegular(11f));
        powered.setForeground(new Color(0x9ABCB0));
        powered.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(powered);
        p.add(Box.createVerticalGlue());

        // ── Listeners ───────────────────────────────────────────
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());
        txtUsername.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) txtPassword.requestFocus();
            }
        });
    }

    private JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Util.FontUtil.getBold(11f));
        l.setForeground(new Color(0x4A6B5D));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void performLogin() {
        String u  = txtUsername.getText().trim();
        String pw = new String(txtPassword.getPassword());
        if (u.isEmpty() || pw.isEmpty()) {
            showError("Vui l\u00F2ng \u0111i\u1EC1n \u0111\u1EA7y \u0111\u1EE7 M\u00E3 nh\u00E2n vi\u00EAn v\u00E0 M\u1EADt kh\u1EA9u.");
            return;
        }
        lblMessage.setVisible(false);
        btnLogin.setEnabled(false);
        btnLogin.setText("\u0110ang x\u00E1c th\u1EF1c...");
        new SwingWorker<NhanVien, Void>() {
            @Override protected NhanVien doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().kiemTraDangNhap(u, pw);
            }
            @Override protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("V\u00C0O H\u1EC6 TH\u1ED0NG  \u2192");
                try {
                    NhanVien nv = get();
                    if (nv != null) {
                        if ("NGHI_VIEC".equalsIgnoreCase(nv.getTrangThai().toString())) {
                            showError("T\u00E0i kho\u1EA3n \u0111\u00E3 b\u1ECB v\u00F4 hi\u1EC7u h\u00F3a. Li\u00EAn h\u1EC7 qu\u1EA3n tr\u1ECB vi\u00EAn.");
                            return;
                        }
                        if (nv.isPhaiDoiMatKhau()) {
                            if (!showChangePasswordDialog(nv.getMaNV())) return;
                        }
                        lblMessage.setVisible(false);
                        stopTimers();
                        dispose();
                        new MainGUI(nv).setVisible(true);
                    } else {
                        showError("M\u00E3 nh\u00E2n vi\u00EAn ho\u1EB7c m\u1EADt kh\u1EA9u kh\u00F4ng ch\u00EDnh x\u00E1c.");
                        txtPassword.selectAll();
                        txtPassword.requestFocus();
                    }
                } catch (Exception ex) {
                    showError("L\u1ED7i k\u1EBFt n\u1ED1i m\u00E1y ch\u1EE7. Vui l\u00F2ng th\u1EED l\u1EA1i.");
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    private void handleForgotPassword() {
        JTextField tfMaNV = new JTextField();
        tfMaNV.setPreferredSize(new Dimension(260, 36));
        tfMaNV.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        tfMaNV.setFont(FontUtil.getRegular(13f));
        JPanel step1 = new JPanel(new BorderLayout(0, 10));
        step1.add(new JLabel("<html><b>Nh\u1EADp m\u00E3 nh\u00E2n vi\u00EAn</b> c\u1EE7a b\u1EA1n.<br><span style='color:gray'>OTP s\u1EBD \u0111\u01B0\u1EE3c g\u1EEDi \u0111\u1EBFn email \u0111\u0103ng k\u00FD.</span></html>"), BorderLayout.NORTH);
        step1.add(tfMaNV, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, step1,
            "Qu\u00EAn m\u1EADt kh\u1EA9u \u2014 B\u01B0\u1EDBc 1/3",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return;
        String maNV = tfMaNV.getText().trim();
        if (maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui l\u00F2ng nh\u1EADp m\u00E3 nh\u00E2n vi\u00EAn!", "Thi\u1EBFu th\u00F4ng tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (!ClientContext.getNhanVienDAO().sendResetOTP(maNV)) {
                JOptionPane.showMessageDialog(this, "Kh\u00F4ng t\u00ECm th\u1EA5y nh\u00E2n vi\u00EAn v\u1EDBi m\u00E3 \"" + maNV + "\".", "Kh\u00F4ng t\u00ECm th\u1EA5y", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "L\u1ED7i k\u1EBFt n\u1ED1i. Kh\u00F4ng th\u1EC3 g\u1EEDi OTP.", "L\u1ED7i", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField tfOTP = new JTextField();
        tfOTP.setPreferredSize(new Dimension(260, 40));
        tfOTP.setFont(Util.FontUtil.getBold(20f));
        tfOTP.setHorizontalAlignment(JTextField.CENTER);
        tfOTP.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        JPanel step2 = new JPanel(new BorderLayout(0, 10));
        step2.add(new JLabel("<html>\u2705 OTP \u0111\u00E3 \u0111\u01B0\u1EE3c g\u1EEDi \u0111\u1EBFn email c\u1EE7a b\u1EA1n.<br><b>Nh\u1EADp m\u00E3 OTP</b> \u0111\u1EC3 x\u00E1c nh\u1EADn.<br><span style='color:gray;font-size:10px'>M\u00E3 c\u00F3 hi\u1EC7u l\u1EF1c trong 5 ph\u00FAt.</span></html>"), BorderLayout.NORTH);
        step2.add(tfOTP, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, step2,
            "Qu\u00EAn m\u1EADt kh\u1EA9u \u2014 B\u01B0\u1EDBc 2/3",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return;
        String otp = tfOTP.getText().trim();
        if (otp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui l\u00F2ng nh\u1EADp m\u00E3 OTP!", "Thi\u1EBFu OTP", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (!ClientContext.getNhanVienDAO().verifyOTP(maNV, otp)) {
                JOptionPane.showMessageDialog(this, "M\u00E3 OTP kh\u00F4ng \u0111\u00FAng ho\u1EB7c \u0111\u00E3 h\u1EBFt h\u1EA1n.\nVui l\u00F2ng th\u1EED l\u1EA1i t\u1EEB \u0111\u1EA7u.", "OTP kh\u00F4ng h\u1EE3p l\u1EC7", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "L\u1ED7i k\u1EBFt n\u1ED1i khi x\u00E1c th\u1EF1c OTP.", "L\u1ED7i", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JPasswordField pfNew = new JPasswordField();
        JPasswordField pfConfirm = new JPasswordField();
        pfNew.setPreferredSize(new Dimension(260, 36));
        pfConfirm.setPreferredSize(new Dimension(260, 36));
        pfNew.putClientProperty(FlatClientProperties.STYLE, "arc: 8; showRevealButton: true");
        pfConfirm.putClientProperty(FlatClientProperties.STYLE, "arc: 8; showRevealButton: true");
        pfNew.setFont(FontUtil.getRegular(13f));
        pfConfirm.setFont(FontUtil.getRegular(13f));
        JPanel step3 = new JPanel();
        step3.setLayout(new BoxLayout(step3, BoxLayout.Y_AXIS));
        step3.add(new JLabel("<html>\u2705 OTP h\u1EE3p l\u1EC7. <b>\u0110\u1EB7t m\u1EADt kh\u1EA9u m\u1EDBi</b> c\u1EE7a b\u1EA1n.<br><span style='color:gray;font-size:10px'>T\u1ED1i thi\u1EC3u 6 k\u00FD t\u1EF1.</span></html>"));
        step3.add(Box.createVerticalStrut(10));
        step3.add(new JLabel("M\u1EADt kh\u1EA9u m\u1EDBi:"));
        step3.add(Box.createVerticalStrut(4));
        step3.add(pfNew);
        step3.add(Box.createVerticalStrut(10));
        step3.add(new JLabel("X\u00E1c nh\u1EADn m\u1EADt kh\u1EA9u m\u1EDBi:"));
        step3.add(Box.createVerticalStrut(4));
        step3.add(pfConfirm);
        while (true) {
            if (JOptionPane.showConfirmDialog(this, step3,
                "Qu\u00EAn m\u1EADt kh\u1EA9u \u2014 B\u01B0\u1EDBc 3/3",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            String p1 = new String(pfNew.getPassword());
            String p2 = new String(pfConfirm.getPassword());
            if (p1.isEmpty()) { JOptionPane.showMessageDialog(this, "M\u1EADt kh\u1EA9u kh\u00F4ng \u0111\u01B0\u1EE3c \u0111\u1EC3 tr\u1ED1ng!", "L\u1ED7i", JOptionPane.ERROR_MESSAGE); continue; }
            if (p1.length() < 6) { JOptionPane.showMessageDialog(this, "M\u1EADt kh\u1EA9u ph\u1EA3i c\u00F3 \u00EDt nh\u1EA5t 6 k\u00FD t\u1EF1!", "L\u1ED7i", JOptionPane.ERROR_MESSAGE); continue; }
            if (!p1.equals(p2)) { JOptionPane.showMessageDialog(this, "M\u1EADt kh\u1EA9u x\u00E1c nh\u1EADn kh\u00F4ng kh\u1EDBp!", "L\u1ED7i", JOptionPane.ERROR_MESSAGE); continue; }
            try {
                if (ClientContext.getNhanVienDAO().updatePassword(maNV, p1)) {
                    JOptionPane.showMessageDialog(this, "\u2705 \u0110\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u th\u00E0nh c\u00F4ng!\nB\u1EA1n c\u00F3 th\u1EC3 \u0111\u0103ng nh\u1EADp b\u1EB1ng m\u1EADt kh\u1EA9u m\u1EDBi.", "Th\u00E0nh c\u00F4ng", JOptionPane.INFORMATION_MESSAGE);
                    txtUsername.setText(maNV);
                    txtPassword.requestFocus();
                } else {
                    JOptionPane.showMessageDialog(this, "G\u1EB7p l\u1ED7i khi c\u1EADp nh\u1EADt. Th\u1EED l\u1EA1i sau.", "L\u1ED7i", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "L\u1ED7i k\u1EBFt n\u1ED1i khi c\u1EADp nh\u1EADt m\u1EADt kh\u1EA9u.", "L\u1ED7i", JOptionPane.ERROR_MESSAGE);
            }
            break;
        }
    }

    private boolean showChangePasswordDialog(String maNV) {
        JPasswordField pf1 = new JPasswordField();
        JPasswordField pf2 = new JPasswordField();
        pf1.setPreferredSize(new Dimension(260, 36));
        pf2.setPreferredSize(new Dimension(260, 36));
        pf1.putClientProperty(FlatClientProperties.STYLE, "arc: 8; showRevealButton: true");
        pf2.putClientProperty(FlatClientProperties.STYLE, "arc: 8; showRevealButton: true");
        pf1.setFont(FontUtil.getRegular(13f));
        pf2.setFont(FontUtil.getRegular(13f));
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("<html>\u26A0\uFE0F <b>\u0110\u00E2y l\u00E0 l\u1EA7n \u0111\u1EA7u b\u1EA1n \u0111\u0103ng nh\u1EADp.</b><br>Vui l\u00F2ng \u0111\u1ED5i m\u1EADt kh\u1EA9u \u0111\u1EC3 b\u1EA3o m\u1EADt t\u00E0i kho\u1EA3n.<br><span style='color:gray;font-size:10px'>T\u1ED1i thi\u1EC3u 6 k\u00FD t\u1EF1.</span></html>"));
        panel.add(Box.createVerticalStrut(12));
        panel.add(new JLabel("M\u1EADt kh\u1EA9u m\u1EDBi:"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(pf1);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("X\u00E1c nh\u1EADn m\u1EADt kh\u1EA9u m\u1EDBi:"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(pf2);
        while (true) {
            if (JOptionPane.showConfirmDialog(this, panel,
                "B\u1EAFt bu\u1ED9c \u0111\u1ED5i m\u1EADt kh\u1EA9u",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return false;
            String p1 = new String(pf1.getPassword());
            String p2 = new String(pf2.getPassword());
            if (p1.isEmpty()) { JOptionPane.showMessageDialog(this, "M\u1EADt kh\u1EA9u kh\u00F4ng \u0111\u01B0\u1EE3c \u0111\u1EC3 tr\u1ED1ng!", "L\u1ED7i", JOptionPane.ERROR_MESSAGE); continue; }
            if (p1.length() < 6) { JOptionPane.showMessageDialog(this, "M\u1EADt kh\u1EA9u ph\u1EA3i c\u00F3 \u00EDt nh\u1EA5t 6 k\u00FD t\u1EF1!", "L\u1ED7i", JOptionPane.ERROR_MESSAGE); continue; }
            if (!p1.equals(p2)) { JOptionPane.showMessageDialog(this, "M\u1EADt kh\u1EA9u x\u00E1c nh\u1EADn kh\u00F4ng kh\u1EDBp!", "L\u1ED7i", JOptionPane.ERROR_MESSAGE); continue; }
            try {
                if (ClientContext.getNhanVienDAO().updatePassword(maNV, p1)) {
                    JOptionPane.showMessageDialog(this, "\u2705 \u0110\u1ED5i m\u1EADt kh\u1EA9u th\u00E0nh c\u00F4ng! Ch\u00E0o m\u1EEBng b\u1EA1n.", "Th\u00E0nh c\u00F4ng", JOptionPane.INFORMATION_MESSAGE);
                    return true;
                } else {
                    JOptionPane.showMessageDialog(this, "G\u1EB7p l\u1ED7i khi c\u1EADp nh\u1EADt. Th\u1EED l\u1EA1i sau.", "L\u1ED7i", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        }
    }

    private void showError(String msg) {
        lblMessage.setText("<html><center>" + msg + "</center></html>");
        lblMessage.setVisible(true);
        final int[] offsets = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        final int[] idx = {0};
        int origX = btnLogin.getX();
        Timer shake = new Timer(30, null);
        shake.addActionListener(e -> {
            if (idx[0] < offsets.length) {
                btnLogin.setLocation(origX + offsets[idx[0]++], btnLogin.getY());
            } else {
                btnLogin.setLocation(origX, btnLogin.getY());
                shake.stop();
            }
        });
        shake.start();
    }

    private void loadLiveStats() {
        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() {
                try {
                    int    rooms   = ClientContext.getPhongDAO().countByStatus("TRONG");
                    double rev     = ClientContext.getHoaDonDAO().getDoanhThuNgay(java.time.LocalDate.now());
                    int    pending = ClientContext.getPhieuDatPhongDAO().countChoNhan();
                    int    dv      = ClientContext.getDichVuDAO().countActive();
                    return new Object[]{rooms, rev, pending, dv};
                } catch (Exception e) { return null; }
            }
            @Override protected void done() {
                try {
                    Object[] d = get();
                    if (d != null) {
                        lblStatRooms.setText(fmtStat(d[0].toString(), "Ph\u00F2ng tr\u1ED1ng"));
                        lblStatRevenue.setText(fmtStat(String.format("%,.0f \u0111", (Double)d[1]), "Doanh thu h\u00F4m nay"));
                        lblStatPending.setText(fmtStat(d[2].toString(), "Ch\u1EDD check-in"));
                        lblStatDV.setText(fmtStat(d[3].toString(), "D\u1ECBch v\u1EE5 ho\u1EA1t \u0111\u1ED9ng"));
                    }
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private String fmtStat(String val, String sub) {
        return "<html><span style='color:white;font-size:20pt;font-weight:bold'>" + val + "</span><br/>"
             + "<span style='color:#A8DBC8;font-size:10pt'>" + sub + "</span></html>";
    }

    private void startClock() {
        clockTimer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            lblClock.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            lblDate.setText(now.format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy")));
        });
        clockTimer.setInitialDelay(0);
        clockTimer.start();
    }

    private void stopTimers() {
        if (clockTimer    != null) clockTimer.stop();
        if (particleTimer != null) particleTimer.stop();
        if (pulseTimer    != null) pulseTimer.stop();
    }

    private static Color blend(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
            (int)(a.getRed()   + (b.getRed()   - a.getRed())   * t),
            (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t)
        );
    }
}