package Util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.util.Enumeration;

/**
 * FontUtil — Quản lý phông chữ Roboto cho toàn hệ thống.
 * Giúp hiển thị tiếng Việt chuẩn và giao diện hiện đại hơn.
 */
public class FontUtil {
    private static Font robotoRegular;
    private static Font robotoBold;

    public static void init() {
        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();

            // Load Roboto Regular
            InputStream isReg = FontUtil.class.getResourceAsStream("/fonts/Roboto-Regular.ttf");
            if (isReg != null) {
                robotoRegular = Font.createFont(Font.TRUETYPE_FONT, isReg);
                ge.registerFont(robotoRegular);
            } else {
                System.err.println("Kh\u00f4ng t\u00ecm th\u1ea5y t\u1ec7p /fonts/Roboto-Regular.ttf");
            }

            // Load Roboto Bold
            InputStream isBold = FontUtil.class.getResourceAsStream("/fonts/Roboto-Bold.ttf");
            if (isBold != null) {
                robotoBold = Font.createFont(Font.TRUETYPE_FONT, isBold);
                ge.registerFont(robotoBold);
            } else {
                System.err.println("Kh\u00f4ng t\u00ecm th\u1ea5y t\u1ec7p /fonts/Roboto-Bold.ttf");
            }

            // Thiết lập font mặc định cho toàn bộ ứng dụng (Swing UIManager)
            if (robotoRegular != null) {
                setUIFont(new FontUIResource(robotoRegular.deriveFont(14f)));
            }

        } catch (Exception e) {
            System.err.println("Kh\u00f4ng th\u1ec3 t\u1ea3i ph\u00f4ng ch\u1eef Roboto: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Font getRegular(float size) {
        return robotoRegular != null ? robotoRegular.deriveFont(size) : new Font("Segoe UI", Font.PLAIN, (int)size);
    }

    public static Font getBold(float size) {
        return robotoBold != null ? robotoBold.deriveFont(size) : new Font("Segoe UI", Font.BOLD, (int)size);
    }

    /** Thiết lập phông chữ mặc định cho tất cả các thành phần UI của Swing */
    private static void setUIFont(FontUIResource f) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, f);
            }
        }
    }
}
