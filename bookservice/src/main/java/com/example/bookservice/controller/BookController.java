package com.example.bookservice.controller;

import com.example.bookservice.entity.Book;
import com.example.bookservice.exceptionhandling.BookNotFoundException;
import com.example.bookservice.exceptionhandling.ResourceNotFoundException;
import com.example.bookservice.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;


    @GetMapping("hello")
    public String helloBook()
    {
        return " hello from book controller  which is authenticated ";
    }

    @GetMapping("simplehello")
    public String simpleHelloBook()
    {
        return " Simple hello book which is not authenticated  ";
    }

    @PostMapping("accessdenied")
    public String accessdenied()
    {
        return " Sorry you are not authorized user  ";
    }


    @PostMapping("createbook")
    public ResponseEntity<?> createBook(@RequestBody Book book) {
        ResponseEntity<String> response = bookService.createBook(book);
        return response;
    }



    @PutMapping("/updatequantity")
    public ResponseEntity<?> updateBookQuantity(@RequestParam int bookId, @RequestParam int quantity) {
        try {
            Book updatedBook = bookService.updateBookQuantity(bookId, quantity);
            return new ResponseEntity<String>(" Book Updated Successfully",HttpStatus.CREATED );
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: " + ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + ex.getMessage());
        }
    }

    @GetMapping("/getallbooks")
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(books); // 204 if no books are found
        }
        return ResponseEntity.ok(books); // 200 if books are found
    }

    @GetMapping("/getbookbyid/{id}")
    public ResponseEntity<?> getBookById(@PathVariable int id) {
        try {
            Book book = bookService.getBookById(id);
            return ResponseEntity.ok(book); // 200 OK with book data
        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not found with id: " + id); // 404 if not found
        }
    }


    @GetMapping("/getmapofbookbyid/{id}")
    public ResponseEntity<?> getmapofbookbyid(@PathVariable int id) {
        try {
            Book book = bookService.getBookById(id);
            Map<String,Object> map  = new HashMap<>();
            map.put("book" , book);
            return ResponseEntity.ok(map);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not found with id: " + id); // 404 if not found
        }
    }




    @GetMapping("/checkbookexistbyid/{id}")
    public ResponseEntity<?> checkBookExistById(@PathVariable int id) {
        try {
            boolean bookExists = bookService.checkBookExistById(id);
            return ResponseEntity.ok(bookExists);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not found with id: " + id);
        }
    }




    @DeleteMapping("/deletebook/{id}")
    public ResponseEntity<String> deleteBook(@PathVariable int id) {
        try {
            bookService.deleteBook(id);
            return new ResponseEntity<String>("Book Deleted successfully",HttpStatus.OK);
        } catch (BookNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not found with id: " + id); // 404 if book not found
        }
    }




}
