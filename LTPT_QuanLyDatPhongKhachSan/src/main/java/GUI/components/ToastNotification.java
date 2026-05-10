package GUI.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Thành phần thông báo Toast hiện đãại, không chặn luồng xứ lý.
 */
public class ToastNotification extends JWindow {
    
    public enum Type { SUCCESS, ERROR, INFO, WARNING }
    
    private float opacity = 0.0f;
    private final Type type;
    private final String message;
    
    public ToastNotification(JFrame parent, String message, Type type) {
        super(parent);
        this.message = message;
        this.type = type;
        
        initComponents();
        setAlwaysOnTop(true);
        setBackground(new Color(0, 0, 0, 0));
    }
    
    private void initComponents() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor;
                Color borderColor;
                
                switch (type) {
                    case SUCCESS:
                        bgColor = new Color(232, 255, 235, 240);
                        borderColor = new Color(40, 167, 69);
                        break;
                    case ERROR:
                        bgColor = new Color(255, 235, 235, 240);
                        borderColor = new Color(220, 53, 69);
                        break;
                    case WARNING:
                        bgColor = new Color(255, 248, 225, 240);
                        borderColor = new Color(255, 193, 7);
                        break;
                    default:
                        bgColor = new Color(235, 245, 255, 240);
                        borderColor = new Color(0, 123, 255);
                        break;
                }
                
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 15, 15));
                g2.dispose();
            }
        };
        panel.setLayout(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        
        JLabel label = new JLabel(message);
        label.setFont(Util.FontUtil.getBold(14f));
        label.setForeground(new Color(50, 50, 50));
        
        // Icon giả đãịnh
        String symbol = type == Type.SUCCESS ? "\u00e2\u0153\u201c " : (type == Type.ERROR ? "\u2716 " : "\u00e2\u201e\u00b9 ");
        label.setText(symbol + message);
        
        panel.add(label, BorderLayout.CENTER);
        add(panel);
        pack();
        
        // Vị trí: Góc trên bên phải của parent
        if (getOwner() != null) {
            Point p = getOwner().getLocation();
            setLocation(p.x + getOwner().getWidth() - getWidth() - 30, p.y + 60);
        } else {
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            setLocation(screen.width - getWidth() - 30, 60);
        }
    }
    
    public void showToast() {
        setVisible(true);
        setOpacity(0.0f);
        
        final Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            int step = 0;
            @Override
            public void run() {
                step++;
                if (step <= 10) {
                    setOpacity(step * 0.1f);
                } else if (step > 40 && step <= 50) {
                    setOpacity(1.0f - (step - 40) * 0.1f);
                } else if (step > 50) {
                    setVisible(false);
                    dispose();
                    timer.cancel();
                }
            }
        }, 0, 50);
    }
    
    public static void show(JFrame parent, String message, Type type) {
        new ToastNotification(parent, message, type).showToast();
    }
}
