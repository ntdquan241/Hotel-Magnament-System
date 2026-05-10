package launcher;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import GUI.LoginGUI;
import ConnectDB.DatabaseConnection;
import Util.FontUtil;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ClientLauncher — Điểm khởi chạy phía Client (có Splash Screen).
 * Đã được di chuyển vào package launcher để quản lý tập trung v\u00e0 dễ thao tác.
 */
public class ClientLauncher {
    private static final Logger LOGGER = Logger.getLogger(ClientLauncher.class.getName());

    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale", "1");
        
        // Khởi tạo phông chữ Roboto
        FontUtil.init();

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Kh\u00f4ng th\u1ec3 thi\u1ebft l\u1eadp LookAndFeel.", e);
        }
        SwingUtilities.invokeLater(() -> {
            SplashFrame splash = new SplashFrame();
            splash.setVisible(true);
            splash.startLoading();
        });
    }
}

class SplashConfig {
    static final int WINDOW_WIDTH  = 1200; // Tăng lên 1200
    static final int WINDOW_HEIGHT = 700;  // Tăng lên 700
    static final int CORNER_RADIUS = 32;
    static final Color BG_TOP          = new Color(0x0D1B2A);
    static final Color BG_BOTTOM       = new Color(0x1A3A2A);
    static final Color THEME_COLOR     = new Color(0x00E676);
    static final Color THEME_DARK      = new Color(0x00B365);
    static final Color ACCENT_COLOR    = new Color(0x64FFDA);
    static final Color TEXT_PRIMARY    = new Color(0xECEFF1);
    static final Color TEXT_SECONDARY  = new Color(0x90A4AE);
    static final Color PROGRESS_TRACK  = new Color(0x263238);
    static final Color PARTICLE_COLOR  = new Color(0x00E676);
    static final String TITLE     = "KH\u00c1CH S\u1ea0N GIA MINH";
    static final String SUB_TITLE = "H\u1ec7 th\u1ed1ng qu\u1ea3n l\u00fd chuy\u00ean nghi\u1ec7p";
    static final String VERSION   = "Phi\u00ean b\u1ea3n 1.0.0  \u2022  \u00a9 2025 Nh\u00f3m 5";
    static final int ICON_SIZE = 180; // Tăng lên 180
    static final int DB_RETRY_COUNT    = 2;
    static final int DB_RETRY_DELAY_MS = 1500;
}

class Particle {
    float x, y, vx, vy, radius, alpha;
    Particle(int maxW, int maxH) {
        Random rnd = new Random();
        x      = rnd.nextInt(maxW);
        y      = rnd.nextInt(maxH);
        vx     = (rnd.nextFloat() - 0.5f) * 0.6f;
        vy     = (rnd.nextFloat() - 0.5f) * 0.6f;
        radius = 1.5f + rnd.nextFloat() * 2.5f;
        alpha  = 0.15f + rnd.nextFloat() * 0.4f;
    }
    void update(int maxW, int maxH) {
        x += vx; y += vy;
        if (x < 0 || x > maxW) vx = -vx;
        if (y < 0 || y > maxH) vy = -vy;
    }
}

class SplashFrame extends JFrame {
    private volatile int    progress   = 0;
    private volatile String statusText = "\u0110ang kh\u1edfi \u0111\u1ed9ng...";
    private volatile boolean isError   = false;
    private SplashPanel splashPanel;

