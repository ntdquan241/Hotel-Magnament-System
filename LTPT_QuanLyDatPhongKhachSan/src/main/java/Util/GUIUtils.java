package Util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * Utility class for creating consistent, premium UI components across the system.
 */
public class GUIUtils {

    public static JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(230, 235, 240), 1, true),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(4, 0));
        indicator.setBackground(accent);
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FontUtil.getBold(11f));
        lblTitle.setForeground(new Color(120, 130, 140));
        
        valueLabel.setFont(FontUtil.getBold(22f));
        valueLabel.setForeground(new Color(45, 55, 72));
        
        textPanel.add(lblTitle);
        textPanel.add(valueLabel);
        
        card.add(indicator, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        
        return card;
    }

    public static JButton createPremiumButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(FontUtil.getBold(13f));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return b;
    }

    public static void showToast(Component parent, String msg, String type) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(parent);
        GUI.components.ToastNotification.Type t = GUI.components.ToastNotification.Type.INFO;
        if ("success".equals(type)) t = GUI.components.ToastNotification.Type.SUCCESS;
        else if ("error".equals(type)) t = GUI.components.ToastNotification.Type.ERROR;
        else if ("warning".equals(type)) t = GUI.components.ToastNotification.Type.WARNING;
        GUI.components.ToastNotification.show(frame, msg, t);
    }
}
