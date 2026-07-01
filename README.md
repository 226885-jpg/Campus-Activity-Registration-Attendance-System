# Campus Activity Registration and Attendance Tracking System

Group name: **Query Crew**

This is a web-based database application for **CSC3402 / CCS3402 Database Application Development**. The system helps campus organizers manage campus activities, register students, track attendance, and review participation reports.

## Main Modules

- Dashboard overview
- Student management
- Activity management
- Registration management
- Attendance tracking
- Activity reports
- MySQL tracking view for database evidence

## Highlight Features

- CRUD operations for students and activities
- Student activity registration workflow
- Duplicate registration prevention
- Activity capacity checking
- Registration cancellation and reactivation
- Attendance marking with status and remarks
- Attendance filtering by activity, status, and keyword
- Dashboard summary cards and capacity watch
- Report page with registration count, remaining seats, and attendance rate
- MySQL Workbench evidence through normalized tables and a joined tracking view

## Technology Stack

- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA / Hibernate
- Thymeleaf
- MySQL Server
- MySQL Workbench
- IntelliJ IDEA
- Maven

## Database Objects

The final MySQL database is named `campus_activity_system`.

Main objects:

- `students`
- `activities`
- `registrations`
- `attendance_records`
- `tracking` view

The `tracking` view joins student, activity, and attendance data so that attendance evidence can be checked clearly in MySQL Workbench.

## How To Run

1. Create a local MySQL database named `campus_activity_system`.
2. Create a local MySQL user for the application, or update `src/main/resources/application.properties` with your own local MySQL username and password.
3. Open the project folder in IntelliJ IDEA.
4. Wait for Maven dependencies to load.
5. Run `CampusActivityApplication`, or double-click `run-demo.command`.
6. Open the web application:

```text
http://127.0.0.1:8080/
```

## MySQL Evidence Queries

Run these queries in MySQL Workbench:

```sql
USE campus_activity_system;
SHOW TABLES;
SELECT * FROM students;
SELECT * FROM activities;
SELECT * FROM registrations;
SELECT * FROM attendance_records;
SELECT * FROM tracking;
```
