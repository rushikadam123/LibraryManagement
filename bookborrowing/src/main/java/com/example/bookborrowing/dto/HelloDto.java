package com.example.bookborrowing.dto;

public class HelloDto {

    private  int id ;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "HelloDto{" +
                "id=" + id +
                '}';
    }
}
