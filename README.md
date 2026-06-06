# SpringBoot Employee Management System

## Overview

This project extends an Employee Management System into a Construction Workforce Management System.

Features:

- Worker Management
- Site Management
- Attendance Tracking
- Overtime Calculation
- Overtime Settlement
- Redis Active Worker Cache
- Payroll Reporting
- Spring Security Authentication

---

## Tech Stack

Backend:
- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- Redis

Frontend:
- React.js
- Bootstrap 5
- Axios

---

## Setup Instructions

### Clone Project

git clone https://github.com/tazeemk/SpringBoot-Employee-Management-System.git

### Backend

cd backend

mvn clean install

mvn spring-boot:run

### MySQL Setup

Create database:

CREATE DATABASE employems;

Update:

src/main/resources/application.xml

spring.datasource.url=jdbc:mysql://localhost:3306/employems

spring.datasource.username=root

spring.datasource.password=root

### Redis Setup

Install Redis locally.

Default:

spring.redis.host=localhost
spring.redis.port=6379

Start Redis:

redis-server

### Frontend

cd frontend

npm install

npm start

Runs on:

http://localhost:3000

---

## HRMS Forked

Forked:
SpringBoot Employee Management System

Reason:
Simple architecture using Spring Boot and JPA, making it suitable for extending workforce attendance and overtime functionality.

---

## AI Tools Used

- ChatGPT
- Claude

Used for:
- Schema design
- Redis integration ideas
- REST API structure
- Error handling improvements
- Performance optimization review

---

## Design Decisions

### Attendance

Attendance records stored permanently in MySQL.

### Redis

Used only for Active Workers cache.

### Transactions

Settlement operation is atomic using @Transactional.

### Pagination

Attendance logs use Pageable.

### Overtime Cap

Maximum 60 hours per month.

---

## Future Improvements

- SMS Gateway Integration
- Multi-Site Analytics
- Kafka Event Processing
- Audit Logging