    public SplashFrame() {
        setUndecorated(true);
        setSize(SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));
        setShape(new RoundRectangle2D.Double(0, 0, SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT, SplashConfig.CORNER_RADIUS, SplashConfig.CORNER_RADIUS));
        splashPanel = new SplashPanel(this);
        setContentPane(splashPanel);
    }

    int     getProgress()   { return progress; }
    String  getStatusText() { return statusText; }
    boolean isError()       { return isError; }

    void startLoading() {
        splashPanel.startAnimationTimer();
        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                publish(new Object[]{"\u0110ang thi\u1ebft l\u1eadp m\u00f4i tr\u01b0\u1eddng...", 5});
                Thread.sleep(300);
                publish(new Object[]{"\u0110ang k\u1ebft n\u1ed1i c\u01a1 s\u1edf d\u1eef li\u1ec7u...", 20});
                connectWithRetry();
                publish(new Object[]{"\u0110ang t\u1ea3i c\u1ea5u h\u00ecnh h\u1ec7 th\u1ed1ng...", 45});
                Thread.sleep(350);
                publish(new Object[]{"\u0110ang t\u1ea3i module nghi\u1ec7p v\u1ee5...", 65});
                Thread.sleep(300);
                publish(new Object[]{"\u0110ang t\u1ea3i giao di\u1ec7n ng\u01b0\u1eddi d\u00f9ng...", 85});
                Thread.sleep(350);
                publish(new Object[]{"Ho\u00e0n t\u1ea5t \u2014 Ch\u00e0o m\u1eebng \u0111\u1ebfn Gia Minh!", 100});
                Thread.sleep(600);
                return null;
            }

            private void connectWithRetry() throws Exception {
                Exception lastException = null;
                for (int attempt = 1; attempt <= SplashConfig.DB_RETRY_COUNT + 1; attempt++) {
                    try (Connection conn = DatabaseConnection.getConnection()) {
                        if (conn != null && conn.isValid(3)) return;
                    } catch (SQLException e) {
                        lastException = e;
                        if (attempt <= SplashConfig.DB_RETRY_COUNT) {
                            publish(new Object[]{"Th\u1eed l\u1ea1i k\u1ebft n\u1ed1i... (l\u1ea7n " + attempt + "/" + SplashConfig.DB_RETRY_COUNT + ")", 20});
                            Thread.sleep(SplashConfig.DB_RETRY_DELAY_MS);
                        }
                    }
                }
                throw new Exception("Kh\u00f4ng th\u1ec3 k\u1ebft n\u1ed1i CSDL.\n" + (lastException != null ? lastException.getMessage() : ""), lastException);
            }

            @Override
            protected void process(List<Object[]> chunks) {
                Object[] latest = chunks.get(chunks.size() - 1);
                statusText = (String) latest[0];
                progress   = (Integer) latest[1];
                repaint();
            }

            @Override
            protected void done() {
                try {
                    get();
                    splashPanel.stopAnimationTimer();
                    dispose();
                    SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
                } catch (Exception e) {
                    isError = true;
                    statusText = "L\u1ed7i kh\u1edfi \u0111\u1ed9ng!";
                    repaint();
                    splashPanel.stopAnimationTimer();
                    JOptionPane.showMessageDialog(SplashFrame.this, "L\u1ed7i: " + e.getMessage(), "L\u1ed7i Kh\u1edfi \u0110\u1ed9ng", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        };
        worker.execute();
    }
}

class SplashPanel extends JPanel {
    private final SplashFrame parentFrame;
    private Timer animTimer;
    private float fadeAlpha = 0f;
    private float pulseScale = 1.0f;
    private boolean pulseGrow = true;
    private int shimmerOffset = 0;
    private final List<Particle> particles = new ArrayList<>();
    private Image logoImage;
    private boolean logoChecked = false;

    SplashPanel(SplashFrame parentFrame) {
        this.parentFrame = parentFrame;
        setOpaque(false);
        for (int i = 0; i < 40; i++) particles.add(new Particle(SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT));
    }

    void startAnimationTimer() {
        animTimer = new Timer(16, e -> {
            if (fadeAlpha < 1f) fadeAlpha = Math.min(1f, fadeAlpha + 0.025f);
            if (pulseGrow) { pulseScale += 0.003f; if (pulseScale >= 1.06f) pulseGrow = false; }
            else { pulseScale -= 0.003f; if (pulseScale <= 0.94f) pulseGrow = true; }
            shimmerOffset = (shimmerOffset + 3) % (SplashConfig.WINDOW_WIDTH + 200);
            for (Particle p : particles) p.update(SplashConfig.WINDOW_WIDTH, SplashConfig.WINDOW_HEIGHT);
            repaint();
        });
        animTimer.start();
    }

