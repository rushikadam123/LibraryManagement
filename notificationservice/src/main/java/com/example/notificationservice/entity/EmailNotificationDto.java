package com.example.notificationservice.entity;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class EmailNotificationDto {

    private int userId;
    private String userEmail;
    private String subject;
    private String message;
    private int bookId;
    private LocalDate endDate;

    public EmailNotificationDto(int userId, String userEmail, String subject, String message, int bookId, LocalDate endDate) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.subject = subject;
        this.message = message;
        this.bookId = bookId;
        this.endDate = endDate;
    }

    public EmailNotificationDto() {
        super();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    @Override
    public String toString() {
        return "emailnotificationdto{" +
                "userId=" + userId +
                ", userEmail='" + userEmail + '\'' +
                ", subject='" + subject + '\'' +
                ", message='" + message + '\'' +
                ", bookId=" + bookId +
                ", endDate=" + endDate +
                '}';
    }
}
