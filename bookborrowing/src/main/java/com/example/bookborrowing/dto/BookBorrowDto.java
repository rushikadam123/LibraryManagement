package com.example.bookborrowing.dto;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class BookBorrowDto {

    private int userId;
    private int bookId;
    private LocalDate startDate;
    private LocalDate endDate;

    public BookBorrowDto(int userId, int bookId, LocalDate startDate, LocalDate endDate) {
        this.userId = userId;
        this.bookId = bookId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public BookBorrowDto() {
    super();
    }


    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
