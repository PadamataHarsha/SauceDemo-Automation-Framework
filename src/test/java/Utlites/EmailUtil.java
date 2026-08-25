package Utlites;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.io.File;
import java.util.Properties;

/**
 * Reusable email utility for sending execution reports.
 */
public class EmailUtil {

    private static final String KEY_SENDER = "email.sender";
    private static final String KEY_PASSWORD = "email.password";
    private static final String KEY_RECIPIENT = "email.recipient";
    private static final String KEY_SMTP_HOST = "email.smtp.host";
    private static final String KEY_SMTP_PORT = "email.smtp.port";
    private static final String KEY_SMTP_AUTH = "email.smtp.auth";
    private static final String KEY_SMTP_STARTTLS = "email.smtp.starttls.enable";

    private EmailUtil() {
        // Utility class
    }

    public static void sendReportEmail(String reportFilePath, int passed, int failed, int skipped) throws Exception {
        String sender = valueOrEmpty(ConfigReader.getProperty(KEY_SENDER));
        String password = valueOrEmpty(ConfigReader.getProperty(KEY_PASSWORD));
        String recipient = valueOrEmpty(ConfigReader.getProperty(KEY_RECIPIENT));

        if (sender.isEmpty() || password.isEmpty() || recipient.isEmpty()) {
            throw new IllegalStateException(
                    "Missing email configuration in config.properties. " +
                    "Required keys: email.sender, email.password, email.recipient");
        }

        File reportFile = new File(reportFilePath);
        if (!reportFile.exists()) {
            throw new IllegalStateException("Report file not found: " + reportFile.getAbsolutePath());
        }

        Properties props = buildMailProperties();

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(sender, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
        message.setSubject("Automation Execution Report");

        String body = buildSummaryBody(passed, failed, skipped);

        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body);

        MimeBodyPart attachmentPart = new MimeBodyPart();
        attachmentPart.attachFile(reportFile);

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(attachmentPart);

        message.setContent(multipart);

        try {
            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    private static Properties buildMailProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", withDefault(ConfigReader.getProperty(KEY_SMTP_HOST), "smtp.gmail.com"));
        props.put("mail.smtp.port", withDefault(ConfigReader.getProperty(KEY_SMTP_PORT), "587"));
        props.put("mail.smtp.auth", withDefault(ConfigReader.getProperty(KEY_SMTP_AUTH), "true"));
        props.put("mail.smtp.starttls.enable", withDefault(ConfigReader.getProperty(KEY_SMTP_STARTTLS), "true"));
        return props;
    }

    private static String buildSummaryBody(int passed, int failed, int skipped) {
        return "Automation Execution Complete\n" +
                "Tests Passed: " + passed + "\n" +
                "Tests Failed: " + failed + "\n" +
                "Tests Skipped: " + skipped + "\n";
    }

    private static String withDefault(String value, String defaultValue) {
        String cleanValue = valueOrEmpty(value);
        return cleanValue.isEmpty() ? defaultValue : cleanValue;
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}

