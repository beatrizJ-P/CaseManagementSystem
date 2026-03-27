package service;
import model.Notification;

public class NotificationService {
    
    
    public void sendNotification(Notification notification) {
        // Logic to send the notification (e.g., via email, SMS, etc.)
        System.out.println("Sending notification: " + notification.getMessage());
    }
    public void createNotification(String recipient, String message) {
        Notification notification = new Notification(message);
        sendNotification(notification);
    }

    public void displayNotification(Notification notification) {
        // Logic to display the notification to the user
        System.out.println("Displaying notification: " + notification.getMessage());
    }

    public void sendEmailNotification(String email, String message) {
        // Logic to send an email notification
        System.out.println("Sending email to " + email + ": " + message);
    }

    public void saveNotification(Notification notification) {
        // Logic to save the notification to a database or file
        System.out.println("Saving notification: " + notification.getMessage());
    }
}