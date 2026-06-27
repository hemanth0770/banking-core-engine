<<<<<<< HEAD
 
## Project Architecture 
![System Preview](docs/images/architecture.png) 
=======
# Banking Core Engine

Enterprise-grade Banking Backend System built using **Spring Boot 3** following layered architecture and RESTful API design principles.

The project demonstrates secure authentication, account management, transaction processing, Redis integration, PDF statement generation, email notifications, role-based access control, and audit logging.

The goal of this project was to learn and implement backend concepts commonly used in enterprise Java applications.
---

# Features

## Authentication & Security

* JWT Authentication
* Access Token & Refresh Token Flow
* Redis-based Refresh Token Storage
* Role-Based Access Control (RBAC)
* BCrypt Password Encryption
* Stateless Authentication
* Logout with Refresh Token Revocation

---

## Account Management

* Create Savings Account
* Create Current Account
* View Account Details
* View All User Accounts
* Account Ownership Verification

---

## Transaction Engine

* Deposit Money
* Withdraw Money
* Transfer Funds
* Balance Validation
* Transaction History
* Account-level Transaction History
* Customer-level Transaction History
* Pagination & Sorting

---

## Administration

* View All Users
* Suspend User
* Activate User
* View All Transactions
* View Audit Logs

---

## Audit Logging

* User Login
* User Logout
* Account Creation
* Deposit
* Withdrawal
* Transfer

---

## Redis Integration

* Refresh Token Storage
* Account Caching using Spring Cache
* Automatic Cache Eviction

---

## Email Notifications

* Account Created
* Deposit Successful
* Withdrawal Successful
* Transfer Successful

---

## Reporting

* Download PDF Account Statement

---

## Additional Features

* Global Exception Handling
* DTO Pattern
* MapStruct Mapping
* Optimistic Locking
* OpenAPI / Swagger Documentation
* Docker Support
* Unit Testing using JUnit 5 & Mockito

---

# Technology Stack

| Category         | Technology                  |
| ---------------- | --------------------------- |
| Language         | Java 17                     |
| Framework        | Spring Boot 3               |
| Security         | Spring Security + JWT       |
| Database         | MySQL                       |
| Cache            | Redis                       |
| ORM              | Spring Data JPA (Hibernate) |
| Mapping          | MapStruct                   |
| Documentation    | Swagger / OpenAPI           |
| Testing          | JUnit 5, Mockito            |
| Build Tool       | Maven                       |
| Containerization | Docker                      |

---

# Project Architecture
```

       ┌──────────────┐
       │    Client    │
       └──────┬───────┘
              │
              ▼
 ┌──────────────────────────┐
 │ Spring Security (JWT)    │
 └────────────┬─────────────┘
              │
              ▼
 ┌──────────────────────────┐
 │     REST Controllers     │
 └────────────┬─────────────┘
              │
              ▼
 ┌──────────────────────────┐
 │      Service Layer       │
 └────┬───────┬────────┬────┘
      │       │        │
      │       ▼        ▼
      │   ┌───────┐ ┌────────────┐
      │   │ Email │ │ Audit Logs │
      │   └───────┘ └────────────┘
      ▼
 ┌─────────┐
 │  Redis  │
 └────┬────┘
      │
      ▼
 ┌──────────────────────────┐
 │       Repositories       │
 └────────────┬─────────────┘
              │
              ▼
 ┌──────────────────────────┐
 │      MySQL Database      │
 └──────────────────────────┘

```

---

# Project Structure

```
src
├── auth
├── config
├── controller
├── dto
├── entity
├── enums
├── exceptions
├── mapper
├── repository
├── security
├── service
└── databaseSequences
```

---

# API Documentation

Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

---

# Running the Project

## Clone Repository

``` bash
git clone https://github.com/hemanth0770/banking-core-engine.git
```

## Start Infrastructure

```bash
docker compose up -d
```

## Configure Environment Variables

Configure:

* DB_URL
* DB_USERNAME
* DB_PASSWORD
* REDIS_HOST
* REDIS_PORT
* REDIS_PASSWORD
* MAIL_USERNAME
* MAIL_PASSWORD
* JWT_SECRET

## Run Application

```bash
mvn spring-boot:run
```

---

# Testing

Run all tests

```bash
mvn test
```

---

# Future Improvements

* Scheduled Monthly Statements
* Idempotency Support for Transactions
* Cloud Deployment
* CI/CD Pipeline
* Integration Testing
* Performance Monitoring


## Project Architecture
![System Preview](docs/images/architecture.png)
