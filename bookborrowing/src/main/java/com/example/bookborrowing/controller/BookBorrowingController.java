package com.example.bookborrowing.controller;


import com.example.bookborrowing.dto.BookBorrowDto;
import com.example.bookborrowing.dto.HelloDto;
import com.example.bookborrowing.entity.BookBorrowing;
import com.example.bookborrowing.exceptionhandling.BookNotFoundException;
import com.example.bookborrowing.exceptionhandling.UserNotFoundException;
import com.example.bookborrowing.service.BookBorrowingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/borrow")
public class BookBorrowingController {

    private static final Logger logger = LoggerFactory.getLogger(BookBorrowingController.class);
    @Autowired
    private BookBorrowingService bookBorrowingService;


    @GetMapping("/hello")
    public String hello(HttpServletResponse response , HttpServletRequest request)
    {
        logger.info(" hello in USER endpoint");
        return "USER USER USER in book borrowing  ";
    }


    @GetMapping("testrequestbody")
    public ResponseEntity<?> hellorequestbody()
    {

        logger.info(" hello in request body");
        return new ResponseEntity<>("hello world in in i n",HttpStatus.OK);
    }

    @PostMapping("testrequestbody1111")
    public ResponseEntity<?> hellorequestbody111(@RequestBody HelloDto helloDto)
    {

        logger.info(" hello in request body" + helloDto.toString());
        return new ResponseEntity<>(helloDto,HttpStatus.OK);
    }





    @PostMapping("/borrowbook")
//    public ResponseEntity<?> borrowBook(@RequestParam int userId,
//                                        @RequestParam int bookId,
//                                        @RequestParam @DateTimeFormat(pattern="yyyy-MM-dd") LocalDate startDate
//                                        )
    public ResponseEntity<?> borrowBook(@RequestBody BookBorrowDto bookBorrowingRequestDTO) {

        {
            try {
                logger.info(" Entered the book borrowing method ");
                //   logger.info(" the type of start date is " + startDate.getClass());
                int userId = bookBorrowingRequestDTO.getUserId();
                int bookId = bookBorrowingRequestDTO.getBookId();
                LocalDate startDate = bookBorrowingRequestDTO.getStartDate();
                LocalDate endDate = bookBorrowingRequestDTO.getEndDate();


                ResponseEntity<?> response = bookBorrowingService.borrowBook(userId, bookId, startDate, endDate);
                // return ResponseEntity.status(HttpStatus.CREATED).body("Book borrowed successfully");
                return response;
            } catch (BookNotFoundException | UserNotFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: " + ex.getMessage());
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + ex.getMessage());
            }
        }
    }


//    @GetMapping("/getborrowedbooksbyuserid/{userId}")
//    public ResponseEntity<?> getAllBorrowedBooksByUserId(@PathVariable int userId) {
//        try {
//            List<Integer> borrowedBooksByUser = bookBorrowingService.getAllBorrowedBooksByUserId(userId);
//            Map<String, Object> response = new HashMap<>();
//            response.put("message", "These are the books borrowed by user ID: " + userId);
//            response.put("books", borrowedBooksByUser);
//            return ResponseEntity.ok(response);
//
//        } catch (UserNotFoundException ex) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error1: " + ex.getMessage());
//        } catch (Exception ex) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + ex.getMessage());
//        }
//    }


    @GetMapping("/getborrowedbooksbyuserid/{userId}")
    public ResponseEntity<?> getAllBorrowedBooksByUserId(@PathVariable int userId) {
        try {
            // Get both borrowed and borrowed-and-returned books
            Map<String, List<Integer>> borrowedBooks = bookBorrowingService.getAllBorrowedBooksByUserId(userId);

            // Create response map with appropriate message
            Map<String, Object> response = new HashMap<>();
            response.put("message", "These are the books borrowed by user ID: " + userId);
            response.put("bookBorrowed", borrowedBooks.get("bookBorrowed"));
            response.put("bookBorrowedAndReturned", borrowedBooks.get("bookBorrowedAndReturned"));

            return ResponseEntity.ok(response);

        } catch (UserNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error1: " + ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + ex.getMessage());
        }
    }


    @GetMapping("/getborrowedbooksbybookid/{bookId}")
    public ResponseEntity<?> getborrowedbooksbybookid(@PathVariable int bookId) {
        try {
            List<BookBorrowing> borrowedBook = bookBorrowingService.getborrowedbooksbybookid(bookId);
            return ResponseEntity.ok(borrowedBook);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: " + ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + ex.getMessage());
        }
    }

    @PostMapping("/returnbook")
    public ResponseEntity<?> returnBook(@RequestParam int userId, @RequestParam int bookId) {
        try {
            String message = bookBorrowingService.returnBook(userId, bookId);
            return ResponseEntity.status(HttpStatus.OK).body(message);
        } catch (BookNotFoundException | UserNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: " + ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + ex.getMessage());
        }
    }


    }

