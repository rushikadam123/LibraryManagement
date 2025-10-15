package com.example.notificationservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
public class Notification {
    @Id
    @GeneratedValue
            (strategy = GenerationType.IDENTITY)
    private int id;

    private int userId;
    private String message;
    private LocalDate sentDate;
    private boolean isSent;
    private String userEmail;
    private NotificationPurpose notificationPurpose;



    public Notification() {}

    public Notification(int id, int userId, String message, LocalDate sentDate, boolean isSent) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.sentDate = sentDate;
        this.isSent = isSent;
    }

    public Notification( int userId, String message, LocalDate sentDate, boolean isSent,String userEmail,NotificationPurpose notificationPurpose) {
        this.userId = userId;
        this.message = message;
        this.sentDate = sentDate;
        this.isSent = isSent;
        this.userEmail=userEmail;
        this.notificationPurpose = notificationPurpose;

    }



    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDate getSentDate() {
        return sentDate;
    }

    public void setSentDate(LocalDate sentDate) {
        this.sentDate = sentDate;
    }

    public boolean isSent() {
        return isSent;
    }

    public void setSent(boolean sent) {
        isSent = sent;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public NotificationPurpose getNotificationPurpose() {
        return notificationPurpose;
    }

    public void setNotificationPurpose(NotificationPurpose notificationPurpose) {
        this.notificationPurpose = notificationPurpose;
    }
}
