package com.example.bookservice;
import com.example.bookservice.JWT.JWTService;
import com.example.bookservice.Repository.BookRepository;
import com.example.bookservice.entity.Book;
import com.example.bookservice.exceptionhandling.BookNotFoundException;
import com.example.bookservice.exceptionhandling.ResourceNotFoundException;
import com.example.bookservice.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @InjectMocks
    private BookService bookService;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private JWTService jwtService;

    @Mock
    private RestTemplate restTemplate;

    private Book book;

    @BeforeEach
    void setup() {
        book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setAuthor("Author Name");
        book.setPublishedDate(new Date());
        book.setUserId(101L);
        book.setGenre("Fiction");
        book.setQuantity(10);
        book.setRentRate(5.0);
    }

    @Test
    void testCreateBook_Success() {
        String jwtToken = "mockJwtToken";
        String userServiceUrl = "http://localhost:8080/user/getuserbyid/" + book.getUserId();

        when(jwtService.getCurrentUserJwt()).thenReturn(jwtToken);
        when(restTemplate.exchange(
                eq(userServiceUrl),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(Boolean.class)
        )).thenReturn(new ResponseEntity<>(true, HttpStatus.OK));

        when(bookRepository.save(book)).thenReturn(book);

        ResponseEntity<String> response = bookService.createBook(book);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Book created successfully", response.getBody());

        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testCreateBook_UserNotFound() {
        String jwtToken = "mockJwtToken";
        String userServiceUrl = "http://localhost:8080/user/getuserbyid/" + book.getUserId();

        when(jwtService.getCurrentUserJwt()).thenReturn(jwtToken);
        when(restTemplate.exchange(
                eq(userServiceUrl),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(Boolean.class)
        )).thenReturn(new ResponseEntity<>(false, HttpStatus.OK));

        ResponseEntity<String> response = bookService.createBook(book);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("User ID " + book.getUserId() + " does not exist.", response.getBody());

        verify(bookRepository, never()).save(book);
    }

    @Test
    void testUpdateBookQuantity_Success() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Book updatedBook = bookService.updateBookQuantity(1, 5);

        assertNotNull(updatedBook);
        assertEquals(15, updatedBook.getQuantity());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testUpdateBookQuantity_BookNotFound() {
        when(bookRepository.findById(1)).thenReturn(Optional.empty());

        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            bookService.updateBookQuantity(1, 5);
        });

        assertEquals("Book not found with id: 1", exception.getMessage());
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void testGetAllBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<Book> books = bookService.getAllBooks();

        assertNotNull(books);
        assertEquals(1, books.size());
        assertEquals("Test Book", books.get(0).getTitle());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void testGetBookById_Success() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));

        Book foundBook = bookService.getBookById(1);

        assertNotNull(foundBook);
        assertEquals("Test Book", foundBook.getTitle());
        verify(bookRepository, times(1)).findById(1);
    }

    @Test
    void testGetBookById_BookNotFound() {
        when(bookRepository.findById(1)).thenReturn(Optional.empty());

        Exception exception = assertThrows(BookNotFoundException.class, () -> {
            bookService.getBookById(1);
        });

        assertEquals("Book not found with id: 1", exception.getMessage());
        verify(bookRepository, times(1)).findById(1);
    }

    @Test
    void testDeleteBook_Success() {
        when(bookRepository.findById(1)).thenReturn(Optional.of(book));
        doNothing().when(bookRepository).delete(book);

        bookService.deleteBook(1);

        verify(bookRepository, times(1)).delete(book);
    }

    @Test
    void testDeleteBook_BookNotFound() {
        when(bookRepository.findById(1)).thenReturn(Optional.empty());

        Exception exception = assertThrows(BookNotFoundException.class, () -> {
            bookService.deleteBook(1);
        });

        assertEquals("Book not found with id: 1", exception.getMessage());
        verify(bookRepository, never()).delete(any(Book.class));
    }
}

