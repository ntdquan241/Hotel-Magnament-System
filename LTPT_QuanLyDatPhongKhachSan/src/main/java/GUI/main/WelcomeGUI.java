package GUI.main;

import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import java.util.Random;

/**
 * WelcomeGUI â€” Màn hình chào mừng / màn hình chờ khi khởi động ứng dụng.
 */
public class WelcomeGUI extends JWindow {
    private static final long serialVersionUID = 1L;
    private JProgressBar progressBar;
    private JLabel lblStatus, lblTip;
    private Timer animationTimer;
    private float animationPhase = 0f;

    private final Color COLOR_BG    = new Color(240, 248, 245);
    private final Color COLOR_GREEN = new Color(0, 168, 120);
    private final Color COLOR_DARK  = new Color(15, 80, 60);

    private final String[] tips = {
        "\u00f0\u0178\u2019\u00a1 M\u1eb9o: Nh\u1ea5n F5 \u0111\u1ec3 l\u00e0m m\u1edbi danh s\u00e1ch ph\u00f2ng.",
        "\u00f0\u0178\u2019\u00a1 M\u1eb9o: Ki\u1ec3m tra k\u1ef9 CCCD/Passport khi Check-in.",
        "\u00f0\u0178\u2019\u00a1 M\u1eb9o: D\u1ecdn d\u1eb9p d\u1eef li\u1ec7u r\u00e1c h\u00e0ng th\u00e1ng.",
        "\u00f0\u0178\u02dc\u0160 H\u00e3y lu\u00f4n c\u01b0\u1eddi t\u01b0\u01a1i khi kh\u00e1ch h\u00e0ng b\u01b0\u1edbc v\u00e0o!",
        "\uD83D\uDD11 B\u1ea5m 'Qu\u00ean m\u1eadt kh\u1ea9u' n\u1ebfu b\u1ea1n kh\u00f4ng nh\u1edb t\u00e0i kho\u1ea3n.",
        "\u00e2\u0161\u00a1 Ph\u1ea7n m\u1ec1m ch\u1ea1y t\u1ed1t nh\u1ea5t \u1edf \u0111\u1ed9 ph\u00e2n gi\u1ea3i 1920\u00c3\u20141080.",
        "\u00f0\u0178\u008f\u00a8 Kh\u00e1ch s\u1ea1n Gia Minh \u00e2\u20ac\u201d N\u01a1i c\u1ea3m x\u00fac th\u0103ng hoa.",
        "\u00f0\u0178\u2019\u00a1 M\u1eb9o: D\u00f9ng Ctrl+N \u0111\u1ec3 m\u1edf \u0111\u1eb7t ph\u00f2ng nhanh.",
        "\u00f0\u0178\u2019\u00a1 M\u1eb9o: Nh\u1ea5n F1 \u0111\u1ec3 xem h\u01b0\u1edbng d\u1eabn s\u1eed d\u1ee5ng.",
        "🌟 Ch\u00fac b\u1ea1n m\u1ed9t ca l\u00e0m vi\u1ec7c hi\u1ec7u qu\u1ea3 v\u00e0 vui v\u1ebb!"
    };

    public WelcomeGUI() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = Math.min((int)(screen.width * 0.6), 900);
        int h = Math.min((int)(screen.height * 0.6), 560);
        setSize(w, h);
        setLocationRelativeTo(null);
        try {
            setShape(new RoundRectangle2D.Double(0, 0, w, h, 40, 40));
        } catch (Exception ignored) {}

