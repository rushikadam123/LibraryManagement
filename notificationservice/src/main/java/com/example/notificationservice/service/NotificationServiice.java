package com.example.notificationservice.service;

import com.example.notificationservice.entity.EmailNotificationDto;
import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.entity.NotificationPurpose;
import com.example.notificationservice.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class NotificationServiice {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String emailFrom;

    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }



//    // Method to send an email notification
//    private void sendEmail(String toEmail, String subject, String body) throws Exception  {
//        MimeMessage message = mailSender.createMimeMessage();
//        MimeMessageHelper helper = new MimeMessageHelper(message, true);
//
//        helper.setTo(toEmail);
//        helper.setSubject(subject);
//        helper.setText(body, true);
//        mailSender.send(message);
//    }
//
    public void sendEmailWhenUserReturnsTheBook(EmailNotificationDto emailNotificationDto) {

            try {
                sendEmail(emailNotificationDto.getUserEmail(),emailNotificationDto.getSubject(),emailNotificationDto.getMessage());
              //  mailSender.send(message);


                Notification notification = new Notification();
                notification.setUserId(emailNotificationDto.getUserId());
                notification.setUserEmail(emailNotificationDto.getUserEmail());
                notification.setMessage(emailNotificationDto.getMessage());
                notification.setSentDate(LocalDate.now());
                notification.setSent(true);
                notification.setNotificationPurpose(NotificationPurpose.BOOK_RETURNED);

                notificationRepository.save(notification);

            } catch (Exception e) {
                // We do this because to know that email was not send  , we had the error
                Notification notification = new Notification();
                notification.setUserId(emailNotificationDto.getUserId());
                notification.setUserEmail(emailNotificationDto.getUserEmail());
                notification.setMessage("Failed to send return book  email for Book ID: " + emailNotificationDto.getBookId());
                notification.setSentDate(LocalDate.now());
                notification.setSent(false);
                notification.setNotificationPurpose(NotificationPurpose.BOOK_BORROWED);

                notificationRepository.save(notification);
            }
        }


    public void sendBookDueReminder(EmailNotificationDto emailNotificationDto) {

        try {
            sendEmail(emailNotificationDto.getUserEmail(),emailNotificationDto.getSubject(),emailNotificationDto.getMessage());
            //  mailSender.send(message);


            Notification notification = new Notification();
            notification.setUserId(emailNotificationDto.getUserId());
            notification.setUserEmail(emailNotificationDto.getUserEmail());
            notification.setMessage(emailNotificationDto.getMessage());
            notification.setSentDate(LocalDate.now());
            notification.setSent(true);
            notification.setNotificationPurpose(NotificationPurpose.BOOK_DUE);

            notificationRepository.save(notification);

        } catch (Exception e) {
            // We do this because to know that email was not send  , we had the error
            Notification notification = new Notification();
            notification.setUserId(emailNotificationDto.getUserId());
            notification.setUserEmail(emailNotificationDto.getUserEmail());
            notification.setMessage("Failed to send  book reminder email for Book ID: " + emailNotificationDto.getBookId()  );
            notification.setSentDate(LocalDate.now());
            notification.setSent(false);
            notification.setNotificationPurpose(NotificationPurpose.BOOK_BORROWED);

            notificationRepository.save(notification);
        }
    }


    public void sendEmailWhenUserBorrowsBook(EmailNotificationDto emailNotificationDto) {

        try {
            sendEmail(emailNotificationDto.getUserEmail(),emailNotificationDto.getSubject(),emailNotificationDto.getMessage() + "\nBook ID: " + emailNotificationDto.getBookId() +
                    "\nReturn by: " + emailNotificationDto.getEndDate());

            //  mailSender.send(message);
            Notification notification = new Notification();
            notification.setUserId(emailNotificationDto.getUserId());
            notification.setUserEmail(emailNotificationDto.getUserEmail());
            notification.setMessage("Book with ID: " + emailNotificationDto.getBookId() + " has been borrowed. " +
                    "Return by " + emailNotificationDto.getEndDate());
            notification.setSentDate(LocalDate.now());
            notification.setSent(true);
            notification.setNotificationPurpose(NotificationPurpose.BOOK_BORROWED);

            notificationRepository.save(notification);

        } catch (Exception e) {
            // We do this because to know that email was not send  , we had the error
            Notification notification = new Notification();
            notification.setUserId(emailNotificationDto.getUserId());
            notification.setUserEmail(emailNotificationDto.getUserEmail());
            notification.setMessage("Failed to send borrow email for Book ID: " + emailNotificationDto.getBookId());
            notification.setSentDate(LocalDate.now());
            notification.setSent(false);
            notification.setNotificationPurpose(NotificationPurpose.BOOK_BORROWED);

            notificationRepository.save(notification);
        }
    }


//
//    public void notifyOverdueReturn(int userId, String userEmail, int bookId, LocalDateTime endDate) {
//        String message = "Reminder: Book ID " + bookId + " was due on " + endDate +
//                ". Please return it to avoid penalties.";
//        saveAndSendNotification(userId, userEmail, "Overdue Book Reminder", message);
//    }
//
//    public void notifyReturnConfirmation(int userId, String userEmail, int bookId, long amountDue) {
//        String message = "You have returned book ID " + bookId + " successfully.";
//        if (amountDue > 0) {
//            message += " Amount due: " + amountDue;
//        }
//        saveAndSendNotification(userId, userEmail, "Book Return Confirmation", message);
//    }
//
//    private void saveAndSendNotification(int userId, String userEmail, String subject, String messageContent) {
//        Notification notification = new Notification(userId, messageContent, LocalDateTime.now(), false,);
//        notificationRepository.save(notification);
//
//        try {
//            sendEmail(userEmail, subject, messageContent);
//            notification.setSent(true);
//            notificationRepository.save(notification);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

}
