package com.example.bookborrowing.service;

import com.example.bookborrowing.JWT.JWTService;
import com.example.bookborrowing.dto.EmailNotificationDto;
import com.example.bookborrowing.entity.BookBorrowing;
import com.example.bookborrowing.exceptionhandling.BookNotFoundException;
import com.example.bookborrowing.exceptionhandling.UserNotFoundException;
import com.example.bookborrowing.repository.BookBorrowingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookBorrowingService {

    @Autowired
    private BookBorrowingRepository bookBorrowingRepository;

    @Autowired
    private JWTService jwtService;


    @Autowired
    private RestTemplate restTemplate;  // For making HTTP calls to UserService

    private static final Logger logger = LoggerFactory.getLogger(BookBorrowing.class);

    private static final String USER_SERVICE_URL = "http://localhost:8080/user/getuserbyid/";
    private static final String BOOK_SERVICE_URL = "http://localhost:8080/book/checkbookexistbyid/";
    private static final String BOOK_SERVICE_BOOKBYID_URL = "http://localhost:8080/book/getbookbyid/";
    private static final String BOOK_SERVICE_UPDATEQUANTITY_URLL = "http://localhost:8080/book";
    private static final String NOTIFICATION_SERVICE_BOOKBORROWINGURL = "http://localhost:8080/notification/bookborrowemail";
    private static final String USER_SERVICE_USEREMAILURL = "http://localhost:8080/user/getuseremailbyuserid/";
    private static final String NOTIFICATION_SERVICE_BOOKRETURN_URL = "http://localhost:8080/notification/bookreturnemail";
    private static final String NOTIFICATION_SERVICE_REMINDER_URL = "http://localhost:8080/notification/duedatereminder";






    public ResponseEntity<?> borrowBook(int userId, int bookId, LocalDate startDate, LocalDate endDate) {

        String jwt = jwtService.getCurrentUserJwt();
        logger.info(" the jwt is " + jwt);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwt);
        HttpEntity<Void> userRequestEntity = new HttpEntity<>(headers);


        String userUrl = USER_SERVICE_URL + userId;
        String bookUrl = BOOK_SERVICE_URL + bookId;
        logger.info("User service URL: " + userUrl);
        logger.info("Book service URL: " + bookUrl);

        try {

            ResponseEntity<Boolean> responseUser = restTemplate.exchange(
                    userUrl,
                    HttpMethod.GET,
                    userRequestEntity,
                    Boolean.class
            );
            ResponseEntity<Boolean> responseBook = restTemplate.exchange(
                    bookUrl,
                    HttpMethod.GET,
                    userRequestEntity,
                    Boolean.class
            );

            String bookByIdUrl = BOOK_SERVICE_BOOKBYID_URL + bookId;

            ResponseEntity<Map> responseBookFullData = restTemplate.exchange(
                    bookByIdUrl,
                    HttpMethod.GET,
                    userRequestEntity,
                    Map.class
            );



            Map<String, Object> bookMap = responseBookFullData.getBody();
            logger.info(" the response of reest " + bookMap.keySet());
            logger.info(" the response of reest " + bookMap.values());
            logger.info(" the response of reest " + bookMap.entrySet());
            logger.info(" the response of reest " + bookMap.get("id"));
            bookMap.get("title");
            logger.info(" the response of reest " + bookMap.get("title"));

            Boolean userExists = responseUser.getBody();
            Boolean bookExists = responseBook.getBody();
            logger.info(" userexists" + userExists);
            logger.info(" bookExists" + bookExists);

            //////////////////////////////////////////////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////////////////////////////////////////////
            double rentRate =0.0;
            int quantity=0;
            if (bookMap != null) {
                // Directly extract values from the book map
                int bookIdFromResponse = (int)  bookMap.get("id");
                String bookTitle = (String) bookMap.get("title");
                String bookAuthor = (String) bookMap.get("author");
                String bookPublishedDate = (String) bookMap.get("publishedDate");
                 quantity = (int)bookMap.get("quantity");
                rentRate = (double) bookMap.get("rentRate");

                logger.info("Book Details - ID: {}, Title: {}, Author: {}, Published Date: {}, Quantity: {}, Rent Rate: {}",
                        bookIdFromResponse, bookTitle, bookAuthor, bookPublishedDate, quantity, rentRate);
            } else {
                logger.error("The response map does not contain the 'book' key or the map is null.");
            }

            //////////////////////////////////////////////////////////////////////////////////////////////////////////
            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            if(bookBorrowingRepository.existsByUserIdAndBookId(userId,bookId)==1)
            {
                logger.info(" book already borrowed ");
                return new ResponseEntity<>(" This book is already borrowed by the user " ,HttpStatus.OK) ;
            }
            else if(quantity <= 0)
            {
                logger.info(" Not enough quantity to borrow the book ");
                return new ResponseEntity<>(" Not enough quantity to borrow the book " ,HttpStatus.OK) ;

            }
            else {
                logger.info(" hello i am else else  if ");
                BookBorrowing bookBorrowing = new BookBorrowing(userId, bookId, startDate, endDate);
                bookBorrowing.setReturned(false);
                int newQuantity = -1 ;
                String url = BOOK_SERVICE_UPDATEQUANTITY_URLL + "/updatequantity?bookId=" + bookId + "&quantity=" + newQuantity;
                logger.info(" the update quantity of book url is " + url);


                ResponseEntity<?> response = restTemplate.exchange(url, HttpMethod.PUT, userRequestEntity, String.class);
                logger.info(" quantity response is " + response.getBody());

                String userEmailUrl = USER_SERVICE_USEREMAILURL + userId;
                logger.info(" user email url is " + userEmailUrl);
                ResponseEntity<String> userEmail = restTemplate.exchange(
                        userEmailUrl,
                        HttpMethod.GET,
                        userRequestEntity,
                        String.class
                );


                String userEmail1 = userEmail.getBody();
                logger.info(" the user email in book borrow is  " + userEmail1);
                String bookBorrowUrl =NOTIFICATION_SERVICE_BOOKBORROWINGURL;
                EmailNotificationDto emailNotificationDto = new EmailNotificationDto();
                emailNotificationDto.setUserId(userId);
                emailNotificationDto.setUserEmail(userEmail1);
                emailNotificationDto.setSubject("Book Borrowed Successfully");
                emailNotificationDto.setMessage("You have borrowed a book successfully. Please return by " + endDate);
                emailNotificationDto.setBookId(bookId);
                emailNotificationDto.setEndDate(endDate);
                sendEmailNotification(emailNotificationDto,bookBorrowUrl);

                bookBorrowingRepository.save(bookBorrowing);
            }

            return new ResponseEntity<>("Book borrowed successfully",HttpStatus.OK);

        } catch (HttpClientErrorException.NotFound ex) {
            if (ex.getMessage().contains("user")) {
                throw new UserNotFoundException("User ID " + userId + " does not exist.");

            } else if (ex.getMessage().contains("Book")) {
                throw new BookNotFoundException("Book ID " + bookId + " does not exist.");
            }
        } catch (ResourceAccessException ex) {
            logger.error("Service is unavailable: " + ex.getMessage());
            return new ResponseEntity<>("External service is unavailable. Please try again later.", HttpStatus.SERVICE_UNAVAILABLE);
        } catch (Exception ex) {
            logger.error("Error creating borrow request: " + ex.getMessage());
            return new ResponseEntity<>("User ID \" + userId + \" does not exist..", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>("Unknown error", HttpStatus.INTERNAL_SERVER_ERROR); // Fallback response

    }

    private void sendEmailNotification(EmailNotificationDto emailNotificationDto,String Url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        HttpEntity<EmailNotificationDto> request = new HttpEntity<>(emailNotificationDto, headers);
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(Url, request, String.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                logger.info("Notification email sent successfully: " + response.getBody());
            } else {
                logger.info("Failed to send notification email: " + response.getBody());
            }
        } catch (Exception ex) {
            logger.info("Error calling notification service: " + ex.getMessage());
        }
    }


//    public List<Integer> getAllBorrowedBooksByUserId(int userId) {
//        List<Integer> bookIds =  bookBorrowingRepository.listOfBookIdBorrowedByUserId(userId);
//        if (bookIds.isEmpty()) {
//            throw new UserNotFoundException("No borrowed books found for user with ID: " + userId);
//        }
//
//        return bookIds;
//
//    }


    public Map<String, List<Integer>> getAllBorrowedBooksByUserId(int userId) {
        // Get the list of currently borrowed books (returned = false)
        List<Integer> borrowedBooks = bookBorrowingRepository.listOfBookIdBorrowedByUserId(userId);

        // Get the list of books that have been borrowed and returned (returned = true)
        List<Integer> borrowedAndReturnedBooks = bookBorrowingRepository.listOfBookIdBorrowedAndReturnedByUserId(userId);

        // Throw exception if no borrowed books are found
        if (borrowedBooks.isEmpty() && borrowedAndReturnedBooks.isEmpty()) {
            throw new UserNotFoundException("No borrowed books found for user with ID: " + userId);
        }

        // Return both lists in a map
        Map<String, List<Integer>> response = new HashMap<>();
        response.put("bookBorrowed", borrowedBooks); // Currently borrowed books
        response.put("bookBorrowedAndReturned", borrowedAndReturnedBooks); // Borrowed and returned books

        return response;
    }


    public List<BookBorrowing> getborrowedbooksbybookid(int bookId) {
        List<BookBorrowing> borrowedBooks = bookBorrowingRepository.findAllBorrowedBooksByBookId(bookId);
        if (borrowedBooks.isEmpty()) {
            throw new BookNotFoundException("No books borrowed with the given book ID: " + bookId);
        }
        return borrowedBooks;
    }

    public String returnBook(int userId, int bookId) {

        String jwt = jwtService.getCurrentUserJwt();
        logger.info(" the jwt is " + jwt);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + jwt);
        HttpEntity<Void> jwtRequest = new HttpEntity<>(headers);


        String bookByIdUrl = BOOK_SERVICE_BOOKBYID_URL + bookId;

        ResponseEntity<Map> responseBook = restTemplate.exchange(
                bookByIdUrl,
                HttpMethod.GET,
                jwtRequest,
                Map.class
        );

        Map<String, Object> bookMap = responseBook.getBody();
        logger.info(" the response of reest " + bookMap.keySet());
        logger.info(" the response of reest " + bookMap.values());
        logger.info(" the response of reest " + bookMap.entrySet());
        logger.info(" the response of reest " + bookMap.get("id"));
        bookMap.get("title");
        logger.info(" the response of reest " + bookMap.get("title"));


        // we are doing this so that we get the book object using the Map<String,Object> where the object will have the book
        double rentRate=0.0;
        if (bookMap != null) {
            // Directly extract values from the book map
            int bookIdFromResponse = (int)  bookMap.get("id");
            String bookTitle = (String) bookMap.get("title");
            String bookAuthor = (String) bookMap.get("author");
            String bookPublishedDate = (String) bookMap.get("publishedDate");
            int quantity = (int)bookMap.get("quantity");
             rentRate = (double) bookMap.get("rentRate");

            logger.info("Book Details - ID: {}, Title: {}, Author: {}, Published Date: {}, Quantity: {}, Rent Rate: {}",
                    bookIdFromResponse, bookTitle, bookAuthor, bookPublishedDate, quantity, rentRate);
        } else {
            logger.error("The response map does not contain the 'book' key or the map is null.");
        }

        BookBorrowing bookBorrowing = bookBorrowingRepository.findByUserAndBookId(userId, bookId);
        if (bookBorrowing == null) {
            throw new BookNotFoundException("Book not borrowed by the user");
        }

        bookBorrowing.setReturned(true);
        bookBorrowing.setReturnDate(LocalDate.now());
        LocalDate returnDate = bookBorrowing.getReturnDate();
        LocalDate endDate = bookBorrowing.getEndDate();
        long amountDue;
        long dayDifference=0;

        if(returnDate.isAfter(endDate))
        {
             dayDifference= ChronoUnit.DAYS.between(endDate, returnDate);
            logger.info(" the difference is " + dayDifference );
        }

        amountDue = (long) (rentRate + (dayDifference*10));
        logger.info("amount due is " + amountDue);
        HttpEntity<Void> requestEntity = new HttpEntity<>(null);
        int newQuantity = 1 ;
        String url = BOOK_SERVICE_UPDATEQUANTITY_URLL + "/updatequantity?bookId=" + bookId + "&quantity=" + newQuantity;
        logger.info(" the update quantity after return  of book url is " + url);
        ResponseEntity<?> response = restTemplate.exchange(url, HttpMethod.PUT, jwtRequest, String.class);
        logger.info(" quantity response is " + response.getBody());



        String userEmailUrl = USER_SERVICE_USEREMAILURL + userId;
        logger.info(" user email url is " + userEmailUrl);
        ResponseEntity<String> userEmail = restTemplate.exchange(
                userEmailUrl,
                HttpMethod.GET,
                null,
                String.class
        );

        String userEmail1 = userEmail.getBody();
        logger.info(" the user email is in return book " + userEmail1);

        String returnUrl = NOTIFICATION_SERVICE_BOOKRETURN_URL;
        EmailNotificationDto emailNotificationDto = new EmailNotificationDto();
        emailNotificationDto.setUserId(userId);
        emailNotificationDto.setUserEmail(userEmail1);
        emailNotificationDto.setSubject("Book Returned Successfully");
        emailNotificationDto.setMessage("You have Returned  the book  with id + " + bookId  +" successfully.Your due Amount is  " + amountDue);
        emailNotificationDto.setBookId(bookId);
        emailNotificationDto.setEndDate(endDate);
        sendEmailNotification(emailNotificationDto,returnUrl);


        bookBorrowingRepository.save(bookBorrowing);
        return "Your Book with Id :" + bookId + " was returned successfully and your due amount is : " + amountDue  + " ";
    }



    @Scheduled(cron = "0 */2 * * * ?") // Runs daily at 9 AM
    public void sendReturnReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        List<BookBorrowing> dueTomorrow = bookBorrowingRepository.findByEndDateAndReturnedFalse(tomorrow);
        logger.info(" the list of reminders is " + dueTomorrow.toString());
        for (BookBorrowing borrowing : dueTomorrow) {
            sendReturnReminder(borrowing);
        }
    }

    private void sendReturnReminder(BookBorrowing borrowing) {
             logger.info(" the borrowing data is " + borrowing);
        // Get user email
        String userEmailUrl = USER_SERVICE_USEREMAILURL + borrowing.getUserId();
        ResponseEntity<String> userEmailResponse = restTemplate.exchange(
                userEmailUrl,
                HttpMethod.GET,
                null,
                String.class
        );

        String userEmail = userEmailResponse.getBody();
        EmailNotificationDto emailNotificationDto = new EmailNotificationDto();
        emailNotificationDto.setUserId(borrowing.getUserId());
        emailNotificationDto.setUserEmail(userEmail);
        emailNotificationDto.setSubject("Reminder: Book Return Due Tomorrow");
        emailNotificationDto.setMessage("This is a reminder that your borrowed book (ID: " + borrowing.getBookId() + ") is due for return by tomorrow, " + borrowing.getEndDate() + ". Please return it on time to avoid penalties.");
        emailNotificationDto.setBookId(borrowing.getBookId());
        emailNotificationDto.setEndDate(borrowing.getEndDate());

        sendEmailNotification(emailNotificationDto, NOTIFICATION_SERVICE_REMINDER_URL);
    }

























}
