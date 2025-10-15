# Library Management System

A microservices-based **Library Management System** built with Spring Boot, Spring Cloud, and Eureka Server. It allows users to register, manage profiles, borrow books, and receive email notifications for overdue books. The system implements role-based access control with JWT authentication, a central API Gateway, and clean service-to-service communication.

---

## Overview

The Library App enables:

- Users to register, manage profiles, and borrow books.  
- Librarians to add, update, or delete books.  
- Automatic email notifications for overdue returns.  
- Role-based access and secure JWT-based authentication.  
- Centralized API Gateway for all service routing and validation.

---

## Architecture

               +---------------------+
               |     API Gateway     |
               | (JWT + Security)    |
               +---------+-----------+
                         |
+----------------+ +-------------------+ +----------------+
| User Service | | Book Service | | Borrow Service |
|(Auth + Roles) | |(CRUD on Books) | |(Borrow/Return) |
+----------------+ +-------------------+ +----------------+
|
+-------------------+
| Eureka Server |
| (Service Registry)|
+-------------------+



Each service registers itself with the Eureka Server and communicates via Feign Clients or RestTemplate, ensuring modularity and scalability.

---

## Tech Stack

| Layer          | Technology |
|----------------|-------------|
| Backend        | Spring Boot, Spring Cloud (Eureka, Gateway), Java 17 |
| Security       | Spring Security, JWT Authentication |
| Database       | MySQL |
| Communication  | OpenFeign / RestTemplate |
| Build Tool     | Maven |
| Logging        | SLF4J / Logback |
| Email Service  | JavaMail API (for overdue notifications) |

---

## Features

### User Features
- Register and manage user profiles (CRUD)
- Borrow and return books
- Receive overdue notifications via email

### Librarian Features
- Add, update, and delete book records
- Monitor borrowing activity

---

## Authentication & Authorization

- Role-based JWT authentication (User / Librarian)  
- Access restricted per endpoint

---

## API Gateway

- Routes and secures all service calls  
- Filters with JWT validation

---

## Inter-Service Communication

- Implemented via Feign Client and RestTemplate  
- Each service independently manages its own database

---

## Robust Backend

- Global exception handling with custom error responses  
- Centralized logging (info, warn, error levels)  
- Input validation using Spring Validation

---

## Project Structure

BookManagementSystem/
│
├── apigateway/ # Handles routing & authentication
│ ├── config/
│ │ ├── GatewayConfig.java
│ │ ├── SecurityConfig.java
│ │ └── JwtAuthenticationFilter.java
│ ├── service/
│ │ └── UserServiceClient.java
│ └── resources/
│ └── application.yml
│
├── bookservice/ # Manages books and inventory
│ ├── controller/BookController.java
│ ├── entity/Book.java
│ ├── repository/BookRepository.java
│ ├── service/BookService.java
│ ├── exceptionhandling/
│ └── resources/application.yml
│
├── userservice/ # Handles user registration & login
│ ├── controller/LoginController.java
│ ├── entity/User.java
│ ├── config/SecurityConfig.java
│ └── resources/application.yml
│
├── bookborrowing/ # Manages book borrowing and returns
│ ├── controller/BorrowController.java
│ ├── entity/BorrowRecord.java
│ └── resources/application.yml
│
└── eurekaserver/ # Service registry
└── resources/application.yml


---

## API Endpoints

### User Service

| Method | Endpoint | Description |
|--------|-----------|-------------|
| POST   | /api/users/register | Register new user |
| POST   | /api/users/login | Authenticate and get JWT |
| GET    | /api/users/profile/{id} | Get user profile |
| PUT    | /api/users/profile/{id} | Update user profile |
| DELETE | /api/users/profile/{id} | Delete user profile |

### Book Service

| Method | Endpoint | Description |
|--------|-----------|-------------|
| GET    | /api/books | Get all books |
| POST   | /api/books | Add a new book |
| PUT    | /api/books/{id} | Update book info |
| DELETE | /api/books/{id} | Delete a book |

### Borrow Service

| Method | Endpoint | Description |
|--------|-----------|-------------|
| POST   | /api/borrow | Borrow a book |
| PUT    | /api/borrow/return/{id} | Return a borrowed book |
| GET    | /api/borrow/user/{id} | Get all borrowed books of a user |

---

## Future Enhancements

- Add frontend (Angular / React) integration  
- Implement email templates with HTML styling  
- Add admin dashboard for analytics  
- Enable book search and filters  
- Integrate centralized logging with ELK Stack  
- Deploy via Docker Compose or Kubernetes