    void stopAnimationTimer() { if (animTimer != null) animTimer.stop(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, SplashConfig.BG_TOP, w, h, SplashConfig.BG_BOTTOM));
        g2.fillRoundRect(0, 0, w, h, SplashConfig.CORNER_RADIUS, SplashConfig.CORNER_RADIUS);
        for (Particle p : particles) {
            g2.setColor(new Color(SplashConfig.PARTICLE_COLOR.getRed(), SplashConfig.PARTICLE_COLOR.getGreen(), SplashConfig.PARTICLE_COLOR.getBlue(), (int)(p.alpha * 255 * fadeAlpha)));
            g2.fillOval((int)(p.x - p.radius), (int)(p.y - p.radius), (int)(p.radius * 2), (int)(p.radius * 2));
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeAlpha));
        drawLogo(g2, w, h);
        drawText(g2, w, h);
        drawProgressBar(g2, w, h);
        g2.dispose();
    }

    private void drawLogo(Graphics2D g2, int w, int h) {
        int cx = w / 2, cy = 100 + SplashConfig.ICON_SIZE / 2;
        if (!logoChecked) {
            URL url = getClass().getResource("/icons/logo.png");
            if (url != null) logoImage = new ImageIcon(url).getImage();
            logoChecked = true;
        }
        if (logoImage != null) {
            int pw = (int)(SplashConfig.ICON_SIZE * pulseScale), ph = (int)(SplashConfig.ICON_SIZE * pulseScale);
            g2.drawImage(logoImage, cx - pw / 2, cy - ph / 2, pw, ph, null);
        } else {
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, (int)(72 * pulseScale)));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(SplashConfig.TEXT_PRIMARY);
            g2.drawString("\ud83c\udfe8", cx - fm.stringWidth("\ud83c\udfe8") / 2, cy + fm.getAscent() / 2);
        }
    }

    private void drawText(Graphics2D g2, int w, int h) {
        int cx = w / 2;
        g2.setFont(Util.FontUtil.getBold(48f)); // Gần gấp đôi
        FontMetrics fmT = g2.getFontMetrics();
        int tx = cx - fmT.stringWidth(SplashConfig.TITLE) / 2;
        int ty = 100 + SplashConfig.ICON_SIZE + 80;
        g2.setPaint(new GradientPaint(tx, ty - 16, SplashConfig.ACCENT_COLOR, tx + fmT.stringWidth(SplashConfig.TITLE), ty - 16, SplashConfig.THEME_COLOR));
        g2.drawString(SplashConfig.TITLE, tx, ty);
        
        g2.setFont(Util.FontUtil.getRegular(24f)); // Gấp đôi
        g2.setColor(SplashConfig.TEXT_SECONDARY);
        FontMetrics fmS = g2.getFontMetrics();
        g2.drawString(SplashConfig.SUB_TITLE, cx - fmS.stringWidth(SplashConfig.SUB_TITLE) / 2, ty + 50);
    }

    private void drawProgressBar(Graphics2D g2, int w, int h) {
        int bw = 800, bh = 14, bx = (w - bw) / 2, by = h - 160;
        g2.setColor(SplashConfig.PROGRESS_TRACK);
        g2.fillRoundRect(bx, by, bw, bh, bh, bh);
        int fw = (int)((parentFrame.getProgress() / 100.0) * bw);
        if (fw > 0) {
            g2.setPaint(new GradientPaint(bx, by, SplashConfig.THEME_DARK, bx + fw, by, SplashConfig.ACCENT_COLOR));
            g2.fillRoundRect(bx, by, fw, bh, bh, bh);
        }
        g2.setFont(Util.FontUtil.getRegular(20f));
        g2.setColor(parentFrame.isError() ? Color.RED : SplashConfig.TEXT_SECONDARY);
        String st = parentFrame.getStatusText() + " " + parentFrame.getProgress() + "%";
        g2.drawString(st, (w - g2.getFontMetrics().stringWidth(st)) / 2, by + 45);
    }
}
