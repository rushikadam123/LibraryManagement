package com.example.bookservice.service;

import com.example.bookservice.JWT.JWTService;
import com.example.bookservice.Repository.BookRepository;
import com.example.bookservice.dto.UserDTO;
import com.example.bookservice.entity.Book;
import com.example.bookservice.exceptionhandling.BookNotFoundException;
import com.example.bookservice.exceptionhandling.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private JWTService jwtService;


    @Autowired
    private RestTemplate restTemplate;  // For making HTTP calls to UserService
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);


    private static final String USER_SERVICE_URL = "http://localhost:8080/user/getuserbyid/";

    public ResponseEntity<String> createBook(Book book) {

        String userUrl = USER_SERVICE_URL + book.getUserId();
        logger.info("User service URL: " + userUrl);

        String jwt = jwtService.getCurrentUserJwt();
        logger.info(" the jwt is " + jwt);
        try {

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + jwt);
            HttpEntity<Void> userRequestEntity = new HttpEntity<>(headers);

            ResponseEntity<Boolean> response = restTemplate.exchange(
                    userUrl,
                    HttpMethod.GET,
                    userRequestEntity,
                    Boolean.class
            );

            Boolean userExists = response.getBody();

            if (userExists == null || !userExists) {
                return new ResponseEntity<>("User ID " + book.getUserId() + " does not exist.", HttpStatus.BAD_REQUEST);
            }


            bookRepository.save(book);

            return new ResponseEntity<>("Book created successfully", HttpStatus.CREATED);

        } catch (Exception e) {
            logger.error("Error calling user service: " + e.getMessage());
            return new ResponseEntity<>("Error contacting user service.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    public Book updateBookQuantity(int bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        int newQuantity =  book.getQuantity() + quantity;
        book.setQuantity(newQuantity);
        return bookRepository.save(book);
    }


    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public boolean checkBookExistById(int id) throws BookNotFoundException {
        boolean exists = bookRepository.existsById(id);
        if (!exists) {
            throw new BookNotFoundException("Book with ID " + id + " not found");
        }
        return true;
    }

    public Book getBookById(int id) throws BookNotFoundException {
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));
    }


    public void deleteBook(int id) throws BookNotFoundException {
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));
        bookRepository.delete(book);
    }




//    public Book createBook(Book book) {
//        String userUrl = USER_SERVICE_URL + book.getUserId();
//            logger.info(" the userurl is " + userUrl);
//        try {
//            // Call the user service to check if the user exists
//          //  Boolean userExists = restTemplate.getForObject(userUrl, Boolean.class);
//            ResponseEntity<?> userExists = restTemplate.exchange(
//                    userUrl,              // URL of the user service
//                    HttpMethod.GET,       // HTTP method
//                    null,                 // No body needed for GET
//                    Boolean.class        // Response body type
//            );
//
//            logger.info(" is userexists " + userExists);
//
//
//            // Save the book if the user exists
//            return bookRepository.save(book);
//
//        } catch (HttpClientErrorException | HttpServerErrorException e) {
//            // Handle HTTP errors (4xx and 5xx status codes)
//            logger.error("Error calling user service: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
//            throw new IllegalStateException("User service returned an error: " + e.getStatusCode());
//
//        } catch (ResourceAccessException e) {
//            // Handle network errors (e.g., connection timeout)
//            logger.error("Network error while calling user service: " + e.getMessage());
//            throw new IllegalStateException("Network error while contacting the user service.");
//
//        } catch (RestClientException e) {
//            // Catch other RestTemplate exceptions
//            logger.error("RestTemplate error: " + e.getMessage());
//            throw new IllegalStateException("Error communicating with user service.");
//
//        } catch (Exception e) {
//            // Handle any other unexpected errors
//            logger.error("Unexpected error: " + e.getMessage());
//            throw new RuntimeException("An unexpected error occurred while creating the book.");
//        }
//    }
}
