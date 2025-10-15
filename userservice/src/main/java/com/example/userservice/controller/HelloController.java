package com.example.userservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class HelloController {

    @GetMapping("/simplehello")
    public String hello() {
        return "Hello from UserService!";
    }
    @GetMapping("/user-info/{userId}")
    public String getUserInfo(@PathVariable String userId) {
        // Here, you can simulate fetching user info from a database
        // For simplicity, we'll just return a hardcoded response
        return "User Info for ID " + userId + ": Name=John Doe, Email=johndoe@example.com";
    }
}
