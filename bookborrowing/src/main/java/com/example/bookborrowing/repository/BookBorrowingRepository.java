package com.example.bookborrowing.repository;

import com.example.bookborrowing.entity.BookBorrowing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookBorrowingRepository extends JpaRepository<BookBorrowing,Integer> {

//    @Query(value = "SELECT distinct book_id FROM book_borrowing WHERE user_id = :id", nativeQuery = true)
//    List<Integer> listOfBookIdBorrowedByUserId(int id);

    // Query for books that are currently borrowed (not returned)
    @Query(value = "SELECT distinct book_id FROM book_borrowing WHERE user_id = :id AND returned = false", nativeQuery = true)
    List<Integer> listOfBookIdBorrowedByUserId(int id);

    // Query for books that have been borrowed and returned
    @Query(value = "SELECT distinct book_id FROM book_borrowing WHERE user_id = :id AND returned = true", nativeQuery = true)
    List<Integer> listOfBookIdBorrowedAndReturnedByUserId(int id);



    @Query(value = "SELECT * FROM book_borrowing WHERE book_id=:bookId" , nativeQuery = true)
    List<BookBorrowing> findAllBorrowedBooksByBookId(int bookId);

    @Query(value= "SELECT * FROM book_borrowing WHERE user_id=:userId and book_id=:bookId AND RETURNED=0", nativeQuery = true)
    BookBorrowing findByUserAndBookId(int userId, int bookId);

    @Query(value = "SELECT COUNT(*) > 0 FROM book_borrowing WHERE user_id = :userId AND book_id = :bookId AND returned = 0", nativeQuery = true)
    long existsByUserIdAndBookId( int userId,  int bookId);


    List<BookBorrowing> findByEndDateAndReturnedFalse(LocalDate endDate);




}
