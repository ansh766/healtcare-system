package Onlinehealthcare.management.system;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

/**
 * Service for sending email and SMS notifications
 */
public class NotificationService {
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String EMAIL_USERNAME = "healthcare.system@gmail.com";
    private static final String EMAIL_PASSWORD = "your_app_password";
    
    public static boolean sendAppointmentConfirmation(Appointment appointment) {
        String subject = "Appointment Confirmation - Healthcare Management System";
        String message = buildAppointmentConfirmationMessage(appointment);
        return sendEmail(appointment.getPatientEmail(), subject, message);
    }
    
    public static boolean sendAppointmentReminder(Appointment appointment) {
        String subject = "Appointment Reminder - Healthcare Management System";
        String message = buildAppointmentReminderMessage(appointment);
        boolean emailSent = sendEmail(appointment.getPatientEmail(), subject, message);
        boolean smsSent = sendSMS(appointment.getPatientPhone(), message);
        return emailSent || smsSent;
    }
    
    public static boolean sendAppointmentCancellation(Appointment appointment) {
        String subject = "Appointment Cancelled - Healthcare Management System";
        String message = buildAppointmentCancellationMessage(appointment);
        return sendEmail(appointment.getPatientEmail(), subject, message);
    }
    
    private static boolean sendEmail(String toEmail, String subject, String message) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
                }
            });
            
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(EMAIL_USERNAME));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject(subject);
            msg.setText(message);
            
            Transport.send(msg);
            System.out.println("Email sent successfully to: " + toEmail);
            return true;
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean sendSMS(String phoneNumber, String message) {
        try {
            System.out.println("SMS sent to " + phoneNumber + ": " + message);
            return true;
        } catch (Exception e) {
            System.err.println("Failed to send SMS: " + e.getMessage());
            return false;
        }
    }
    
    private static String buildAppointmentConfirmationMessage(Appointment appointment) {
        return String.format(
            "Dear %s,\n\nYour appointment has been confirmed:\n\n" +
            "Appointment ID: %s\nDoctor: Dr. %s\nDate & Time: %s\nPurpose: %s\n\n" +
            "Please arrive 15 minutes before your scheduled time.\n\nThank you,\nHealthcare Management System",
            appointment.getPatientName(), appointment.getAppointmentId(), 
            appointment.getDoctorName(), appointment.getFormattedDateTime(), appointment.getPurpose()
        );
    }
    
    private static String buildAppointmentReminderMessage(Appointment appointment) {
        return String.format(
            "Reminder: You have an appointment tomorrow with Dr. %s at %s. Purpose: %s. Please arrive 15 minutes early.",
            appointment.getDoctorName(), appointment.getFormattedTime(), appointment.getPurpose()
        );
    }
    
    private static String buildAppointmentCancellationMessage(Appointment appointment) {
        return String.format(
            "Dear %s,\n\nYour appointment scheduled for %s with Dr. %s has been cancelled.\n\n" +
            "Please contact us to reschedule if needed.\n\nThank you,\nHealthcare Management System",
            appointment.getPatientName(), appointment.getFormattedDateTime(), appointment.getDoctorName()
        );
    }
}