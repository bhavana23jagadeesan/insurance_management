package service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class EmailService {
    private static final String CONFIG_FILE = "src/email_config.properties";
    private static Properties props = new Properties();

    static {
        try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Could not load email config: " + e.getMessage());
            // Fallback defaults for Gmail
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.user", "YOUR_EMAIL@gmail.com");
            props.put("mail.password", "YOUR_APP_PASSWORD");
        }
    }

    public static void sendClaimNotification(String recipientEmail, int claimId, String status) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getProperty("mail.user"), props.getProperty("mail.password"));
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.user")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Insurance Claim Update: #" + claimId);

            String body = "Dear Customer,\n\n" +
                          "Your insurance claim #" + claimId + " has been " + status + ".\n\n" +
                          "Thank you for choosing NextGen Insurance.";
            
            message.setText(body);

            Transport.send(message);
            System.out.println("Email sent successfully (" + status + ") to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public static void sendLoginNotification(String recipientEmail, String customerName, String username, String password) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getProperty("mail.user"), props.getProperty("mail.password"));
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.user")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("New Login Detected: NextGen Insurance");

            String body = "Dear " + customerName + ",\n\n" +
                          "A new login was detected for your account at " + new java.util.Date() + ".\n\n" +
                          "Your login credentials used:\n" +
                          "Username: " + username + "\n" +
                          "Password: " + password + "\n\n" +
                          "If this was not you, please secure your account immediately.\n\n" +
                          "Thank you for choosing NextGen Insurance.";
            
            message.setText(body);
            Transport.send(message);
            System.out.println("Login notification sent to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send login email: " + e.getMessage());
        }
    }

    public static void sendRegistrationNotification(String recipientEmail, String customerName, String username, String password) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getProperty("mail.user"), props.getProperty("mail.password"));
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.user")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Welcome to NextGen Insurance!");

            String body = "Dear " + customerName + ",\n\n" +
                          "Your account has been successfully created. Welcome to the family!\n\n" +
                          "Here are your login credentials:\n" +
                          "Username: " + username + "\n" +
                          "Password: " + password + "\n\n" +
                          "You can now log in to purchase policies and manage your claims.\n\n" +
                          "Best Regards,\nThe NextGen Team";
            
            message.setText(body);
            Transport.send(message);
            System.out.println("Registration welcome email sent to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send registration email: " + e.getMessage());
        }
    }

    public static void sendPolicyPurchaseNotification(String recipientEmail, String customerName, int cpId, String policyName) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getProperty("mail.user"), props.getProperty("mail.password"));
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.user")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Policy Purchase Confirmation: " + policyName);

            String body = "Dear " + customerName + ",\n\n" +
                          "Thank you for purchasing the " + policyName + " policy.\n" +
                          "Your Customer Policy ID (Holding ID) is: " + cpId + "\n\n" +
                          "You can use this ID to pay premiums and file claims.\n\n" +
                          "Best Regards,\nNextGen Insurance";
            
            message.setText(body);
            Transport.send(message);
            System.out.println("Purchase confirmation email sent to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send purchase email: " + e.getMessage());
        }
    }

    public static void sendPremiumPaymentNotification(String recipientEmail, String customerName, int cpId, double amount, String statusJson) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getProperty("mail.user"), props.getProperty("mail.password"));
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.user")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Premium Payment Receipt: Holding ID #" + cpId);

            String body = "Dear " + customerName + ",\n\n" +
                          "We have received your premium payment of $" + amount + " for Policy #" + cpId + ".\n\n" +
                          "Thank you for staying protected with us.";
            
            message.setText(body);
            Transport.send(message);
            System.out.println("Payment receipt email sent to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send payment email: " + e.getMessage());
        }
    }

    public static void sendClaimFiledNotification(String recipientEmail, int claimId, double amount) {
        if (recipientEmail == null || recipientEmail.isEmpty()) return;

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(props.getProperty("mail.user"), props.getProperty("mail.password"));
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.user")));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Claim Filed Successfully: #" + claimId);

            String body = "Dear Customer,\n\n" +
                          "Your insurance claim #" + claimId + " for $" + amount + " has been successfully filed and is currently PENDING approval.\n\n" +
                          "You can check your status in the portal.\n\n" +
                          "Thank you for choosing NextGen Insurance.";
            
            message.setText(body);

            Transport.send(message);
            System.out.println("Claim Filed notification sent to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send Claim Filed email: " + e.getMessage());
        }
    }

    // Main method for testing SMTP settings
    public static void main(String[] args) {
        System.out.println("Starting Email Service Test...");
        System.out.println("Using Sender: " + props.getProperty("mail.user"));
        sendClaimNotification(props.getProperty("mail.user"), 999, "TEST_SUCCESS");
    }
}