        initUI();
        startBackgroundAnimation();
    }

    private void initUI() {
        JPanel contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Các đãốm màu hoạt họa phía sau
                int yOff = (int)(Math.sin(animationPhase) * 25);
                int xOff = (int)(Math.cos(animationPhase * 0.7) * 35);

                RadialGradientPaint r1 = new RadialGradientPaint(
                    new Point(100, 100 + yOff), 200,
                    new float[]{0f, 1f},
                    new Color[]{new Color(0, 200, 130, 50), new Color(0, 200, 130, 0)});
                g2.setPaint(r1);
                g2.fillOval(-80, -80 + yOff, 380, 380);

                RadialGradientPaint r2 = new RadialGradientPaint(
                    new Point(getWidth() - 80 + xOff, getHeight() - 80), 220,
                    new float[]{0f, 1f},
                    new Color[]{new Color(50, 150, 250, 35), new Color(50, 150, 250, 0)});
                g2.setPaint(r2);
                g2.fillOval(getWidth() - 280 + xOff, getHeight() - 320, 460, 460);

                // Hiệu ứng sóng ở phía dướci
                Path2D curve = new Path2D.Double();
                curve.moveTo(0, getHeight());
                curve.curveTo(getWidth() * 0.3, getHeight() - 70,
                              getWidth() * 0.7, getHeight() - 20,
                              getWidth(), getHeight() - 90);
                curve.lineTo(getWidth(), getHeight());
                curve.closePath();
                GradientPaint gp = new GradientPaint(
                    0, getHeight() - 90, new Color(20, 160, 120, 210),
                    getWidth(), getHeight(), new Color(0, 100, 70, 230));
                g2.setPaint(gp);
                g2.fill(curve);

                // Đường viền của cứa sổ
                g2.setColor(new Color(200, 200, 200, 80));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 40, 40);
                g2.dispose();
            }
        };
        contentPane.setLayout(null);
        setContentPane(contentPane);

        int w = getWidth(), h = getHeight();

        // Biểu tượng khách sạn
        JLabel lblIcon = new JLabel("\u00f0\u0178\u008f\u00a8", SwingConstants.CENTER);
        lblIcon.setFont(Util.FontUtil.getBold(64f));
        lblIcon.setBounds(0, h / 2 - 165, w, 80);
        contentPane.add(lblIcon);

        // Tên khách sạn
        JLabel lblTitle = new JLabel("KH\u00c1CH S\u1ea0N GIA MINH", SwingConstants.CENTER);
        lblTitle.setFont(Util.FontUtil.getBold(36f));
        lblTitle.setForeground(COLOR_DARK);
        lblTitle.setBounds(0, h / 2 - 75, w, 50);
        contentPane.add(lblTitle);

        // Phụ đãề với khoảng cách chử rộng
        JLabel lblSub = new JLabel("H\u1ec6 TH\u1ed0NG QU\u1ea2N L\u00dd D\u1ecaCH V\u1ee4 L\u01afU TR\u00da", SwingConstants.CENTER);
        Font subFont = Util.FontUtil.getRegular(15f);
        @SuppressWarnings("unchecked")
        Map<TextAttribute, Object> attrs = (Map<TextAttribute, Object>) subFont.getAttributes();
        attrs.put(TextAttribute.TRACKING, 0.15);
        lblSub.setFont(subFont.deriveFont(attrs));
        lblSub.setForeground(new Color(100, 120, 110));
        lblSub.setBounds(0, h / 2 - 15, w, 30);
        contentPane.add(lblSub);

        // Đường kẻ phân cách
        JPanel divider = new JPanel();
        divider.setBackground(new Color(0, 168, 120, 80));
        int divW = w / 3;
        divider.setBounds((w - divW) / 2, h / 2 + 22, divW, 1);
        contentPane.add(divider);

        // Mẹo sử dụng ngẫu nhiên
        String randomTip = tips[new Random().nextInt(tips.length)];
        lblTip = new JLabel("<html><div style='text-align:center'>" + randomTip + "</div></html>",
            SwingConstants.CENTER);
        lblTip.setFont(Util.FontUtil.getRegular(13f).deriveFont(Font.ITALIC));
        lblTip.setForeground(new Color(100, 120, 110));
        lblTip.setBounds(w / 6, h / 2 + 35, 2 * w / 3, 45);
        contentPane.add(lblTip);

        // Nhãn hiển thị trạng thái
        lblStatus = new JLabel("\u0110ang kh\u1edfi t\u1ea1o k\u1ebft n\u1ed1i...", SwingConstants.LEFT);
        lblStatus.setFont(Util.FontUtil.getBold(12f));
        lblStatus.setForeground(Color.WHITE);
        lblStatus.setBounds(w / 8, h - 82, 3 * w / 4 - 60, 20);
        contentPane.add(lblStatus);

        // Phiên bản ứng dụng
        JLabel lblVer = new JLabel("v3.5.0 Pro", SwingConstants.RIGHT);
        lblVer.setFont(Util.FontUtil.getRegular(11f));
        lblVer.setForeground(new Color(200, 230, 220));
        lblVer.setBounds(w - w / 8 - 80, h - 82, 75, 20);
        contentPane.add(lblVer);

        // Thanh tiến trình (Progress bar)
        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(w / 8, h - 57, 3 * w / 4, 10);
        progressBar.setBorderPainted(false);
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int fillW = (int)(c.getWidth() * progressBar.getPercentComplete());
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                if (fillW > 0) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(100, 240, 190),
                        fillW, 0, new Color(0, 200, 130));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, fillW, c.getHeight(), 10, 10);
                }
            }
        });
        contentPane.add(progressBar);
    }

    private void startBackgroundAnimation() {
        animationTimer = new Timer(30, e -> {
            animationPhase += 0.04f;
            getContentPane().repaint();
        });
        animationTimer.start();
    }

    /** Cập nhật progress bar v\u00e0 trạng thái từ bất kỳ thread nào. */
    public void updateProgress(int value, String message) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(value);
            if (message != null) lblStatus.setText(message);
        });
    }

    /** Dừng animation v\u00e0 đãóng cứa sổ. */
    public void finish() {
        if (animationTimer != null) animationTimer.stop();
        dispose();
    }

    // Giử lại main để test đãộc lập
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WelcomeGUI gui = new WelcomeGUI();
            gui.setVisible(true);
            new Thread(() -> {
                try {
                    String[] msgs = {
                        "\u0110ang t\u1ea3i t\u00e0i nguy\u00ean h\u1ec7 th\u1ed1ng...",
                        "\u0110ang k\u1ebft n\u1ed1i m\u00e1y ch\u1ee7 RMI...",
                        "\u0110ang \u0111\u1ed3ng b\u1ed9 d\u1eef li\u1ec7u ph\u00f2ng...",
                        "\u0110ang t\u1ea3i danh s\u00e1ch nh\u00e2n vi\u00ean...",
                        "Ho\u00e0n t\u1ea5t! \u0110ang m\u1edf \u1ee9ng d\u1ee5ng..."
                    };
                    for (int i = 0; i <= 100; i++) {
                        String msg = msgs[Math.min(i / 22, msgs.length - 1)] + " (" + i + "%)";
                        gui.updateProgress(i, msg);
                        Thread.sleep(i < 40 ? 40 : i < 80 ? 18 : 50);
                    }
                    Thread.sleep(400);
                    gui.finish();
                } catch (InterruptedException ignored) {}
            }).start();
        });
    }
}
