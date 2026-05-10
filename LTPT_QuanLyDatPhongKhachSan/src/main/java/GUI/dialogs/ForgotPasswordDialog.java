package GUI.dialogs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;
import com.formdev.flatlaf.FlatClientProperties;
import Util.ClientContext;
import Util.EmailService;
import Entity.NhanVien;

public class ForgotPasswordDialog extends JDialog {
    private JTextField txtEmail, txtOtp;
    private JPasswordField txtNewPassword, txtConfirmPassword;
    private JButton btnSendOtp, btnVerifyAndReset;
    private JPanel pnlStep1, pnlStep2;
    private CardLayout cardLayout;
    private JPanel mainContent;
    
    private String generatedOtp;
    private String targetEmail;
    private NhanVien targetUser;
    private final EmailService emailService = new EmailService();

    public ForgotPasswordDialog(JFrame parent) {
        super(parent, "Kh\u00f4i ph\u1ee5c m\u1eadt kh\u1ea9u", true);
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        
        initStep1();
        initStep2();
        
        add(mainContent);
        cardLayout.show(mainContent, "step1");
    }

    private void initStep1() {
        pnlStep1 = new JPanel(new GridBagLayout());
        pnlStep1.setBorder(new EmptyBorder(30, 30, 30, 30));
        pnlStep1.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1;
        
        JLabel lblTitle = new JLabel("Qu\u00ean m\u1eadt kh\u1ea9u?");
        lblTitle.setFont(Util.FontUtil.getBold(20f));
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 10, 0);
        pnlStep1.add(lblTitle, gbc);
        
