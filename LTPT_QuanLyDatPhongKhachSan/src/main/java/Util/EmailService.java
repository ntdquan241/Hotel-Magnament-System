package Util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dịch vụ gửi email qua SMTP Gmail.
 *
 * Cải tiến:
 * - Credentials đãọc từ email.properties â€” KHÔNG hardcode trong source
 * - Tách buildAndSend() làm phương thức chung, tái sử dụng giữa sendOtp & sendNewPassword
 * - Cache Session (chỉ tạo 1 lần) để tiết kiệm tài nguyên
 * - debug mode đãọc từ file properties (false khi production)
 */
public class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());
    private static final String EMAIL_PROPS_FILE = "/email.properties";

    // â”€â”€ Cấu hình đãọc từ email.properties â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private final String senderEmail;
    private final String senderPassword;
    private final String smtpHost;
    private final String smtpPort;
    private final boolean debugMode;

    /** Session được cache â€” chỉ tạo 1 lần cho toàn bộ vòng đãời service */
    private Session cachedSession;

    public EmailService() {
        Properties props = loadEmailProperties();
        this.senderEmail    = props.getProperty("mail.sender.email",    "");
        this.senderPassword = props.getProperty("mail.sender.password", "");
        this.smtpHost       = props.getProperty("mail.smtp.host",       "smtp.gmail.com");
        this.smtpPort       = props.getProperty("mail.smtp.port",       "587");
        this.debugMode      = Boolean.parseBoolean(props.getProperty("mail.debug", "false"));
    }

    // â”€â”€ Load file cấu hình email â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private Properties loadEmailProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream(EMAIL_PROPS_FILE)) {
            if (in != null) {
                props.load(in);
                LOGGER.info("\u0110\u00e3 n\u1ea1p c\u1ea5u h\u00ecnh email t\u1eeb " + EMAIL_PROPS_FILE);
            } else {
                LOGGER.warning("Kh\u00f4ng t\u00ecm th\u1ea5y '" + EMAIL_PROPS_FILE + "'. Email s\u1ebd kh\u00f4ng ho\u1ea1t \u0111\u1ed9ng.");
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i khi \u0111\u1ecdc file c\u1ea5u h\u00ecnh email.", e);
        }
        return props;
    }

    // â”€â”€ Lấy Session (tạo 1 lần, tái sử dụng) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private Session getSession() {
        if (cachedSession == null) {
            Properties smtpProps = new Properties();
            smtpProps.put("mail.smtp.host",            smtpHost);
            smtpProps.put("mail.smtp.port",            smtpPort);
            smtpProps.put("mail.smtp.auth",            "true");
            smtpProps.put("mail.smtp.starttls.enable", "true");
            smtpProps.put("mail.smtp.ssl.trust",       smtpHost);
            smtpProps.put("mail.smtp.ssl.protocols",   "TLSv1.2");

            cachedSession = Session.getInstance(smtpProps, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });
            cachedSession.setDebug(debugMode);
        }
        return cachedSession;
    }

    // â”€â”€ Gứi email (dùng chung cho mọi loại email) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private boolean buildAndSend(String recipientEmail, String subject, String htmlContent) {
        if (senderEmail.isEmpty() || senderPassword.isEmpty()) {
            LOGGER.severe("Ch\u01b0a c\u1ea5u h\u00ecnh email/password trong email.properties!");
            return false;
        }
        try {
            MimeMessage message = new MimeMessage(getSession());
            message.setFrom(new InternetAddress(senderEmail));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
            message.setSubject(subject, "UTF-8");
            message.setContent(htmlContent, "text/html; charset=utf-8");

            Transport.send(message);
            LOGGER.info("G\u1ee9i email th\u00e0nh c\u00f4ng t\u1edbi: " + recipientEmail + " | Ti\u00eau \u0111\u1ec1: " + subject);
            return true;
        } catch (AuthenticationFailedException e) {
            LOGGER.severe("L\u1ed7i x\u00e1c th\u1ef1c Gmail! Ki\u1ec3m tra email v\u00e0 App Password trong email.properties.");
            return false;
        } catch (MessagingException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i khi g\u1eedi email t\u1edbi " + recipientEmail, e);
            return false;
        }
    }

    // â”€â”€ API công khai â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    /** Gứi email chứa mã OTP khôi phục mật khẩu. */
    public boolean sendOtpEmail(String recipientEmail, String otp) {
        String subject = "[Kh\u00e1ch S\u1ea1n Gia Minh] M\u00e3 OTP kh\u00f4i ph\u1ee5c m\u1eadt kh\u1ea9u";
        String body = "<div style='font-family:Arial,sans-serif;line-height:1.8;max-width:500px;'>"
            + "<h2 style='color:#00B365;'>Kh\u00f4i ph\u1ee5c m\u1eadt kh\u1ea9u</h2>"
            + "<p>Xin ch\u00e0o,</p>"
            + "<p>Ch\u00fang t\u00f4i nh\u1eadn \u0111\u01b0\u1ee3c y\u00eau c\u1ea7u kh\u00f4i ph\u1ee5c m\u1eadt kh\u1ea9u cho t\u00e0i kho\u1ea3n li\u00ean k\u1ebft v\u1edbi email n\u00e0y.</p>"
            + "<p>Vui l\u00f2ng s\u1eed d\u1ee5ng m\u00e3 OTP b\u00ean d\u01b0\u1edbci. M\u00e3 ch\u1ec9 c\u00f3 hi\u1ec7u l\u1eefc trong <strong>5 ph\u00fat</strong>:</p>"
            + "<p style='font-size:28px;font-weight:bold;color:#00B365;letter-spacing:6px;'>" + otp + "</p>"
            + "<p>N\u1ebfu b\u1ea1n kh\u00f4ng y\u00eau c\u1ea7u, vui l\u00f2ng b\u1ecf qua email n\u00e0y.</p>"
            + "<p>Tr\u00e2n tr\u1ecdng,<br/><strong>\u0110\u1ed9i ng\u0169 Kh\u00e1ch S\u1ea1n Gia Minh</strong></p>"
            + "</div>";
        return buildAndSend(recipientEmail, subject, body);
    }

    /** Gứi email thông báo mật khẩu mới sau khi đãặt lại thành công. */
    public boolean sendNewPasswordEmail(String recipientEmail, String newPassword) {
        String subject = "[Kh\u00e1ch S\u1ea1n Gia Minh] M\u1eadt kh\u1ea9u m\u1edbi c\u1ee7a b\u1ea1n";
        String body = "<div style='font-family:Arial,sans-serif;line-height:1.8;max-width:500px;'>"
            + "<h2 style='color:#00B365;'>\u0110\u1eb7t l\u1ea1i m\u1eadt kh\u1ea9u th\u00e0nh c\u00f4ng</h2>"
            + "<p>Xin ch\u00e0o,</p>"
            + "<p>M\u1eadt kh\u1ea9u t\u00e0i kho\u1ea3n c\u1ee7a b\u1ea1n \u0111\u00e3 \u0111\u01b0\u1ee3c \u0111\u1eb7t l\u1ea1i th\u00e0nh c\u00f4ng.</p>"
            + "<p>M\u1eadt kh\u1ea9u m\u1edbi:</p>"
            + "<p style='font-size:18px;font-weight:bold;background:#f0f0f0;padding:10px;"
            +    "border-radius:6px;display:inline-block;'>" + newPassword + "</p>"
            + "<p>Vui l\u00f2ng \u0111\u0103ng nh\u1eadp v\u00e0 <strong>\u0111\u1ed5i m\u1eadt kh\u1ea9u ngay</strong> \u0111\u1ec3 \u0111\u00e3\u1ea3m b\u1ea3o an to\u00e0n.</p>"
            + "<p>N\u1ebfu b\u1ea1n kh\u00f4ng th\u1ef1c hi\u1ec7n y\u00eau c\u1ea7u n\u00e0y, h\u00e3y li\u00ean h\u1ec7 b\u1ed9 ph\u1eadn h\u1ed7 tr\u1ee3 ngay l\u1eadp t\u1ee9c.</p>"
            + "<p>Tr\u00e2n tr\u1ecdng,<br/><strong>\u0110\u1ed9i ng\u0169 Kh\u00e1ch S\u1ea1n Gia Minh</strong></p>"
            + "</div>";
        return buildAndSend(recipientEmail, subject, body);
    }

    /** Gứi hóa đãơn đãiện tứ cho khách hàng. */
    public boolean sendInvoiceEmail(String recipientEmail, String customerName, String invoiceId, String htmlInvoiceContent) {
        String subject = "[Kh\u00e1ch S\u1ea1n Gia Minh] H\u00f3a \u0111\u01a1n \u0111i\u1ec7n t\u1ee9 #" + invoiceId;
        String body = "<div style='font-family:Arial,sans-serif;line-height:1.6;color:#333;'>"
            + "<h2 style='color:#00B365;'>C\u1ea3m \u01a1n qu\u00fd kh\u00e1ch " + customerName + "!</h2>"
            + "<p>Ch\u00fang t\u00f4i xin g\u1eedi t\u1edbi qu\u00fd kh\u00e1ch h\u00f3a \u0111\u01a1n \u0111i\u1ec7n t\u1ee9 cho k\u1ef3 l\u01b0u tr\u00fa v\u1eeba qua.</p>"
            + "<hr style='border:1px solid #eee;'/>"
            + htmlInvoiceContent
            + "<hr style='border:1px solid #eee;'/>"
            + "<p>M\u1ecdi th\u1eafc m\u1eafc vui l\u00f2ng li\u00ean h\u1ec7 hotline: <strong>1900-1234</strong>.</p>"
            + "<p>Tr\u00e2n tr\u1ecdng,<br/><strong>Kh\u00e1ch S\u1ea1n Gia Minh</strong></p>"
            + "</div>";
        return buildAndSend(recipientEmail, subject, body);
    }
}
