package com.example.notificationservice.controller;
import com.example.notificationservice.entity.EmailNotificationDto;
import com.example.notificationservice.service.NotificationServiice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);


    @Autowired
    private NotificationServiice notificationService;

    @Value("${spring.mail.username}")
    private String emailFrom;

    @GetMapping("/sendemail")
    public ResponseEntity<?> sendEmail()
    {
        logger.info(" sender is " + emailFrom );
        String messageBody = "this is the body of the mail that we are testing ";
        notificationService.sendEmail(emailFrom,"Testing mail from Spring boot2222222" , messageBody);
        return new ResponseEntity<String>("Mail send successfully " , HttpStatus.OK);
    }



    @PostMapping("/bookborrowemail")
    public ResponseEntity<?> sendEmailWhenUserBorrowsBook(@RequestBody EmailNotificationDto emailNotificationDto)
    {
        logger.info(" sender is " + emailFrom );
        notificationService.sendEmailWhenUserBorrowsBook(emailNotificationDto);

        return new ResponseEntity<String>("Mail send successfully " , HttpStatus.OK);
    }


    @PostMapping("/bookreturnemail")
    public ResponseEntity<?> sendEmailWhenUserReturnsTheBook(@RequestBody EmailNotificationDto emailNotificationDto)
    {
        logger.info(" sender is " + emailFrom );
        logger.info(" sending email to " + emailNotificationDto.getUserEmail());
        logger.info(" the message body is " + emailNotificationDto.getMessage());
        notificationService.sendEmailWhenUserReturnsTheBook(emailNotificationDto);
        return new ResponseEntity<String>("Book Return Mail send successfully to user  " + emailNotificationDto.getUserId() , HttpStatus.OK);
    }

    @PostMapping("/duedatereminder")
    public ResponseEntity<?> duedatereminder(@RequestBody EmailNotificationDto emailNotificationDto)
    {
        logger.info(" sender is " + emailFrom );
        logger.info(" sending email to " + emailNotificationDto.getUserEmail());
        logger.info(" the message body is " + emailNotificationDto.getMessage());
        notificationService.sendBookDueReminder(emailNotificationDto);
        return new ResponseEntity<String>("Book reminder Mail send successfully to user  " + emailNotificationDto.getUserId() , HttpStatus.OK);
    }





//
//    @PostMapping("/borrow")
//    public String notifyOnBorrow(@RequestBody email) {
//        notificationService.notifyOnBorrow(userId, userEmail, bookId, endDate);
//        return "Borrow notification sent!";
//    }




//
//    @PostMapping("/overdue")
//    public String notifyOverdueReturn(@RequestParam int userId, @RequestParam String userEmail,
//                                      @RequestParam int bookId, @RequestParam LocalDateTime endDate) {
//        notificationService.notifyOverdueReturn(userId, userEmail, bookId, endDate);
//        return "Overdue notification sent!";
//    }
//
//    @PostMapping("/return")
//    public String notifyReturnConfirmation(@RequestParam int userId, @RequestParam String userEmail,
//                                           @RequestParam int bookId, @RequestParam long amountDue) {
//        notificationService.notifyReturnConfirmation(userId, userEmail, bookId, amountDue);
//        return "Return confirmation sent!";
//    }


    @GetMapping("/hello")
    public ResponseEntity<?> hello()
    {
        logger.info(" Hello Worked "  );
        return new ResponseEntity<String>("Hello send successfully " , HttpStatus.OK);
    }

}
