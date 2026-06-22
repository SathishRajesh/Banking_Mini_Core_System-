# Banking Mini Core System

A simple banking backend system built with Spring Boot.

---

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- MySQL 8.0
- Maven
- JUnit 5

---

## Prerequisites

- Java 17
- Maven
- MySQL
- Git

---

## Setup Steps

### 1. Clone the project
git clone https://github.com/SathishRajesh/Banking_Mini_Core_System-
cd banking-core-system

### 2. Create Database in MySQL
CREATE DATABASE banking_db;

### 3. Update application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db
spring.datasource.username=root
spring.datasource.password=yourpassword

### 4. Run the project
Right click project → Run As → Spring Boot App

### 5. Test in Postman
Base URL: http://localhost:8080

---

## API Endpoints

### Customer
POST   /api/customers          - Create customer
GET    /api/customers          - Get all customers
GET    /api/customers/{id}     - Get customer by id
PUT    /api/customers/{id}     - Update customer

### Account
POST   /api/accounts               - Create account
GET    /api/accounts/{id}          - Get account
GET    /api/accounts/customer/{id} - Customer accounts
PUT    /api/accounts/{id}/close    - Close account
GET    /api/accounts/customer/{id}/balance - Total balance

### Transaction
POST   /api/transactions/deposit   - Deposit
POST   /api/transactions/withdraw  - Withdraw
POST   /api/transactions/transfer  - Transfer
GET    /api/transactions/history/{id}   - History
GET    /api/transactions/today/{id}     - Today

### Reports
GET    /api/reports/daily/{id}      - Daily statement
GET    /api/reports/summary/{id}    - Balance summary
GET    /api/reports/statement/{id}  - Date range report

---

## Run Tests
mvn test

## Features

- Customer Management
- Savings and Current Accounts
- Deposit, Withdraw, Transfer
- Overdraft Prevention
- Transaction History
- Reports and Statements
- Exception Handling
- Unit Tests