        JLabel lblDesc = new JLabel("<html>Nh\u1eadp email \u0111\u00e3 \u0111\u0103ng k\u00fd v\u1edbi t\u00e0i kho\u1ea3n nh\u00e2n vi\u00ean c\u1ee7a b\u1ea1n \u0111\u1ec3 nh\u1eadn m\u00e3 OTP.</html>");
        lblDesc.setFont(Util.FontUtil.getRegular(13f));
        lblDesc.setForeground(Color.GRAY);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 20, 0);
        pnlStep1.add(lblDesc, gbc);
        
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(0, 40));
        txtEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "example@gmail.com");
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 15, 0);
        pnlStep1.add(txtEmail, gbc);
        
        btnSendOtp = new JButton("G\u1ee8I M\u00c3 OTP");
        btnSendOtp.setBackground(new Color(0, 170, 115));
        btnSendOtp.setForeground(Color.WHITE);
        btnSendOtp.setFont(Util.FontUtil.getBold(14f));
        btnSendOtp.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 3;
        pnlStep1.add(btnSendOtp, gbc);
        
        btnSendOtp.addActionListener(e -> handleSendOtp());
        
        mainContent.add(pnlStep1, "step1");
    }

    private void initStep2() {
        pnlStep2 = new JPanel(new GridBagLayout());
        pnlStep2.setBorder(new EmptyBorder(25, 30, 25, 30));
        pnlStep2.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1;
        
        JLabel lblTitle = new JLabel("X\u00e1c th\u1ef1c & \u0110\u1eb7t l\u1ea1i");
        lblTitle.setFont(Util.FontUtil.getBold(20f));
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 15, 0);
        pnlStep2.add(lblTitle, gbc);
        
        txtOtp = new JTextField();
        txtOtp.setPreferredSize(new Dimension(0, 40));
        txtOtp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nh\u1eadp m\u00e3 OTP (6 ch\u1eed s\u1ed1)");
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 10, 0);
        pnlStep2.add(txtOtp, gbc);
        
        txtNewPassword = new JPasswordField();
        txtNewPassword.setPreferredSize(new Dimension(0, 40));
        txtNewPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "M\u1eadt kh\u1ea9u m\u1edbi");
        txtNewPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 10, 0);
        pnlStep2.add(txtNewPassword, gbc);
        
        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setPreferredSize(new Dimension(0, 40));
        txtConfirmPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "X\u00e1c nh\u1eadn m\u1eadt kh\u1ea9u");
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 20, 0);
        pnlStep2.add(txtConfirmPassword, gbc);
        
        btnVerifyAndReset = new JButton("\u0110\u1eb6T L\u1ea0I M\u1eacT KH\u1ea8U");
        btnVerifyAndReset.setBackground(new Color(0, 170, 115));
        btnVerifyAndReset.setForeground(Color.WHITE);
        btnVerifyAndReset.setFont(Util.FontUtil.getBold(14f));
        btnVerifyAndReset.setPreferredSize(new Dimension(0, 45));
        gbc.gridy = 4;
        pnlStep2.add(btnVerifyAndReset, gbc);
        
        btnVerifyAndReset.addActionListener(e -> handleResetPassword());
        
        mainContent.add(pnlStep2, "step2");
    }

    private void handleSendOtp() {
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui l\u00f2ng nh\u1eadp email!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnSendOtp.setEnabled(false);
        btnSendOtp.setText("\u0110ang ki\u1ec3m tra...");

        new SwingWorker<NhanVien, Void>() {
            @Override
            protected NhanVien doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().getByEmail(email);
            }

            @Override
            protected void done() {
                try {
                    targetUser = get();
                    if (targetUser == null) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "Kh\u00f4ng t\u00ecm th\u1ea5y nh\u00e2n vi\u00ean n\u00e0o li\u00ean k\u1ebft v\u1edbi email n\u00e0y!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                        btnSendOtp.setEnabled(true);
                        btnSendOtp.setText("G\u1ee8I M\u00c3 OTP");
                    } else {
                        sendEmail(email);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    btnSendOtp.setEnabled(true);
                    btnSendOtp.setText("G\u1ee8I M\u00c3 OTP");
                }
            }
        }.execute();
    }

    private void sendEmail(String email) {
        generatedOtp = String.format("%06d", new Random().nextInt(999999));
        targetEmail = email;
        
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return emailService.sendOtpEmail(email, generatedOtp);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "M\u00e3 OTP \u0111\u00e3 \u0111\u01b0\u1ee3c g\u1eedi t\u1edbi email c\u1ee7a b\u1ea1n. Vui l\u00f2ng ki\u1ec3m tra h\u1ed9p th\u01b0!");
                        cardLayout.show(mainContent, "step2");
                    } else {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "L\u1ed7i khi g\u1eedi email. Vui l\u00f2ng ki\u1ec3m tra c\u1ea5u h\u00ecnh SMTP!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                        btnSendOtp.setEnabled(true);
                        btnSendOtp.setText("G\u1ee8I M\u00c3 OTP");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    btnSendOtp.setEnabled(true);
                }
            }
        }.execute();
    }

    private void handleResetPassword() {
        String otp = txtOtp.getText().trim();
        String pass = new String(txtNewPassword.getPassword());
        String confirm = new String(txtConfirmPassword.getPassword());
        
        if (!otp.equals(generatedOtp)) {
            JOptionPane.showMessageDialog(this, "M\u00e3 OTP kh\u00f4ng ch\u00ednh x\u00e1c!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (pass.isEmpty() || pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "M\u1eadt kh\u1ea9u ph\u1ea3i t\u1eeb 6 k\u00fd t\u1ef1 tr\u1edf l\u00ean!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "M\u1eadt kh\u1ea9u x\u00e1c nh\u1eadn kh\u00f4ng kh\u1edbp!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        btnVerifyAndReset.setEnabled(false);
        btnVerifyAndReset.setText("\u0110ang c\u1eadp nh\u1eadt...");
        
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return ClientContext.getNhanVienDAO().updatePassword(targetUser.getMaNV(), pass);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "M\u1eadt kh\u1ea9u \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt th\u00e0nh c\u00f4ng! Vui l\u00f2ng \u0111\u0103ng nh\u1eadp l\u1ea1i.");
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this, 
                            "L\u1ed7i h\u1ec7 th\u1ed1ng khi c\u1eadp nh\u1eadt m\u1eadt kh\u1ea9u!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                        btnVerifyAndReset.setEnabled(true);
                        btnVerifyAndReset.setText("\u0110\u1eb6T L\u1ea0I M\u1eacT KH\u1ea8U");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    btnVerifyAndReset.setEnabled(true);
                }
            }
        }.execute();
    }
}
