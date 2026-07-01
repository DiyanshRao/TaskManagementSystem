# Task Management Service

A production-style RESTful Task Management Service built with **Java 17** and **Spring Boot**. The project demonstrates clean layered architecture, Test-Driven Development (TDD), RESTful API design, centralized exception handling, and comprehensive unit testing.

---

# Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Web
* Bean Validation (Jakarta Validation)
* JUnit 5
* Mockito
* MockMvc
* Maven

---

# Project Overview

This application provides a REST API to manage tasks.

Each task contains:

* Unique identifier
* Title
* Description
* Status
* Due Date

The application supports the following operations:

* Create Task
* Retrieve Task by ID
* Update Task
* Delete Task
* Retrieve All Tasks (sorted by due date)

The persistence layer uses an **in-memory repository** backed by a thread-safe `ConcurrentHashMap`, making the application self-contained without requiring an external database.

---

# Architecture

The project follows a layered architecture with clear separation of responsibilities.

```text
                    HTTP Request
                          │
                          ▼
                 TaskController
                          │
                          ▼
                   TaskService
                          │
                          ▼
                   TaskRepository
                          │
                          ▼
               InMemoryTaskRepository
                          │
                          ▼
                    ConcurrentHashMap
```

Supporting layers:

```text
DTO
│
├── CreateTaskRequest
├── UpdateTaskRequest
└── TaskResponse

Mapper
│
└── TaskMapper

Domain
│
├── Task
└── TaskStatus

Exception
│
├── TaskNotFoundException
├── ApiErrorResponse
└── GlobalExceptionHandler
```

---

# Layer Responsibilities

## Controller

Responsible for:

* Handling HTTP requests
* Request validation using `@Valid`
* Returning appropriate HTTP status codes
* Delegating business logic to the service layer

The controller contains **no business logic**.

---

## Service

Responsible for business rules.

Examples include:

* Defaulting task status to `PENDING`
* Generating unique task identifiers
* Sorting tasks by due date
* Throwing business exceptions when required

The service is independent of HTTP concerns.

---

## Repository

Responsible only for persistence.

Features:

* Thread-safe
* In-memory storage
* CRUD operations
* Independent of Spring Data JPA

---

## Mapper

Responsible for converting between:

* DTOs
* Domain entities

The mapper contains no business logic.

---

## Exception Handling

A centralized `@RestControllerAdvice` converts exceptions into consistent JSON error responses.

Handled scenarios include:

* Resource not found (404)
* Request validation failures (400)
* Unexpected server errors (500)

---

# REST API

## Create Task

**POST**

```http
POST /tasks
```

### Request

```json
{
  "title": "Learn Spring Boot",
  "description": "Complete coding assignment",
  "status": "IN_PROGRESS",
  "dueDate": "2026-07-10"
}
```

### Response

**201 Created**

---

## Get Task

**GET**

```http
GET /tasks/{id}
```

### Response

**200 OK**

```json
{
  "id": "task-123",
  "title": "Learn Spring Boot",
  "description": "Complete coding assignment",
  "status": "IN_PROGRESS",
  "dueDate": "2026-07-10"
}
```

---

## Update Task

**PUT**

```http
PUT /tasks/{id}
```

Updates any supplied fields and returns the updated task.

Response:

**200 OK**

---

## Delete Task

**DELETE**

```http
DELETE /tasks/{id}
```

Response:

**204 No Content**

---

## Get All Tasks

**GET**

```http
GET /tasks
```

Returns all tasks sorted by due date.

Response:

**200 OK**

---

# Error Response Format

All errors follow a consistent structure.

```json
{
  "timestamp": "2026-07-01T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task with id 'task-123' not found.",
  "path": "/tasks/task-123",
  "validationErrors": null
}
```

Validation failures return:

```json
{
  "timestamp": "...",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed.",
  "path": "/tasks",
  "validationErrors": {
    "title": [
      "Title must not be blank"
    ],
    "dueDate": [
      "Due date must be in the future"
    ]
  }
}
```

---

# Design Decisions

## Layered Architecture

Each layer has a single responsibility:

* Controller → HTTP
* Service → Business logic
* Repository → Persistence
* Mapper → Object transformation

This keeps the application modular and easy to maintain.

---

## DTO Separation

The API contract is separated from the domain model.

Benefits include:

* Stable REST contract
* Independent validation
* Reduced coupling
* Easier API evolution

---

## In-Memory Repository

The assignment does not require a database.

A thread-safe `ConcurrentHashMap` provides:

* Fast lookups
* Simple implementation
* No external dependencies

---

## Validation

Bean Validation is applied at the controller boundary using `@Valid`.

Business validation remains inside the service layer.

---

## Exception Handling

All exceptions are translated into standardized API responses using a centralized `GlobalExceptionHandler`.

Controllers remain free of `try/catch` blocks.

---

# Testing Strategy

The project follows **Test-Driven Development (TDD)**.

## Service Tests

Business rules are verified in isolation using:

* JUnit 5
* Mockito

Repository and mapper dependencies are mocked.

Tested scenarios include:

* Task creation
* Default status
* Task retrieval
* Task updates
* Task deletion
* Task sorting
* Exception handling

---

## Controller Tests

Presentation layer tests use:

* `@WebMvcTest`
* MockMvc

Verified behaviors include:

* HTTP status codes
* JSON serialization
* Request validation
* Exception handling
* Service delegation

---

# Running the Application

```bash
mvn spring-boot:run
```

The application starts on:

```
http://localhost:8080
```

---

# Running Tests

Execute all tests using:

```bash
mvn test
```

---

# Future Improvements

Potential enhancements include:

* Persistent storage using Spring Data JPA
* Pagination and filtering
* OpenAPI / Swagger documentation
* Docker support
* Authentication and authorization
* Audit logging
* Structured logging and metrics
* Integration tests using Testcontainers

---

# Key Principles Followed

* SOLID Principles
* Separation of Concerns
* Layered Architecture
* RESTful API Design
* Test-Driven Development (TDD)
* Constructor-Based Dependency Injection
* Centralized Exception Handling
* Clean Code Practices
